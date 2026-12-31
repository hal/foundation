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
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.TreeMap;

import org.jboss.hal.model.observability.Bucket;
import org.jboss.hal.model.observability.Meter;
import org.jboss.hal.model.observability.MetricMath;
import org.jboss.hal.model.observability.MetricSample;
import org.jboss.hal.model.observability.MetricUnit;
import org.jboss.hal.model.observability.Reading;
import org.jboss.hal.model.observability.Series;

import static java.util.stream.Collectors.toList;

/**
 * Computes the lines plotted for a meter, following its {@link ChartPlan}. Labels of statistics ({@code mean},
 * {@code max}, {@code p99}) are notation and not translated.
 */
final class MeterLines {

    private static final String MAX = "max";
    private static final String MEAN = "mean";
    private static final String SEPARATOR = " · ";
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

    /** The sum of all lines per point in time, sorted by time. Lines without a reading at a point in time count as 0. */
    static List<Reading> totals(List<Line> lines) {
        Map<Long, Double> sums = new TreeMap<>();
        for (Line line : lines) {
            for (Reading reading : line.readings()) {
                if (Double.isFinite(reading.value())) {
                    sums.merge(reading.time(), reading.value(), Double::sum);
                }
            }
        }
        List<Reading> totals = new ArrayList<>(sums.size());
        sums.forEach((time, sum) -> totals.add(new Reading(time, sum, -1)));
        return totals;
    }

    /**
     * The y-domain of stacked lines: from 0 to the largest total, padded by 10%, so that the stack isn't clipped. ± 1 if
     * all totals are 0.
     *
     * @return {@code [0, max]}, or an empty array if there are no finite values
     */
    static double[] stackedDomain(List<Line> lines) {
        OptionalDouble max = totals(lines).stream().mapToDouble(Reading::value).max();
        if (!max.isPresent()) {
            return new double[0];
        }
        double top = max.getAsDouble();
        return new double[]{0, top > 0 ? top * (1 + DOMAIN_PADDING_FACTOR) : 1};
    }

    /**
     * The defined readings of the limit of a series (rule 9): the series of the limit meter in {@code meters} whose
     * attributes match the series on the keys of the plan's limit. Empty if the meter has no limit, the limit meter or
     * series is missing, or all its readings are undefined.
     */
    static List<Reading> limit(ChartPlan plan, Series series, List<Meter> meters) {
        ChartPlan.Limit limit = plan.limit();
        if (limit == null) {
            return List.of();
        }
        for (Meter meter : meters) {
            if (meter.name().equals(limit.name()) && meter.source() == limit.source()) {
                ChartPlan limitPlan = ChartPlan.of(meter);
                for (Series candidate : meter.series()) {
                    if (matches(series, candidate, limit.keys())) {
                        return limitPlan.statistic(candidate)
                                .map(statistic -> candidate.readings(statistic).stream()
                                        .filter(reading -> limitPlan.defined(reading.value()))
                                        .collect(toList()))
                                .orElse(List.of());
                    }
                }
            }
        }
        return List.of();
    }

    private static boolean matches(Series series, Series candidate, List<String> keys) {
        for (String key : keys) {
            if (!Objects.equals(series.attributes().get(key), candidate.attributes().get(key))) {
                return false;
            }
        }
        return true;
    }

    /** One line per series: gauge value, counter rate or distribution mean. */
    static List<Line> sparkline(Meter meter) {
        return sparkline(meter, ChartPlan.of(meter));
    }

    /** Like {@link #sparkline(Meter)}; distributions get mean, dashed maximum and percentiles per series. */
    static List<Line> detail(Meter meter) {
        ChartPlan plan = ChartPlan.of(meter);
        if (plan.kind() != ChartKind.DISTRIBUTION) {
            return sparkline(meter, plan);
        }
        boolean prefix = meter.series().size() > 1;
        List<Line> lines = new ArrayList<>();
        for (Series series : meter.series()) {
            String tag = prefix ? series.label() + SEPARATOR : "";
            List<Reading> means = readings(meter, plan, series);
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

    /** Rule 1: the bucket counts recorded within the window, merged over all series and fitted to the bars. */
    static Bars bars(Meter meter) {
        List<List<Bucket>> layouts = new ArrayList<>();
        String unit = "";
        long from = Long.MAX_VALUE;
        long to = Long.MIN_VALUE;
        for (Series series : meter.series()) {
            List<Bucket> recent = MetricMath.recentBuckets(series.samples(), meter.temporality());
            if (!recent.isEmpty()) {
                if (layouts.isEmpty()) {
                    unit = series.bucketUnit();
                }
                layouts.add(recent);
            }
            for (MetricSample sample : series.samples()) {
                if (!sample.buckets().isEmpty()) {
                    from = Math.min(from, sample.timestamp());
                    to = Math.max(to, sample.timestamp());
                }
            }
        }
        if (layouts.isEmpty()) {
            return new Bars(List.of(), MetricUnit.of(unit), 0, 0);
        }
        return new Bars(MetricMath.fit(MetricMath.merge(layouts), MetricMath.MAX_BARS), MetricUnit.of(unit), from, to);
    }

    private static List<Line> sparkline(Meter meter, ChartPlan plan) {
        List<Line> lines = new ArrayList<>();
        for (Series series : meter.series()) {
            lines.add(new Line(label(meter, series), readings(meter, plan, series), false, plan.step(series)));
        }
        return lines;
    }

    /**
     * The readings of the plotted statistic: as is without undefined values (gauge), as rate (counter) or divided by count
     * (distribution).
     */
    private static List<Reading> readings(Meter meter, ChartPlan plan, Series series) {
        Optional<String> statistic = plan.statistic(series);
        if (statistic.isEmpty()) {
            return List.of();
        }
        return switch (plan.kind()) {
            case COUNTER -> MetricMath.rates(series.readings(statistic.get()), meter.temporality());
            case DISTRIBUTION -> MetricMath.means(series.readings(ChartPlan.COUNT), series.readings(statistic.get()),
                    meter.temporality());
            default -> series.readings(statistic.get()).stream()
                    .filter(reading -> plan.defined(reading.value()))
                    .collect(toList());
        };
    }

/** The label of the line of a series: the series label, or the meter name for a series without attributes. */
    static String label(Meter meter, Series series) {
        return series.label().isEmpty() ? meter.name() : series.label();
    }
    static String rankLabel(double rank) {
        double percent = rank * 100;
        return percent == Math.rint(percent) ? "p" + (long) percent : "p" + percent;
    }

    private MeterLines() {
    }
}
