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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.function.Consumer;

import org.jboss.elemento.IsElement;
import org.jboss.hal.model.observability.Bucket;
import org.jboss.hal.model.observability.Meter;
import org.jboss.hal.model.observability.MetricMath;
import org.jboss.hal.model.observability.MetricUnit;
import org.jboss.hal.model.observability.Series;
import org.jboss.hal.op.observability.ValueFormat.Parts;
import org.patternfly.chart.Data;
import org.patternfly.chart.cartesian.ChartBar;
import org.patternfly.chart.cartesian.ChartGroup;
import org.patternfly.chart.cartesian.ChartLine;

import elemental2.dom.HTMLElement;

import static java.util.stream.Collectors.toList;
import static org.jboss.elemento.Elements.div;
import static org.jboss.elemento.Elements.removeChildrenFrom;
import static org.jboss.elemento.Elements.span;
import static org.jboss.hal.op.observability.ObservabilityMessages.observabilityMsg;
import static org.patternfly.chart.ChartThemeColor.multiUnordered;
import static org.patternfly.chart.Data.data;
import static org.patternfly.chart.Padding.padding;
import static org.patternfly.chart.cartesian.ChartBar.chartBar;
import static org.patternfly.chart.cartesian.ChartContainer.chartContainer;
import static org.patternfly.chart.cartesian.ChartContainerType.voronoi;
import static org.patternfly.chart.cartesian.ChartGroup.chartGroup;
import static org.patternfly.chart.cartesian.ChartLine.chartLine;
import static org.patternfly.chart.cartesian.Interpolation.stepAfter;
import static org.patternfly.component.card.Card.card;
import static org.patternfly.component.card.CardActions.cardActions;
import static org.patternfly.component.card.CardBody.cardBody;
import static org.patternfly.component.card.CardHeader.cardHeader;
import static org.patternfly.component.card.CardSelectableActions.cardSelectableActions;
import static org.patternfly.component.card.CardTitle.cardTitle;
import static org.patternfly.component.label.Label.label;
import static org.patternfly.layout.split.Split.split;
import static org.patternfly.layout.split.SplitItem.splitItem;
import static org.patternfly.style.Classes.util;

/**
 * A card showing the name, source, current value and a sparkline of one meter. Updated in place. The body follows the
 * PatternFly "sparkline in card" layout: the number in large font with its unit below on the left, the chart on the right.
 */
final class MeterCard implements IsElement<HTMLElement> {

    private static final int SPARKLINE_HEIGHT = 80;
    private static final int SPARKLINE_WIDTH = 200;
    private static final int SPARKLINE_PADDING = 4;

    private final String key;
    private final HTMLElement root;
    private final HTMLElement number;
    private final HTMLElement unit;
    private final HTMLElement chartHolder;
    private final Map<String, ChartLine> lines;
    private ChartBar bar;
    private List<String> labels;

    MeterCard(Meter meter, Consumer<String> onOpen) {
        this.key = meter.key();
        this.lines = new LinkedHashMap<>();
        this.labels = List.of();
        this.root = card().compact()
                .clickable((event, card) -> onOpen.accept(key))
                .addHeader(cardHeader()
                        .addTitle(cardTitle()
                                .add(span().text(meter.name()))
                                .add(label(meter.source().id()).compact().css(util("ml-sm"))))
                        .addActions(cardActions().noOffset()
                                .addSelectableActions(cardSelectableActions())))
                .addBody(cardBody()
                        .add(split().gutter()
                                .addItem(splitItem()
                                        .add(number = div().css(util("font-size-2xl"), util("text-nowrap")).element())
                                        .add(unit = div().css(util("text-nowrap")).element()))
                                .addItem(splitItem().fill()
                                        .add(chartHolder = div().style("height", SPARKLINE_HEIGHT + "px").element()))))
                .element();
        update(meter);
    }

    @Override
    public HTMLElement element() {
        return root;
    }

    String key() {
        return key;
    }

    void update(Meter meter) {
        ChartKind kind = ChartKind.of(meter);
        int seriesCount = meter.series().size();
        Parts parts;
        if (kind == ChartKind.HISTOGRAM) {
            updateBars(meter);
            parts = seriesCount > 1 ? seriesParts(seriesCount) : Parts.of(ValueFormat.number(totalCount(meter)));
        } else {
            List<Line> sparkline = MeterLines.sparkline(meter);
            updateLines(meter, kind, sparkline);
            parts = seriesCount > 1 ? seriesParts(seriesCount) : current(meter, kind, sparkline);
        }
        number.textContent = parts.number();
        unit.textContent = parts.unit();
    }

    // ------------------------------------------------------ lines

    private void updateLines(Meter meter, ChartKind kind, List<Line> sparkline) {
        List<String> newLabels = sparkline.stream().map(Line::label).collect(toList());
        if (!newLabels.equals(labels) || bar != null) {
            rebuildLines(meter, kind, sparkline);
            labels = newLabels;
        }
        for (Line line : sparkline) {
            ChartLine chartLine = lines.get(line.label());
            if (chartLine != null) {
                chartLine.data(line.readings().stream()
                        .map(reading -> data((double) reading.time(), reading.value(), line.label()))
                        .toArray(Data[]::new));
            }
        }
    }

    private void rebuildLines(Meter meter, ChartKind kind, List<Line> sparkline) {
        lines.clear();
        bar = null;
        ChartGroup group = sparklineGroup(meter.name())
                .addContainer(chartContainer(voronoi)
                        .labels(data -> data.name() + ": " + pointText(meter, kind, data.y()))
                        .constrainToVisibleArea());
        for (Line line : sparkline) {
            ChartLine chartLine = chartLine().name(line.label());
            if (line.step()) {
                chartLine.interpolation(stepAfter);
            }
            lines.put(line.label(), chartLine);
            group.addLine(chartLine);
        }
        removeChildrenFrom(chartHolder);
        chartHolder.appendChild(group.element());
    }

    // ------------------------------------------------------ bars

    private void updateBars(Meter meter) {
        if (bar == null) {
            lines.clear();
            labels = List.of();
            bar = chartBar();
            ChartGroup group = sparklineGroup(meter.name())
                    .addContainer(chartContainer(voronoi)
                            .labels(data -> data.xAsString() + ": " + ValueFormat.number(data.y()))
                            .constrainToVisibleArea())
                    .addBar(bar);
            removeChildrenFrom(chartHolder);
            chartHolder.appendChild(group.element());
        }
        List<Bucket> buckets = MetricMath.fit(MetricMath.merge(meter.series().stream()
                .map(Series::latestBuckets).collect(toList())), MetricMath.MAX_BARS);
        MetricUnit unit = MetricUnit.of(meter.series().get(0).bucketUnit());
        bar.data(buckets.stream().map(bucket -> data(range(bucket, unit), bucket.count())).toArray(Data[]::new));
    }

    static String range(Bucket bucket, MetricUnit unit) {
        String lower = bucket.lower() != null ? ValueFormat.format(bucket.lower(), unit) : "";
        String upper = bucket.upper() != null ? ValueFormat.format(bucket.upper(), unit) : "";
        if (bucket.lower() == null) {
            return "≤ " + upper;
        } else if (bucket.upper() == null) {
            return "> " + lower;
        }
        return lower + " – " + upper;
    }

    private static long totalCount(Meter meter) {
        return meter.series().stream().flatMap(series -> series.latestBuckets().stream()).mapToLong(Bucket::count).sum();
    }

    // ------------------------------------------------------ helper

    private static ChartGroup sparklineGroup(String name) {
        return chartGroup()
                .ariaTitle(name)
                .padding(padding(SPARKLINE_PADDING))
                .height(SPARKLINE_HEIGHT)
                .width(SPARKLINE_WIDTH)
                .themeColor(multiUnordered);
    }

    private static Parts seriesParts(int count) {
        return Parts.of(ValueFormat.number(count), observabilityMsg().seriesLabel(count));
    }

    private static Parts current(Meter meter, ChartKind kind, List<Line> sparkline) {
        if (sparkline.isEmpty()) {
            return ValueFormat.parts(Double.NaN, meter.unit());
        }
        OptionalDouble latest = MetricMath.latest(sparkline.get(0).readings());
        return pointParts(meter, kind, latest.isPresent() ? latest.getAsDouble() : Double.NaN);
    }

    static String pointText(Meter meter, ChartKind kind, double value) {
        return pointParts(meter, kind, value).joined();
    }

    private static Parts pointParts(Meter meter, ChartKind kind, double value) {
        return kind == ChartKind.COUNTER
                ? ValueFormat.rateParts(value, MeterLines.displayUnit(meter))
                : ValueFormat.parts(value, MeterLines.displayUnit(meter));
    }
}
