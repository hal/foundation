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
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;

import static java.util.Map.entry;

/**
 * Curated knowledge of well-known meter names: sorts meters into live meters (shown as cards), static values (fixed while the
 * JVM runs) and hidden meters (duplicates and SDK internals), and pairs counters of time spent with the counters of the
 * timed events. All methods are pure.
 */
public final class MeterCatalog {

    /**
     * Legacy WildFly metric names mapped to the standard Micrometer names with exactly the same values. A legacy meter is
     * hidden only if its standard counterpart of the same source is present.
     */
    static final Map<String, String> DUPLICATES = Map.ofEntries(
            entry("buffer_pool_used_memory", "jvm.buffer.memory.used"),
            entry("classloader_loaded_classes", "jvm.classes.loaded.count"),
            entry("classloader_loaded_classes_count", "jvm.classes.loaded"),
            entry("classloader_unloaded_classes", "jvm.classes.unloaded"),
            entry("cpu_available_processors", "system.cpu.count"),
            entry("cpu_process_cpu_time", "process.cpu.time"),
            entry("cpu_system_load_average", "system.load.average.1m"),
            entry("memory_pool_usage", "jvm.memory.used"),
            entry("thread_count", "jvm.threads.live"),
            entry("thread_daemon_count", "jvm.threads.daemon"),
            entry("thread_max_count", "jvm.threads.peak"));

    /** Meters whose values are fixed while the JVM runs: hardware, limits and configured sizes. */
    static final Set<String> STATICS = Set.of(
            "cpu_available_processors",
            "io.core.pool.size",
            "io.max.pool.size",
            "jvm.cpu.count",
            "jvm.gc.max.data.size",
            "jvm.memory.limit",
            "jvm.memory.max",
            "jvm_uptime",
            "memory_max_heap",
            "memory_max_nonheap",
            "system.cpu.count",
            "undertow.max.active.sessions");

    /**
     * Micrometer counters of time spent (the server sends them without statistic {@code total}) mapped to the counters of
     * the events they time. The series of both meters have the same attributes.
     */
    static final Map<String, String> EVENT_COUNTS = Map.of(
            "undertow.processing.time", "undertow.request.count",
            "undertow.total.request.time", "undertow.request.count");

    /** Meters of the OpenTelemetry SDK about itself. */
    private static final String INTERNAL_PREFIX = "otel.sdk.";
    private static final String COUNT = "count";
    private static final String TOTAL = "total";
    private static final String VALUE = "value";

    /**
     * The curated meters, both in the order of the input.
     *
     * @param cards   the live meters
     * @param statics the meters with fixed values
     */
    public record Curated(List<Meter> cards, List<Meter> statics) {

        public Curated {
            cards = List.copyOf(cards);
            statics = List.copyOf(statics);
        }
    }

    /** Sorts {@code meters} into cards and static values; duplicates and SDK internals are left out. */
    public static Curated curate(List<Meter> meters) {
        Set<String> present = new HashSet<>();
        for (Meter meter : meters) {
            present.add(identity(meter.name(), meter.source()));
        }
        List<Meter> cards = new ArrayList<>();
        List<Meter> statics = new ArrayList<>();
        for (Meter meter : meters) {
            if (!hidden(meter, present)) {
                (isStatic(meter.name()) ? statics : cards).add(meter);
            }
        }
        return new Curated(cards, statics);
    }

    /** Whether the values of the meter are fixed while the JVM runs (hardware, limits and configured sizes). */
    public static boolean isStatic(String name) {
        return STATICS.contains(name);
    }

    /**
     * The sum of the latest {@code value} readings of all series; {@link Double#POSITIVE_INFINITY} if any of them is
     * negative (the JVM reports -1 for an undefined limit). Empty if no series has a {@code value} reading.
     */
    public static OptionalDouble total(Meter meter) {
        double total = 0;
        boolean found = false;
        for (Series series : meter.series()) {
            OptionalDouble latest = MetricMath.latest(series.readings(VALUE));
            if (latest.isPresent()) {
                if (latest.getAsDouble() < 0) {
                    return OptionalDouble.of(Double.POSITIVE_INFINITY);
                }
                total += latest.getAsDouble();
                found = true;
            }
        }
        return found ? OptionalDouble.of(total) : OptionalDouble.empty();
    }

    /**
     * Turns the counters of time spent ({@link #EVENT_COUNTS}) into timers, so that they're charted as the mean time per
     * event instead of seconds per second: the time spent becomes statistic {@code total} and the count of the series of the
     * event meter with the same attributes becomes statistic {@code count}. A counter stays as is if the event meter of the
     * same source, or the event series of one of its series, is missing. The order of the meters is kept.
     */
    public static List<Meter> withMeans(List<Meter> meters) {
        List<Meter> result = new ArrayList<>(meters.size());
        for (Meter meter : meters) {
            result.add(withMean(meter, meters));
        }
        return List.copyOf(result);
    }

    private static Meter withMean(Meter meter, List<Meter> meters) {
        String eventName = EVENT_COUNTS.get(meter.name());
        Meter events = eventName != null && meter.type() == MeterType.COUNTER ? find(meters, eventName, meter.source()) : null;
        if (events == null) {
            return meter;
        }
        List<Series> timed = new ArrayList<>(meter.series().size());
        for (Series series : meter.series()) {
            Series counts = find(events.series(), series.attributes());
            if (counts == null) {
                return meter;
            }
            Map<String, List<Reading>> readings = new LinkedHashMap<>();
            readings.put(TOTAL, series.readings(COUNT));
            readings.put(COUNT, counts.readings(COUNT));
            timed.add(series.withReadings(readings));
        }
        return new Meter(meter.name(), meter.source(), MeterType.TIMER, meter.temporality(), meter.unit(), timed);
    }

    private static Meter find(List<Meter> meters, String name, MetricSource source) {
        for (Meter meter : meters) {
            if (meter.name().equals(name) && meter.source() == source && meter.type() == MeterType.COUNTER) {
                return meter;
            }
        }
        return null;
    }

    private static Series find(List<Series> series, Map<String, String> attributes) {
        for (Series candidate : series) {
            if (candidate.attributes().equals(attributes)) {
                return candidate;
            }
        }
        return null;
    }

    private static boolean hidden(Meter meter, Set<String> present) {
        if (meter.name().startsWith(INTERNAL_PREFIX)) {
            return true;
        }
        String standard = DUPLICATES.get(meter.name());
        return standard != null && present.contains(identity(standard, meter.source()));
    }

    private static String identity(String name, MetricSource source) {
        return name + "|" + source.id();
    }

    private MeterCatalog() {
    }
}
