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
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static java.util.stream.Collectors.joining;

/** The readings of one tag set (attributes) of a {@link Meter}, kept apart per statistic. Immutable. */
public final class Series {

    private static final Comparator<Reading> BY_TIME = Comparator.comparingLong(Reading::time);

    private final Map<String, String> attributes;
    private final String label;
    private final Map<String, List<Reading>> readings;
    private final Map<Double, List<Reading>> percentileReadings;
    private final List<MetricSample> samples;
    private final MetricSample latestBuckets;
    private final MetricSample latestPercentiles;
    private final boolean discrete;

    private Series(Builder builder) {
        this.attributes = builder.attributes;
        this.label = attributes.entrySet().stream()
                .map(entry -> entry.getKey() + ": " + entry.getValue())
                .collect(joining(" · "));
        Map<String, List<Reading>> statistics = new LinkedHashMap<>();
        builder.readings.forEach((statistic, list) -> statistics.put(statistic, frozen(list, builder.unordered)));
        this.readings = Collections.unmodifiableMap(statistics);
        Map<Double, List<Reading>> percentiles = new TreeMap<>();
        builder.percentileReadings.forEach((rank, list) -> percentiles.put(rank, frozen(list, builder.unordered)));
        this.percentileReadings = Collections.unmodifiableMap(percentiles);
        this.samples = Collections.unmodifiableList(builder.samples);
        this.latestBuckets = builder.latestBuckets;
        this.latestPercentiles = builder.latestPercentiles;
        this.discrete = builder.latest != null && builder.latest.discrete();
    }

    private Series(Series source, Map<String, List<Reading>> readings) {
        this.attributes = source.attributes;
        this.label = source.label;
        Map<String, List<Reading>> statistics = new LinkedHashMap<>();
        readings.forEach((statistic, list) -> statistics.put(statistic, List.copyOf(list)));
        this.readings = Collections.unmodifiableMap(statistics);
        this.percentileReadings = source.percentileReadings;
        this.samples = source.samples;
        this.latestBuckets = source.latestBuckets;
        this.latestPercentiles = source.latestPercentiles;
        this.discrete = source.discrete;
    }

    private static List<Reading> frozen(List<Reading> readings, boolean unordered) {
        if (unordered) {
            readings.sort(BY_TIME);
        }
        return Collections.unmodifiableList(readings);
    }

    /** The tag set sorted by key. */
    public Map<String, String> attributes() {
        return attributes;
    }

    /** The tag set as text ({@code "k: v · k2: v2"}), empty if there are no attributes. */
    public String label() {
        return label;
    }

    public Set<String> statistics() {
        return readings.keySet();
    }

    /** The time-ordered readings of a statistic, empty if the statistic is absent. */
    public List<Reading> readings(String statistic) {
        return readings.getOrDefault(statistic, Collections.emptyList());
    }

    /** The buckets of the latest sample that has buckets, empty if none. */
    public List<Bucket> latestBuckets() {
        return latestBuckets != null ? latestBuckets.buckets() : Collections.emptyList();
    }

    public String bucketUnit() {
        return latestBuckets != null ? latestBuckets.bucketUnit() : "";
    }

    /** The percentiles of the latest sample that has percentiles, empty if none. */
    public List<Percentile> latestPercentiles() {
        return latestPercentiles != null ? latestPercentiles.percentiles() : Collections.emptyList();
    }

    public String percentileUnit() {
        return latestPercentiles != null ? latestPercentiles.percentileUnit() : "";
    }

    /** Time-ordered readings per percentile rank, sorted by rank. */
    public Map<Double, List<Reading>> percentileReadings() {
        return percentileReadings;
    }

    /** Whether the latest sample reports discrete values. */
    public boolean discrete() {
        return discrete;
    }

    /** The raw samples in reply order. */
    public List<MetricSample> samples() {
        return samples;
    }

    /**
     * A copy with other readings per statistic (time-ordered, in iteration order of the map); everything else, including
     * the raw samples, stays the same.
     */
    Series withReadings(Map<String, List<Reading>> readings) {
        return new Series(this, readings);
    }

    /** Collects the samples of one series; used by {@link Meters}. */
    static final class Builder {

        private final Map<String, String> attributes;
        private final Map<String, List<Reading>> readings = new LinkedHashMap<>();
        private final Map<Double, List<Reading>> percentileReadings = new TreeMap<>();
        private final List<MetricSample> samples = new ArrayList<>();
        private MetricSample latest;
        private MetricSample latestBuckets;
        private MetricSample latestPercentiles;
        private boolean unordered;

        Builder(Map<String, String> attributes) {
            this.attributes = attributes;
        }

        void add(MetricSample sample) {
            long time = sample.timestamp();
            long startTime = sample.startTime();
            samples.add(sample);
            append(readings.computeIfAbsent(sample.statistic(), __ -> new ArrayList<>()),
                    new Reading(time, sample.value(), startTime));
            List<Percentile> percentiles = sample.percentiles();
            for (Percentile percentile : percentiles) {
                append(percentileReadings.computeIfAbsent(percentile.rank(), __ -> new ArrayList<>()),
                        new Reading(time, percentile.value(), startTime));
            }
            if (!percentiles.isEmpty() && isLater(sample, latestPercentiles)) {
                latestPercentiles = sample;
            }
            if (!sample.buckets().isEmpty() && isLater(sample, latestBuckets)) {
                latestBuckets = sample;
            }
            if (isLater(sample, latest)) {
                latest = sample;
            }
        }

        private void append(List<Reading> list, Reading reading) {
            if (!list.isEmpty() && list.get(list.size() - 1).time() > reading.time()) {
                unordered = true;
            }
            list.add(reading);
        }

        private static boolean isLater(MetricSample sample, MetricSample current) {
            return current == null || sample.timestamp() >= current.timestamp();
        }

        Series build() {
            return new Series(this);
        }
    }
}
