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
package org.jboss.hal.model.observability;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalDouble;

/** Calculations on readings and buckets: rates, means and histogram layout. All methods are pure. */
public final class MetricMath {

    /** Maximum number of histogram bars. */
    public static final int MAX_BARS = 14;

    private static final double MILLIS_PER_SECOND = 1000.0;

    /**
     * Calculates rates per second, stamped at the end of each interval.
     * <ul>
     *     <li>{@link Temporality#DELTA}: value / (time - start time); readings without a start time are skipped.</li>
     *     <li>otherwise (cumulative, including Micrometer): difference to the previous reading. Intervals across a reset
     *     (different start time or decreasing value) are skipped, so is the first reading.</li>
     * </ul>
     */
    public static List<Reading> rates(List<Reading> counts, Temporality temporality) {
        List<Reading> rates = new ArrayList<>();
        Reading previous = null;
        for (Reading current : counts) {
            if (temporality == Temporality.DELTA) {
                if (current.startTime() >= 0 && current.time() > current.startTime()) {
                    rates.add(perSecond(current, current.value(), current.time() - current.startTime()));
                }
            } else if (sameSequence(previous, current) && current.value() >= previous.value()) {
                rates.add(perSecond(current, current.value() - previous.value(), current.time() - previous.time()));
            }
            previous = current;
        }
        return rates;
    }

    /**
     * Calculates the mean amount per event for each interval: Δtotal / Δcount for cumulative readings, total / count for
     * {@link Temporality#DELTA}. Counts and totals are matched by time; intervals without events or without a matching
     * total are skipped.
     */
    public static List<Reading> means(List<Reading> counts, List<Reading> totals, Temporality temporality) {
        Map<Long, Reading> totalsByTime = new HashMap<>();
        for (Reading total : totals) {
            totalsByTime.put(total.time(), total);
        }
        List<Reading> means = new ArrayList<>();
        Reading previousCount = null;
        Reading previousTotal = null;
        for (Reading count : counts) {
            Reading total = totalsByTime.get(count.time());
            if (temporality == Temporality.DELTA) {
                if (total != null && count.value() > 0) {
                    means.add(new Reading(count.time(), total.value() / count.value(), count.startTime()));
                }
            } else if (total != null && previousTotal != null && sameSequence(previousCount, count)) {
                double events = count.value() - previousCount.value();
                if (events > 0) {
                    double amount = total.value() - previousTotal.value();
                    means.add(new Reading(count.time(), amount / events, count.startTime()));
                }
            }
            previousCount = count;
            previousTotal = total;
        }
        return means;
    }

    /** Sums the layouts whose bounds are identical to the first layout; other layouts are ignored. */
    public static List<Bucket> merge(List<List<Bucket>> layouts) {
        if (layouts.isEmpty()) {
            return List.of();
        }
        List<Bucket> merged = new ArrayList<>(layouts.get(0));
        for (List<Bucket> layout : layouts.subList(1, layouts.size())) {
            if (sameBounds(merged, layout)) {
                for (int i = 0; i < merged.size(); i++) {
                    Bucket bucket = merged.get(i);
                    merged.set(i, new Bucket(bucket.lower(), bucket.upper(), bucket.count() + layout.get(i).count()));
                }
            }
        }
        return List.copyOf(merged);
    }

    /** Trims buckets with zero counts at both ends and groups neighbours so that at most {@code maxBars} remain. */
    public static List<Bucket> fit(List<Bucket> buckets, int maxBars) {
        int first = 0;
        int last = buckets.size();
        while (first < last && buckets.get(first).count() == 0) {
            first++;
        }
        while (last > first && buckets.get(last - 1).count() == 0) {
            last--;
        }
        int groupSize = Math.max(1, (last - first + maxBars - 1) / maxBars);
        List<Bucket> fitted = new ArrayList<>();
        for (int index = first; index < last; index += groupSize) {
            int end = Math.min(index + groupSize, last);
            long count = 0;
            for (Bucket bucket : buckets.subList(index, end)) {
                count += bucket.count();
            }
            fitted.add(new Bucket(buckets.get(index).lower(), buckets.get(end - 1).upper(), count));
        }
        return List.copyOf(fitted);
    }

    /** The value of the last reading, empty if there are no readings. */
    public static OptionalDouble latest(List<Reading> readings) {
        return readings.isEmpty() ? OptionalDouble.empty() : OptionalDouble.of(readings.get(readings.size() - 1).value());
    }

    private static boolean sameSequence(Reading previous, Reading current) {
        return previous != null && current.time() > previous.time() && current.startTime() == previous.startTime();
    }

    private static Reading perSecond(Reading at, double amount, long millis) {
        return new Reading(at.time(), amount / (millis / MILLIS_PER_SECOND), at.startTime());
    }

    private static boolean sameBounds(List<Bucket> left, List<Bucket> right) {
        if (left.size() != right.size()) {
            return false;
        }
        for (int i = 0; i < left.size(); i++) {
            if (!Objects.equals(left.get(i).lower(), right.get(i).lower())
                    || !Objects.equals(left.get(i).upper(), right.get(i).upper())) {
                return false;
            }
        }
        return true;
    }

    private MetricMath() {
    }
}
