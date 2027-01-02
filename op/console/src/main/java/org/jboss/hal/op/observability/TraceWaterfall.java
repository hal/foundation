/*
 *  Copyright 2024 Red Hat
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package org.jboss.hal.op.observability;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.jboss.elemento.Attachable;
import org.jboss.elemento.IsElement;
import org.jboss.hal.model.observability.Span;
import org.jboss.hal.model.observability.SpanStatus;
import org.jboss.hal.model.observability.Trace;
import org.patternfly.component.list.DescriptionList;
import org.patternfly.component.list.DescriptionListGroup;
import org.patternfly.component.table.Table;
import org.patternfly.component.table.Tbody;
import org.patternfly.component.table.Td;
import org.patternfly.component.table.Th;
import org.patternfly.component.table.TitleCell;
import org.patternfly.component.table.Tr;
import org.patternfly.core.Aria;

import elemental2.dom.HTMLElement;
import elemental2.dom.MutationRecord;
import elemental2.dom.ScrollIntoViewOptions;

import static org.jboss.elemento.Elements.div;
import static org.jboss.elemento.Elements.removeChildrenFrom;
import static org.jboss.elemento.Elements.span;
import static org.jboss.hal.op.observability.ObservabilityMessages.observabilityMsg;
import static org.jboss.hal.resources.HalClasses.halComponent;
import static org.jboss.hal.resources.HalClasses.halModifier;
import static org.patternfly.component.SelectionMode.single;
import static org.patternfly.component.label.Label.label;
import static org.patternfly.component.list.DescriptionList.descriptionList;
import static org.patternfly.component.list.DescriptionListDescription.descriptionListDescription;
import static org.patternfly.component.list.DescriptionListGroup.descriptionListGroup;
import static org.patternfly.component.list.DescriptionListTerm.descriptionListTerm;
import static org.patternfly.component.table.Table.table;
import static org.patternfly.component.table.TableType.treeTable;
import static org.patternfly.component.table.Tbody.tbody;
import static org.patternfly.component.table.Td.td;
import static org.patternfly.component.table.Th.th;
import static org.patternfly.component.table.Thead.thead;
import static org.patternfly.component.table.TitleCell.titleCell;
import static org.patternfly.component.table.Tr.tr;
import static org.patternfly.style.Classes.util;
import static org.patternfly.style.Width.width40;

/**
 * The spans of one trace as a tree table with a timing bar per span, and the details of the selected span below. A
 * snapshot: built once from the trace and never updated.
 */
final class TraceWaterfall implements IsElement<HTMLElement>, Attachable {

    private static final String TRACE_WATERFALL = "trace-waterfall";
    private static final String SPAN_KEY = "span";
    private static final String SPAN_COLUMN = "span";
    private static final String TIMING_COLUMN = "timing";
    private static final String ERROR = "error";
    private static final String MIN_BAR_WIDTH = "2px";
    private static final String NEAREST = "nearest";
    /** The first tick of the time scale: the start of the trace needs no unit. */
    private static final String ZERO = "0";
    private static final double PERCENT = 100;
    /** Spans ending after this fraction of the trace show their duration before the bar instead of after it. */
    private static final double DURATION_BEFORE_THRESHOLD = 0.8;
    /**
     * PatternFly indents tree table rows up to this {@code aria-level} only. Deeper rows keep the indent of this level and
     * show their level in a label, so deep traces don't crowd out the timing column.
     */
    private static final int MAX_INDENTED_LEVEL = 10;
    private static final String TREE_VIEW_INDENT = "--pf-v6-c-table__tree-view-main--PaddingInlineStart";
    private static final String TREE_VIEW_GRID_INDENT = "--pf-v6-c-table--m-tree-view-grid__tbody--cell--PaddingInlineStart";
    /** The indent PatternFly's tree table uses for {@link #MAX_INDENTED_LEVEL}. */
    private static final String MAX_INDENT = "calc(var(--pf-v6-c-table__tree-view-main--nested-indent--base) * "
            + (MAX_INDENTED_LEVEL - 1) + " + var(--pf-v6-c-table__tree-view-main--indent--base))";

    private final Trace trace;
    private final List<Tr> parentRows;
    private final Table table;
    private final HTMLElement details;
    private final HTMLElement root;
    private Tr rootRow;

    TraceWaterfall(Trace trace) {
        this.trace = trace;
        this.parentRows = new ArrayList<>();
        this.table = table(treeTable).compact()
                .selectionMode(single)
                .ariaLabel(observabilityMsg().trace())
                .addHead(thead().addRow(tr(TRACE_WATERFALL + "-head")
                        .addItem(th(SPAN_COLUMN).width(width40).text(observabilityMsg().span()))
                        .addItem(scaleTh())))
                .addBody(rows())
                .onSingleSelect((event, tr, isSelected) -> {
                    if (isSelected) {
                        select(tr);
                        scrollDetailsIntoView();
                    }
                });
        this.details = div().css(util("mt-md")).element();
        this.root = div().css(halComponent(TRACE_WATERFALL))
                .add(table)
                .add(details)
                .element();
        // registered after the table registered itself, so the table has added the child rows when attach() is called
        Attachable.register(table.element(), this);

        if (rootRow != null) {
            table.select(rootRow, true, false);
            select(rootRow);
        }
    }

    @Override
    public HTMLElement element() {
        return root;
    }

    @Override
    public void attach(MutationRecord mutationRecord) {
        // parents come before their children (depth-first), so every expanded row shows its children
        parentRows.forEach(tr -> tr.expand(false));
    }

    // ------------------------------------------------------ rows

    private Tbody rows() {
        Tbody tbody = tbody();
        Set<String> rendered = new HashSet<>();
        for (Span span : trace.topLevel()) {
            tbody.addRow(row(span, 1, rendered));
        }
        for (Span span : trace.spans()) {
            if (!rendered.contains(span.spanId())) {
                tbody.addRow(row(span, 1, rendered));
            }
        }
        return tbody;
    }

    private Tr row(Span span, int level, Set<String> rendered) {
        rendered.add(span.spanId());
        TitleCell title = titleCell().text(span.name());
        Tr tr = tr(span.spanId())
                .store(SPAN_KEY, span)
                .clickable()
                .addTitleCell(title)
                .addItem(timingTd(span));
        if (level > MAX_INDENTED_LEVEL) {
            tr.style(TREE_VIEW_INDENT, MAX_INDENT).style(TREE_VIEW_GRID_INDENT, MAX_INDENT);
            title.add(label(observabilityMsg().spanLevel(level)).compact().css(util("ml-sm")));
        }
        if (span.spanId().equals(trace.root().spanId())) {
            rootRow = tr;
        }

        List<Tr> children = new ArrayList<>();
        for (Span child : trace.children(span)) {
            if (!rendered.contains(child.spanId())) {
                children.add(row(child, level + 1, rendered));
            }
        }
        if (!children.isEmpty()) {
            // prepended after the children were built: every parent row comes before its descendants
            parentRows.add(0, tr);
            children.forEach(tr::addChild);
        }
        return tr;
    }


    // ------------------------------------------------------ timing

    private Th scaleTh() {
        HTMLElement scale = div().css(halComponent(TRACE_WATERFALL, "scale")).element();
        for (TimeScale.Tick tick : TimeScale.ticks(trace.duration())) {
            String percent = percent(tick.position());
            // translate by the same percentage: the first label starts at 0, the last one ends at 100%
            scale.appendChild(span().css(halComponent(TRACE_WATERFALL, "tick"))
                    .style("left", percent)
                    .style("transform", "translateX(-" + percent + ")")
                    .text(tick.millis() == 0 ? ZERO : ValueFormat.millis(tick.millis()))
                    .element());
        }
        return th(TIMING_COLUMN).aria(Aria.label, observabilityMsg().duration()).add(scale);
    }

    private Td timingTd(Span span) {
        double offset = trace.offset(span);
        double end = offset + trace.width(span);
        HTMLElement duration = span().css(halComponent(TRACE_WATERFALL, "duration"))
                .text(ValueFormat.millis(span.duration()))
                .element();
        if (end > DURATION_BEFORE_THRESHOLD) {
            duration.style.setProperty("right", percent(1 - offset));
        } else {
            duration.style.setProperty("left", percent(end));
        }
        return td(observabilityMsg().duration())
                .add(div().css(halComponent(TRACE_WATERFALL, "track"))
                        .add(div().css(halComponent(TRACE_WATERFALL, "bar"))
                                .run(bar -> {
                                    if (span.status() == SpanStatus.ERROR) {
                                        bar.css(halModifier(ERROR));
                                    }
                                })
                                .style("left", percent(offset))
                                .style("width", "max(" + percent(trace.width(span)) + ", " + MIN_BAR_WIDTH + ")"))
                        .add(duration));
    }

    private static String percent(double fraction) {
        return (fraction * PERCENT) + "%";
    }

    // ------------------------------------------------------ details

    private void select(Tr tr) {
        Span span = tr.get(SPAN_KEY);
        removeChildrenFrom(details);
        details.appendChild(details(span).element());
    }

    /** Brings the details into view after a user selects a span; a large waterfall can push them far below the fold. */
    private void scrollDetailsIntoView() {
        ScrollIntoViewOptions options = ScrollIntoViewOptions.create();
        options.setBlock(NEAREST);
        details.scrollIntoView(options);
    }

    private DescriptionList details(Span span) {
        DescriptionList dl = descriptionList()
                .addItem(group(observabilityMsg().span(), span.name()))
                .addItem(group(observabilityMsg().spanId(), span.spanId()));
        if (span.hasParent()) {
            dl.addItem(group(observabilityMsg().parentSpanId(), span.parentSpanId()));
        }
        dl.addItem(group(observabilityMsg().status(), status(span.status())))
                .addItem(group(observabilityMsg().started(), DetailChart.time(span.timestamp())))
                .addItem(group(observabilityMsg().duration(), ValueFormat.millis(span.duration())));
        // attribute names and values are data: never translated
        for (Map.Entry<String, String> attribute : span.attributes().entrySet()) {
            dl.addItem(group(attribute.getKey(), attribute.getValue()));
        }
        return dl;
    }

    private static DescriptionListGroup group(String term, String description) {
        return descriptionListGroup()
                .addTerm(descriptionListTerm(term))
                .addDescription(descriptionListDescription(description));
    }

    private static String status(SpanStatus status) {
        return switch (status) {
            case ERROR -> observabilityMsg().statusError();
            case OK -> observabilityMsg().statusOk();
            case UNSET, UNDEFINED -> observabilityMsg().statusUnset();
        };
    }
}
