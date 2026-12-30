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
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.jboss.hal.model.observability.Meter;
import org.jboss.hal.model.observability.MetricMath;
import org.jboss.hal.model.observability.MetricUnit;
import org.jboss.hal.model.observability.Reading;
import org.jboss.hal.model.observability.Series;

/**
 * Builds the lines plotted for a meter. Labels of statistics ({@code mean}, {@code max}, {@code p99}) are notation and not
 * translated.
 */
final class MeterLines {

    private static final Set<String> RATIOS = Set.of("system.cpu.usage", "process.cpu.usage", "jvm.gc.overhead",
            "jvm.memory.usage.after.gc");
    private static final String ACTIVE = "active";
    private static final String COUNT = "count";
    private static final String MAX = "max";
    private static final String MEAN = "mean";
    private static final String SEPARATOR = " · ";
    private static final String SUM = "sum";
    private static final String TOTAL = "total";
    private static final String VALUE = "value";
    private static final List<String> COUNTER_STATISTICS = List.of(COUNT, SUM, TOTAL);
    private static final double DOMAIN_PADDING_FACTOR = 0.1;
    private static final double FLAT_DOMAIN_FACTOR = 0.5;

    /**
     * The y-domain of a sparkline: the range of all values padded by 10% of the range, so that peaks don't touch the
     * frame. A flat series is centred: ± half its value, or ± 1 for zero.
     *
     * @return {@code [min, max]}, or an empty array if there are no finite values
     */
    static double[] sparklineDomain(List<Line> lines) {
        double min = Double.POSITIVE_INFINITY;
        double max = Double.NEGATIVE_INFINITY;
        for (Line line : lines) {
            for (Reading reading : line.readings()) {
                if (Double.isFinite(reading.value())) {
                    min = Math.min(min, reading.value());
                    max = Math.max(max, reading.value());
                }
            }
        }
        if (min > max) {
            return new double[0];
        } else if (min == max) {
            double delta = min == 0 ? 1 : Math.abs(min) * FLAT_DOMAIN_FACTOR;
            return new double[]{min - delta, max + delta};
        }
        double padding = (max - min) * DOMAIN_PADDING_FACTOR;
        return new double[]{min - padding, max + padding};
    }

    /** One line per series: gauge value, counter rate or distribution mean. Histograms have no lines. */
    static List<Line> sparkline(Meter meter) {
        ChartKind kind = ChartKind.of(meter);
        List<Line> lines = new ArrayList<>();
        for (Series series : meter.series()) {
            String label = series.label().isEmpty() ? meter.name() : series.label();
            switch (kind) {
                case GAUGE -> lines.add(new Line(label, gaugeReadings(series), false, isStep(series)));
                case COUNTER -> lines.add(new Line(label, counterRates(meter, series), false, false));
                case DISTRIBUTION -> lines.add(new Line(label, means(meter, series), false, false));
                default -> {
                    // histograms are drawn as bars
                }
            }
        }
        return lines;
    }

    /** Like {@link #sparkline(Meter)}; distributions get mean, dashed maximum and percentiles per series. */
    static List<Line> detail(Meter meter) {
        if (ChartKind.of(meter) != ChartKind.DISTRIBUTION) {
            return sparkline(meter);
        }
        boolean prefix = meter.series().size() > 1;
        List<Line> lines = new ArrayList<>();
        for (Series series : meter.series()) {
            String tag = prefix ? series.label() + SEPARATOR : "";
            List<Reading> means = means(meter, series);
            if (!means.isEmpty()) {
                lines.add(new Line(tag + MEAN, means, false, false));
            }
            List<Reading> maxima = series.readings(MAX);
            if (!maxima.isEmpty()) {
                lines.add(new Line(tag + MAX, maxima, true, false));
            }
            for (Map.Entry<Double, List<Reading>> percentile : series.percentileReadings().entrySet()) {
                lines.add(new Line(tag + rankLabel(percentile.getKey()), percentile.getValue(), false, false));
            }
        }
        return lines;
    }

    static boolean ratio(Meter meter) {
        return RATIOS.contains(meter.name());
    }

    static MetricUnit displayUnit(Meter meter) {
        return ratio(meter) ? MetricUnit.ratio() : meter.unit();
    }

    private static List<Reading> gaugeReadings(Series series) {
        if (series.statistics().contains(VALUE)) {
            return series.readings(VALUE);
        }
        if (series.statistics().contains(ACTIVE)) {
            return series.readings(ACTIVE);
        }
        return series.statistics().isEmpty() ? List.of() : series.readings(series.statistics().iterator().next());
    }

    private static boolean isStep(Series series) {
        return series.discrete() || !series.statistics().contains(VALUE) && series.statistics().contains(ACTIVE);
    }

    /** Micrometer counters report {@code count}, monotonic OpenTelemetry sums {@code sum}. */
    private static List<Reading> counterRates(Meter meter, Series series) {
        String statistic = COUNTER_STATISTICS.stream()
                .filter(series.statistics()::contains)
                .findFirst()
                .orElse(VALUE);
        return MetricMath.rates(series.readings(statistic), meter.temporality());
    }

    private static List<Reading> means(Meter meter, Series series) {
        String total = series.statistics().contains(SUM) ? SUM : TOTAL;
        return MetricMath.means(series.readings(COUNT), series.readings(total), meter.temporality());
    }

    static String rankLabel(double rank) {
        double percent = rank * 100;
        return percent == Math.rint(percent) ? "p" + (long) percent : "p" + percent;
    }

    private MeterLines() {
    }
}
