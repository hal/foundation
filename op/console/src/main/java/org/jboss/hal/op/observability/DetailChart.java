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
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.jboss.elemento.IsElement;
import org.jboss.elemento.intl.DateTimeFormat;
import org.jboss.hal.model.observability.Bucket;
import org.jboss.hal.model.observability.Meter;
import org.jboss.hal.model.observability.MetricMath;
import org.jboss.hal.model.observability.MetricUnit;
import org.jboss.hal.model.observability.Percentile;
import org.jboss.hal.model.observability.Reading;
import org.jboss.hal.model.observability.Series;
import org.patternfly.chart.Data;
import org.patternfly.chart.LegendData;
import org.patternfly.chart.Range;
import org.patternfly.chart.cartesian.Chart;
import org.patternfly.chart.cartesian.ChartArea;
import org.patternfly.chart.cartesian.ChartBar;
import org.patternfly.chart.cartesian.ChartContainer;
import org.patternfly.chart.cartesian.ChartGroup;
import org.patternfly.chart.cartesian.ChartLine;
import org.patternfly.chart.cartesian.ChartStack;
import org.patternfly.chart.cartesian.ChartThreshold;

import elemental2.core.JsDate;
import elemental2.dom.HTMLElement;

import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;
import static org.jboss.elemento.Elements.div;
import static org.jboss.elemento.Elements.removeChildrenFrom;
import static org.jboss.elemento.Elements.setVisible;
import static org.jboss.elemento.intl.DateTimeFormat.dateTimeFormat;
import static org.jboss.elemento.intl.DateTimeFormatOptions.dateTimeFormatOptions;
import static org.jboss.elemento.intl.Format.medium;
import static org.jboss.hal.op.observability.ObservabilityMessages.observabilityMsg;
import static org.patternfly.chart.ChartThemeColor.multiUnordered;
import static org.patternfly.chart.Data.data;
import static org.patternfly.chart.LegendData.legendData;
import static org.patternfly.chart.LegendPosition.bottom;
import static org.patternfly.chart.Padding.padding;
import static org.patternfly.chart.cartesian.Chart.chart;
import static org.patternfly.chart.cartesian.ChartArea.chartArea;
import static org.patternfly.chart.cartesian.ChartAxis.chartAxis;
import static org.patternfly.chart.cartesian.ChartBar.chartBar;
import static org.patternfly.chart.cartesian.ChartContainer.chartContainer;
import static org.patternfly.chart.cartesian.ChartContainerType.voronoi;
import static org.patternfly.chart.cartesian.ChartContainerType.voronoiCursor;
import static org.patternfly.chart.cartesian.ChartGroup.chartGroup;
import static org.patternfly.chart.cartesian.ChartLine.chartLine;
import static org.patternfly.chart.cartesian.ChartStack.chartStack;
import static org.patternfly.chart.cartesian.ChartThreshold.chartThreshold;
import static org.patternfly.chart.cartesian.Dimension.x;
import static org.patternfly.chart.cartesian.Interpolation.stepAfter;
import static org.patternfly.style.Classes.util;

/** The chart of the detail modal: lines with axes, legend and cursor tooltip, or bars for histograms. Updated in place. */
final class DetailChart implements IsElement<HTMLElement> {

    private static final int HEIGHT = 320;
    private static final int PADDING_TOP = 20;
    private static final int PADDING_RIGHT = 30;
    private static final int PADDING_BOTTOM = 50;
    /** Room for the x-axis and one legend row; the chart grows by the height of further rows (legendAllowWrap). */
    private static final int PADDING_BOTTOM_LEGEND = 80;
    private static final int PADDING_LEFT = 90;
    private static final int BAR_DOMAIN_PADDING = 60;
    private static final String DASH = "3,3";
    /** A neutral colour for limit lines and their legend symbol, so that a limit doesn't look like another series. */
    private static final String LIMIT_COLOR = "var(--pf-t--chart--color--black--500)";
    private static final String PERCENTILE_SEPARATOR = " · ";
    private static final DateTimeFormat TIME = dateTimeFormat(dateTimeFormatOptions().timeStyle(medium));

    private final HTMLElement root;
    private final HTMLElement caption;
    private final HTMLElement chartHolder;
    private final HTMLElement percentiles;
    /** Sets the data of a line or stacked area, by label. */
    private final Map<String, Consumer<Data[]>> lines;
    private ChartBar bar;
    /** Totals per point in time of stacked charts, for the tooltip title. */
    private Map<Long, Double> totals;
    /** The latest limit per line label of multi-series meters, for the tooltip. */
    private Map<String, Double> limits;
    /** The limit line of a single-series meter, {@code null} if there is none. */
    private ChartThreshold threshold;
    private List<String> labels;

    DetailChart(Meter meter, List<Meter> meters) {
        this.lines = new LinkedHashMap<>();
        this.totals = Map.of();
        this.limits = Map.of();
        this.labels = List.of();
        this.root = div()
                .add(caption = div().css(util("mb-sm")).element())
                // min-height: the chart grows by the extra height of a wrapped legend (legendAllowWrap)
                .add(chartHolder = div().style("min-height", HEIGHT + "px").element())
                .add(percentiles = div().css(util("mt-md")).element())
                .element();
        update(meter, meters);
    }

    @Override
    public HTMLElement element() {
        return root;
    }

    /** Updates the chart; {@code meters} is the whole snapshot, needed for limits in other meters. */
    void update(Meter meter, List<Meter> meters) {
        ChartPlan plan = ChartPlan.of(meter);
        if (plan.histogram()) {
            Bars bars = MeterLines.bars(meter);
            updateBars(meter, bars);
            caption.textContent = captionText(bars);
            setVisible(caption, true);
            percentiles.textContent = percentileText(meter);
            setVisible(percentiles, !percentiles.textContent.isEmpty());
        } else {
            updateLines(meter, plan, MeterLines.detail(meter), limitReadings(meter, plan, meters));
            setVisible(caption, false);
            setVisible(percentiles, false);
        }
    }

    // ------------------------------------------------------ lines

    private void updateLines(Meter meter, ChartPlan plan, List<Line> detail, Map<String, List<Reading>> limitReadings) {
        // rule 9: a threshold line for single-series meters, the limit in the tooltip otherwise
        List<Reading> thresholdReadings = detail.size() == 1
                ? limitReadings.getOrDefault(detail.get(0).label(), List.of())
                : List.of();
        List<String> newLabels = detail.stream().map(Line::label).collect(toList());
        if (!newLabels.equals(labels) || bar != null || thresholdReadings.isEmpty() == (threshold != null)) {
            rebuildLines(meter, plan, detail, !thresholdReadings.isEmpty());
            labels = newLabels;
        }
        totals = plan.stacked()
                ? MeterLines.totals(detail).stream().collect(toMap(Reading::time, Reading::value))
                : Map.of();
        limits = new HashMap<>();
        if (detail.size() > 1) {
            limitReadings.forEach((label, readings) -> MetricMath.latest(readings)
                    .ifPresent(latest -> limits.put(label, latest)));
        }
        for (Line line : detail) {
            Consumer<Data[]> setter = lines.get(line.label());
            if (setter != null) {
                setter.accept(toData(line.label(), line.readings()));
            }
        }
        if (threshold != null) {
            threshold.data(toData(observabilityMsg().limit(), thresholdReadings));
        }
    }

    /** The limit readings per line label (rule 9), empty if the meter has no limit. */
    private static Map<String, List<Reading>> limitReadings(Meter meter, ChartPlan plan, List<Meter> meters) {
        if (plan.limit() == null) {
            return Map.of();
        }
        Map<String, List<Reading>> readings = new HashMap<>();
        for (Series series : meter.series()) {
            List<Reading> limit = MeterLines.limit(plan, series, meters);
            if (!limit.isEmpty()) {
                readings.put(MeterLines.label(meter, series), limit);
            }
        }
        return readings;
    }

    private static Data[] toData(String name, List<Reading> readings) {
        return readings.stream()
                .map(reading -> data((double) reading.time(), reading.value(), name))
                .toArray(Data[]::new);
    }

    private void rebuildLines(Meter meter, ChartPlan plan, List<Line> detail, boolean withThreshold) {
        lines.clear();
        bar = null;
        threshold = null;
        boolean legend = detail.size() > 1 || withThreshold;
        ChartContainer container = chartContainer(voronoiCursor)
                .cursorDimension(x)
                .voronoiDimension(x)
                .mouseFollowTooltips();
        if (legend) {
            container.labels(data -> pointText(plan, data.name(), data.y()))
                    .legendTooltip(data -> tooltipTitle(plan, data.xAsNumber()));
        } else {
            container.labels(data -> time(data.xAsNumber()) + ": " + MeterCard.pointText(plan, data.y()));
        }
        Chart chart = baseChart(meter, legend)
                .addContainer(container)
                .addAxis(chartAxis().fixLabelOverlap().tickFormat(tick -> time(tick.asNumber())))
                .addAxis(chartAxis().dependentAxis().showGrid()
                        .tickFormat(tick -> MeterCard.pointText(plan, tick.asNumber())));
        if (legend) {
            chart.legendData(legendEntries(detail, withThreshold))
                    .legendPosition(bottom)
                    .legendAllowWrap();
        }
        if (plan.stacked()) {
            addStack(chart, detail);
        } else {
            addLines(chart, detail);
        }
        if (withThreshold) {
            threshold = chartThreshold().name(observabilityMsg().limit()).stroke(LIMIT_COLOR);
            chart.addThreshold(threshold);
        }
        removeChildrenFrom(chartHolder);
        chartHolder.appendChild(chart.element());
    }

    private static LegendData[] legendEntries(List<Line> detail, boolean withThreshold) {
        List<LegendData> legend = new ArrayList<>();
        for (Line line : detail) {
            LegendData data = legendData(line.label(), line.label());
            legend.add(line.dashed() ? data.symbol("dash") : data);
        }
        if (withThreshold) {
            legend.add(legendData(observabilityMsg().limit(), observabilityMsg().limit())
                    .symbol("threshold")
                    .symbolFill(LIMIT_COLOR));
        }
        return legend.stream().toArray(LegendData[]::new);
    }

    /** The value of a data point in the tooltip, with the limit of its series if there is one (rule 9). */
    private String pointText(ChartPlan plan, String name, double value) {
        String text = MeterCard.pointText(plan, value);
        Double limit = limits.get(name);
        return limit != null ? observabilityMsg().valueOfLimit(text, MeterCard.pointText(plan, limit)) : text;
    }

    private void addLines(Chart chart, List<Line> detail) {
        ChartGroup group = chartGroup();
        for (Line line : detail) {
            ChartLine chartLine = chartLine().name(line.label());
            if (line.step()) {
                chartLine.interpolation(stepAfter);
            }
            if (line.dashed()) {
                chartLine.strokeDasharray(DASH);
            }
            lines.put(line.label(), chartLine::data);
            group.addLine(chartLine);
        }
        chart.addGroup(group);
    }

    private void addStack(Chart chart, List<Line> detail) {
        ChartStack stack = chartStack();
        for (Line line : detail) {
            ChartArea area = chartArea().name(line.label());
            if (line.step()) {
                area.interpolation(stepAfter);
            }
            lines.put(line.label(), area::data);
            stack.addArea(area);
        }
        chart.addStack(stack);
    }

    /** The time of the data points, plus the total of all series for stacked charts. */
    private String tooltipTitle(ChartPlan plan, double time) {
        Double total = plan.stacked() ? totals.get((long) time) : null;
        return total != null
                ? observabilityMsg().timeWithTotal(time(time), MeterCard.pointText(plan, total))
                : time(time);
    }

    // ------------------------------------------------------ bars

    private void updateBars(Meter meter, Bars bars) {
        if (bar == null) {
            lines.clear();
            labels = List.of();
            bar = chartBar();
            Chart chart = baseChart(meter, false)
                    .domainPadding(Range.x(BAR_DOMAIN_PADDING, BAR_DOMAIN_PADDING))
                    .addContainer(chartContainer(voronoi)
                            .labels(data -> data.xAsString() + ": " + ValueFormat.number(data.y()))
                            .constrainToVisibleArea())
                    .addAxis(chartAxis().fixLabelOverlap())
                    .addAxis(chartAxis().dependentAxis().showGrid().tickFormat(tick -> ValueFormat.number(tick.asNumber())))
                    .addBar(bar);
            removeChildrenFrom(chartHolder);
            chartHolder.appendChild(chart.element());
        }
        bar.data(bars.buckets().stream()
                .map(bucket -> data(range(bucket, bars.unit()), bucket.count()))
                .toArray(Data[]::new));
    }

    /** Rule 1: what the bars cover, e.g. "Recordings between 3:40:20 PM and 3:50:20 PM". */
    private static String captionText(Bars bars) {
        if (bars.from() == bars.to()) {
            return observabilityMsg().recordingsAfter(time(bars.from()));
        }
        String from = time(bars.from());
        String to = time(bars.to());
        return bars.buckets().isEmpty()
                ? observabilityMsg().noRecordingsBetween(from, to)
                : observabilityMsg().recordingsBetween(from, to);
    }

    private static String range(Bucket bucket, MetricUnit unit) {
        String lower = bucket.lower() != null ? ValueFormat.format(bucket.lower(), unit) : "";
        String upper = bucket.upper() != null ? ValueFormat.format(bucket.upper(), unit) : "";
        if (bucket.lower() == null) {
            return "≤ " + upper;
        } else if (bucket.upper() == null) {
            return "> " + lower;
        }
        return lower + " – " + upper;
    }

    /** The latest percentiles of each series, e.g. "p50: 1.2 ms · p99: 4 ms". */
    private static String percentileText(Meter meter) {
        boolean prefix = meter.series().size() > 1;
        List<String> parts = new ArrayList<>();
        for (Series series : meter.series()) {
            MetricUnit unit = MetricUnit.of(series.percentileUnit());
            for (Percentile percentile : series.latestPercentiles()) {
                String text = MeterLines.rankLabel(percentile.rank()) + ": " + ValueFormat.format(percentile.value(), unit);
                parts.add(prefix ? series.label() + " " + text : text);
            }
        }
        return parts.stream().collect(joining(PERCENTILE_SEPARATOR));
    }

    // ------------------------------------------------------ helper

    private static Chart baseChart(Meter meter, boolean legend) {
        return chart()
                .ariaTitle(meter.name())
                .height(HEIGHT)
                .padding(padding(PADDING_TOP, PADDING_RIGHT, legend ? PADDING_BOTTOM_LEGEND : PADDING_BOTTOM, PADDING_LEFT))
                .themeColor(multiUnordered);
    }

    static String time(double epochMillis) {
        return TIME.format(new JsDate(epochMillis));
    }
}
