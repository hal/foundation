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

import java.util.List;
import java.util.function.Consumer;

import org.jboss.elemento.IsElement;
import org.jboss.hal.model.observability.Trace;
import org.patternfly.component.label.Label;
import org.patternfly.component.table.Cell;
import org.patternfly.component.table.Table;
import org.patternfly.component.table.Tbody;
import org.patternfly.component.table.Td;
import org.patternfly.component.table.Tr;

import elemental2.dom.HTMLElement;

import static org.jboss.elemento.Elements.setVisible;
import static org.jboss.elemento.Elements.span;
import static org.jboss.hal.op.observability.ObservabilityMessages.observabilityMsg;
import static org.patternfly.component.SelectionMode.single;
import static org.patternfly.component.Severity.warning;
import static org.patternfly.component.icon.Icon.icon;
import static org.patternfly.component.label.Label.label;
import static org.patternfly.component.table.Table.table;
import static org.patternfly.component.table.Tbody.tbody;
import static org.patternfly.component.table.Td.td;
import static org.patternfly.component.table.Th.th;
import static org.patternfly.component.table.Thead.thead;
import static org.patternfly.component.table.Tr.tr;
import static org.patternfly.component.table.Wrap.fitContent;
import static org.patternfly.component.tooltip.Tooltip.tooltip;
import static org.patternfly.icon.IconSets.fas.circleExclamation;
import static org.patternfly.style.Classes.util;
import static org.patternfly.style.Status.danger;

/**
 * The traces of a deployment as a table, newest first. Only the traces matching the filter are rendered. The selected trace
 * stays highlighted across updates.
 */
final class TraceList implements IsElement<HTMLElement> {

    private static final String TRACE_KEY = "trace";
    private static final String NAME = "name";
    private static final String STARTED = "started";
    private static final String DURATION = "duration";
    private static final String SPANS = "spans";
    private static final String STATUS = "status";
    /** Columns hidden while the list is compact. */
    private static final List<String> DETAIL_COLUMNS = List.of(DURATION, SPANS);

    private final Table table;
    private final Tbody tbody;
    private final Tr head;
    private List<Trace> traces;
    private TraceListSignature signature;
    private String selected;
    private boolean compact;
    private int visible;

    TraceList(Consumer<Trace> onSelect) {
        this.traces = List.of();
        this.selected = "";
        this.head = tr("traces-head")
                .addItem(th(NAME).text(observabilityMsg().trace()))
                .addItem(th(STARTED).text(observabilityMsg().started()))
                .addItem(th(DURATION).text(observabilityMsg().duration()))
                .addItem(th(SPANS).text(observabilityMsg().spans()))
                // fits its content: in the compact list next to the drawer, the header was truncated
                .addItem(th(STATUS).wrap(fitContent).text(observabilityMsg().status()));
        this.tbody = tbody();
        this.table = table().compact()
                .selectionMode(single)
                .ariaLabel(observabilityMsg().traces())
                .addHead(thead().addRow(head))
                .addBody(tbody)
                .onSingleSelect((event, tr, isSelected) -> {
                    if (isSelected) {
                        onSelect.accept(tr.get(TRACE_KEY));
                    }
                });
    }

    @Override
    public HTMLElement element() {
        return table.element();
    }

    /**
     * Re-renders the rows of the traces matching {@code filter} (in the given order) and keeps the selection. Skips the
     * rebuild when the previous render already showed the same traces (same ID and span count, in the same order) under
     * the same filter text, so an idle poll doesn't drop focus, hover or an in-flight click on a row.
     */
    void update(List<Trace> traces, ObservabilityFilter filter) {
        this.traces = traces;
        TraceListSignature newSignature = TraceListSignature.of(traces, filter);
        if (newSignature.equals(signature)) {
            return;
        }
        signature = newSignature;
        tbody.clear();
        visible = 0;
        for (Trace trace : traces) {
            if (filter.matches(trace)) {
                tbody.addRow(row(trace));
                visible++;
            }
        }
        select(selected);
    }

    /** Hides the duration and spans columns while {@code compact}, e.g. while the drawer is open. */
    void compact(boolean compact) {
        this.compact = compact;
        showDetails(head);
        tbody.items().forEach(this::showDetails);
    }

    /** Highlights the row of the trace; an empty ID clears the selection. */
    void select(String traceId) {
        selected = traceId == null ? "" : traceId;
        table.selectNone(false);
        if (!selected.isEmpty() && tbody.contains(selected)) {
            table.select(selected, true, false);
        }
    }

    /** Whether the last update contained any trace. */
    boolean hasTraces() {
        return !traces.isEmpty();
    }

    /** Whether no trace matches the filter. */
    boolean isEmpty() {
        return visible == 0;
    }

    // ------------------------------------------------------ internal

    private Tr row(Trace trace) {
        Tr tr = tr(trace.traceId())
                .store(TRACE_KEY, trace)
                .clickable()
                .addItem(nameTd(trace))
                .addItem(td(STARTED, observabilityMsg().started()).text(DetailChart.time(trace.start())))
                .addItem(td(DURATION, observabilityMsg().duration()).text(ValueFormat.millis(trace.duration())))
                .addItem(td(SPANS, observabilityMsg().spans()).text(String.valueOf(trace.spanCount())))
                .addItem(statusTd(trace));
        showDetails(tr);
        return tr;
    }

    private Td nameTd(Trace trace) {
        // trace names are data: never translated
        Td td = td(NAME, observabilityMsg().trace()).add(span().text(displayName(trace)));
        if (!trace.complete()) {
            Label label = label(observabilityMsg().incomplete()).compact().status(warning).css(util("ml-sm"));
            td.add(label).add(tooltip(label.element(), observabilityMsg().incompleteDescription()));
        }
        return td;
    }

    /** The trace's name, or a fallback if the root span (and therefore the trace) has none. */
    static String displayName(Trace trace) {
        return trace.name().isEmpty() ? observabilityMsg().unnamedTrace() : trace.name();
    }

    private static Td statusTd(Trace trace) {
        Td td = td(STATUS, observabilityMsg().status());
        if (trace.hasError()) {
            td.add(icon(circleExclamation()).status(danger).css(util("mr-sm")))
                    .add(span().text(observabilityMsg().statusError()));
        } else {
            td.text(observabilityMsg().statusOk());
        }
        return td;
    }

    private void showDetails(Tr tr) {
        for (String column : DETAIL_COLUMNS) {
            Cell<?> cell = tr.item(column);
            if (cell != null) {
                setVisible(cell.element(), !compact);
            }
        }
    }
}
