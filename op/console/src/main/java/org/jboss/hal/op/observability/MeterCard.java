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
import org.patternfly.chart.Range;
import org.patternfly.chart.cartesian.Chart;
import org.patternfly.chart.cartesian.ChartArea;
import org.patternfly.chart.cartesian.ChartBar;
import org.patternfly.chart.cartesian.ChartGroup;
import org.patternfly.chart.cartesian.ChartStack;

import elemental2.dom.HTMLElement;

import static java.util.stream.Collectors.toList;
import static org.jboss.elemento.Elements.div;
import static org.jboss.elemento.Elements.removeChildrenFrom;
import static org.jboss.elemento.Elements.span;
import static org.jboss.hal.op.observability.ObservabilityMessages.observabilityMsg;
import static org.jboss.hal.resources.HalClasses.halComponent;
import static org.patternfly.chart.ChartThemeColor.multiUnordered;
import static org.patternfly.chart.Data.data;
import static org.patternfly.chart.Padding.padding;
import static org.patternfly.chart.cartesian.Chart.chart;
import static org.patternfly.chart.cartesian.ChartArea.chartArea;
import static org.patternfly.chart.cartesian.ChartAxis.chartAxis;
import static org.patternfly.chart.cartesian.ChartBar.chartBar;
import static org.patternfly.chart.cartesian.ChartContainer.chartContainer;
import static org.patternfly.chart.cartesian.ChartContainerType.voronoi;
import static org.patternfly.chart.cartesian.ChartGroup.chartGroup;
import static org.patternfly.chart.cartesian.ChartStack.chartStack;
import static org.patternfly.chart.cartesian.Interpolation.stepAfter;
import static org.patternfly.component.card.Card.card;
import static org.patternfly.component.card.CardActions.cardActions;
import static org.patternfly.component.card.CardBody.cardBody;
import static org.patternfly.component.card.CardHeader.cardHeader;
import static org.patternfly.component.card.CardSelectableActions.cardSelectableActions;
import static org.patternfly.component.card.CardTitle.cardTitle;
import static org.patternfly.component.label.Label.label;
import static org.patternfly.layout.grid.Grid.grid;
import static org.patternfly.layout.grid.GridItem.gridItem;
import static org.patternfly.style.Classes.util;

/**
 * A card showing the name, source, current value and a sparkline of one meter. Updated in place. The body follows the
 * PatternFly "sparkline in card" layout: the number in large font with its unit below on the left, the chart on the right.
 */
final class MeterCard implements IsElement<HTMLElement> {

    private static final int SPARKLINE_HEIGHT = 80;
    private static final int SPARKLINE_PADDING = 4;
    private static final int VALUE_COLUMNS = 5;
    private static final int CHART_COLUMNS = 7;
    private static final String METER_CARD = "meter-card";
    private static final String NBSP = "\u00A0";
    /** Shown while a sparkline has no finite values yet, instead of keeping the previous (now stale) y-domain. */
    private static final Range DEFAULT_DOMAIN = Range.y(-1, 1);

    private final String key;
    private final HTMLElement root;
    private final HTMLElement number;
    private final HTMLElement unit;
    private final HTMLElement chartHolder;
    private final Map<String, ChartArea> areas;
    private Chart areaChart;
    private ChartBar bar;
    private List<String> labels;

    MeterCard(Meter meter, Consumer<String> onOpen) {
        this.key = meter.key();
        this.areas = new LinkedHashMap<>();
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
                        .add(grid().gutter()
                                .addItem(gridItem().span(VALUE_COLUMNS).css(util("min-width"))
                                        .add(number = div().css(util("font-size-2xl"), util("text-truncate")).element())
                                        .add(unit = div().css(util("text-truncate")).element()))
                                .addItem(gridItem().span(CHART_COLUMNS).css(util("min-width"))
                                        .add(chartHolder = div().css(halComponent(METER_CARD, "chart"))
                                                .style("height", SPARKLINE_HEIGHT + "px").element()))))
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
        ChartPlan plan = ChartPlan.of(meter);
        int seriesCount = meter.series().size();
        Parts parts;
        if (plan.kind() == ChartKind.HISTOGRAM) {
            updateBars(meter);
            parts = seriesCount > 1 ? seriesParts(seriesCount) : Parts.of(ValueFormat.number(totalCount(meter)));
        } else {
            List<Line> sparkline = MeterLines.sparkline(meter);
            updateAreas(meter, plan, sparkline);
            parts = plan.stacked() ? total(plan, sparkline)
                    : seriesCount > 1 ? seriesParts(seriesCount)
                    : current(plan, sparkline);
        }
        // keep the space of the chart, so that all cards have the same height
        chartHolder.style.visibility = plan.constant() ? "hidden" : "";
        number.textContent = parts.number();
        number.title = parts.number();
        // keep the unit line when there's no unit, so that all cards have the same height
        unit.textContent = parts.unit().isEmpty() ? NBSP : parts.unit();
        unit.title = parts.unit();
    }

    // ------------------------------------------------------ areas

    private void updateAreas(Meter meter, ChartPlan plan, List<Line> sparkline) {
        List<String> newLabels = sparkline.stream().map(Line::label).collect(toList());
        if (!newLabels.equals(labels) || bar != null) {
            rebuildAreas(meter, plan, sparkline);
            labels = newLabels;
        }
        double[] domain = plan.stacked() ? MeterLines.stackedDomain(sparkline) : MeterLines.sparklineDomain(sparkline);
        areaChart.domain(domain.length == 2 ? Range.y(domain[0], domain[1]) : DEFAULT_DOMAIN);
        for (Line line : sparkline) {
            ChartArea area = areas.get(line.label());
            if (area != null) {
                area.data(line.readings().stream()
                        .map(reading -> data((double) reading.time(), reading.value(), line.label()))
                        .toArray(Data[]::new));
            }
        }
    }

    private void rebuildAreas(Meter meter, ChartPlan plan, List<Line> sparkline) {
        areas.clear();
        bar = null;
        for (Line line : sparkline) {
            ChartArea area = chartArea().name(line.label());
            if (line.step()) {
                area.interpolation(stepAfter);
            }
            areas.put(line.label(), area);
        }
        areaChart = sparkline(meter.name())
                .addContainer(chartContainer(voronoi)
                        .labels(data -> data.name() + ": " + pointText(plan, data.y()))
                        .constrainToVisibleArea());
        if (plan.stacked()) {
            ChartStack stack = chartStack();
            areas.values().forEach(stack::addArea);
            areaChart.addStack(stack);
        } else {
            ChartGroup group = chartGroup();
            areas.values().forEach(group::addArea);
            areaChart.addGroup(group);
        }
        removeChildrenFrom(chartHolder);
        chartHolder.appendChild(areaChart.element());
    }

    // ------------------------------------------------------ bars

    private void updateBars(Meter meter) {
        if (bar == null) {
            areas.clear();
            areaChart = null;
            labels = List.of();
            bar = chartBar();
            Chart chart = sparkline(meter.name())
                    .addContainer(chartContainer(voronoi)
                            .labels(data -> data.xAsString() + ": " + ValueFormat.number(data.y()))
                            .constrainToVisibleArea())
                    .addBar(bar);
            removeChildrenFrom(chartHolder);
            chartHolder.appendChild(chart.element());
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

    /**
     * A chart without width (it adapts to the width of its column) with faint horizontal grid lines, but without axis
     * lines, ticks and tick labels, so that even a flat series reads as a chart.
     */
    private static Chart sparkline(String name) {
        return chart()
                .ariaTitle(name)
                .padding(padding(SPARKLINE_PADDING))
                .height(SPARKLINE_HEIGHT)
                .themeColor(multiUnordered)
                .addAxis(chartAxis().hideAxis())
                .addAxis(chartAxis().dependentAxis().showGrid().hideAxis());
    }

    private static Parts seriesParts(int count) {
        return Parts.of(ValueFormat.number(count), observabilityMsg().seriesLabel(count));
    }

    private static Parts current(ChartPlan plan, List<Line> sparkline) {
        if (sparkline.isEmpty()) {
            return ValueFormat.parts(Double.NaN, plan.unit());
        }
        OptionalDouble latest = MetricMath.latest(sparkline.get(0).readings());
        return pointParts(plan, latest.isPresent() ? latest.getAsDouble() : Double.NaN);
    }

    /** The sum of the latest values of all series. */
    private static Parts total(ChartPlan plan, List<Line> sparkline) {
        OptionalDouble latest = MetricMath.latest(MeterLines.totals(sparkline));
        return pointParts(plan, latest.isPresent() ? latest.getAsDouble() : Double.NaN);
    }

    static String pointText(ChartPlan plan, double value) {
        return pointParts(plan, value).joined();
    }

    private static Parts pointParts(ChartPlan plan, double value) {
        return plan.rate() ? ValueFormat.rateParts(value, plan.unit()) : ValueFormat.parts(value, plan.unit());
    }
}
