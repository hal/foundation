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

import org.jboss.hal.dmr.ModelNode;
import org.jboss.hal.model.observability.Meter;

import static org.jboss.hal.op.observability.TestSamples.meter;
import static org.jboss.hal.op.observability.TestSamples.sample;
import static org.jboss.hal.op.observability.TestSamples.with;
import static org.jboss.hal.op.observability.TestSamples.withBuckets;

/**
 * Meters taken from a real {@code read-telemetry} result of a WildFly server with the Micrometer and OpenTelemetry
 * extensions. Names, sources, types, statistics, attributes, units and flags are copied verbatim; each meter has two polls
 * ({@link #T1}, {@link #T2}) so that rates and means can be computed.
 */
final class TelemetryFixtures {

    static final long T1 = 1_798_643_821_394L;
    static final long T2 = 1_798_643_826_394L;
    private static final long START = 1_798_450_176_305L;
    private static final String MICROMETER = "micrometer";
    private static final String OTEL = "opentelemetry";

    // ------------------------------------------------------ micrometer

    /** Gauge with unit {@code threads}. */
    static Meter jvmThreadsLive() {
        return meter(
                unit(sample("jvm.threads.live", MICROMETER, "GAUGE", "value", T1, 79), "threads"),
                unit(sample("jvm.threads.live", MICROMETER, "GAUGE", "value", T2, 80), "threads"));
    }

    /** Ratio without unit, recognised by name. */
    static Meter processCpuUsage() {
        return meter(
                sample("process.cpu.usage", MICROMETER, "GAUGE", "value", T1, 0.09),
                sample("process.cpu.usage", MICROMETER, "GAUGE", "value", T2, 0.10225165562913907));
    }

    /** Ratio without unit that is <em>not</em> in the ratio list (yet). */
    static Meter cpuProcessCpuLoad() {
        return meter(
                sample("cpu_process_cpu_load", MICROMETER, "GAUGE", "value", T1, 0.0003),
                sample("cpu_process_cpu_load", MICROMETER, "GAUGE", "value", T2, 0.00032597322201696093));
    }

    /** Load average without unit: 23 on 10 CPUs, so not a ratio. */
    static Meter cpuSystemLoadAverage() {
        return meter(
                sample("cpu_system_load_average", MICROMETER, "GAUGE", "value", T1, 22.5),
                sample("cpu_system_load_average", MICROMETER, "GAUGE", "value", T2, 23.2392578125));
    }

    /** Multi-series byte gauge with {@code -1} for pools without a maximum. */
    static Meter jvmMemoryMax() {
        List<ModelNode> samples = new ArrayList<>();
        for (long t : new long[]{T1, T2}) {
            samples.add(memory("jvm.memory.max", t, -1, "area", "heap", "id", "G1 Eden Space"));
            samples.add(memory("jvm.memory.max", t, 536_870_912, "area", "heap", "id", "G1 Old Gen"));
            samples.add(memory("jvm.memory.max", t, -1, "area", "nonheap", "id", "Metaspace"));
        }
        return meter(samples.toArray(ModelNode[]::new));
    }

    /** Used memory per pool, pairs with {@link #jvmMemoryMax()}. */
    static Meter jvmMemoryUsedMicrometer() {
        List<ModelNode> samples = new ArrayList<>();
        for (long t : new long[]{T1, T2}) {
            samples.add(memory("jvm.memory.used", t, 25_165_824, "area", "heap", "id", "G1 Eden Space"));
            samples.add(memory("jvm.memory.used", t, 45_172_072, "area", "heap", "id", "G1 Old Gen"));
        }
        return meter(samples.toArray(ModelNode[]::new));
    }

    /** Single-series heap usage, pairs with {@link #memoryMaxHeap()}. */
    static Meter memoryUsedHeap() {
        return meter(
                unit(sample("memory_used_heap", MICROMETER, "GAUGE", "value", T1, 73_000_000), "bytes"),
                unit(sample("memory_used_heap", MICROMETER, "GAUGE", "value", T2, 73_213_176), "bytes"));
    }

    static Meter memoryMaxHeap() {
        return meter(
                unit(sample("memory_max_heap", MICROMETER, "GAUGE", "value", T1, 536_870_912), "bytes"),
                unit(sample("memory_max_heap", MICROMETER, "GAUGE", "value", T2, 536_870_912), "bytes"));
    }

    /** Multi-series gauge whose series add up (threads by state). */
    static Meter jvmThreadsStates() {
        List<ModelNode> samples = new ArrayList<>();
        for (long t : new long[]{T1, T2}) {
            samples.add(unit(sample("jvm.threads.states", MICROMETER, "GAUGE", "value", t, 29, "state", "runnable"),
                    "threads"));
            samples.add(unit(sample("jvm.threads.states", MICROMETER, "GAUGE", "value", t, 12, "state", "timed-waiting"),
                    "threads"));
            samples.add(unit(sample("jvm.threads.states", MICROMETER, "GAUGE", "value", t, 39, "state", "waiting"),
                    "threads"));
        }
        return meter(samples.toArray(ModelNode[]::new));
    }

    /** Constant gauge without unit. */
    static Meter systemCpuCount() {
        return meter(
                sample("system.cpu.count", MICROMETER, "GAUGE", "value", T1, 10),
                sample("system.cpu.count", MICROMETER, "GAUGE", "value", T2, 10));
    }

    /** Steadily increasing gauge. */
    static Meter jvmUptime() {
        return meter(
                unit(sample("jvm_uptime", MICROMETER, "GAUGE", "value", T1, 65_590.764), "seconds"),
                unit(sample("jvm_uptime", MICROMETER, "GAUGE", "value", T2, 65_595.764), "seconds"));
    }

    /** Gauge of the accumulated CPU time: only counts up, charted as rate. */
    static Meter cpuProcessCpuTime() {
        return meter(
                unit(sample("cpu_process_cpu_time", MICROMETER, "GAUGE", "value", T1, 1380.0), "seconds"),
                unit(sample("cpu_process_cpu_time", MICROMETER, "GAUGE", "value", T2, 1380.25), "seconds"));
    }

    /** Counter with statistic {@code count}, no unit. */
    static Meter jvmThreadsStarted() {
        return meter(
                sample("jvm.threads.started", MICROMETER, "COUNTER", "count", T1, 234),
                sample("jvm.threads.started", MICROMETER, "COUNTER", "count", T2, 239));
    }

    /** Counter of CPU nanoseconds with statistic {@code count}, reported without unit. */
    static Meter processCpuTime() {
        return meter(
                sample("process.cpu.time", MICROMETER, "COUNTER", "count", T1, 18_709_513_000.0),
                sample("process.cpu.time", MICROMETER, "COUNTER", "count", T2, 18_959_513_000.0));
    }

    /** Timer with {@code count}, {@code total} and {@code max}. */
    static Meter jvmGcPause() {
        String[] tags = {"action", "end of minor GC", "cause", "G1 Evacuation Pause", "gc", "G1 Young Generation"};
        return meter(
                sample("jvm.gc.pause", MICROMETER, "TIMER", "count", T1, 3598, tags),
                unit(sample("jvm.gc.pause", MICROMETER, "TIMER", "total", T1, 24.185, tags), "seconds"),
                unit(sample("jvm.gc.pause", MICROMETER, "TIMER", "max", T1, 0.016, tags), "seconds"),
                sample("jvm.gc.pause", MICROMETER, "TIMER", "count", T2, 3600, tags),
                unit(sample("jvm.gc.pause", MICROMETER, "TIMER", "total", T2, 24.195, tags), "seconds"),
                unit(sample("jvm.gc.pause", MICROMETER, "TIMER", "max", T2, 0.016, tags), "seconds"));
    }

    // ------------------------------------------------------ opentelemetry

    /** Ratio with unit {@code "1"}. */
    static Meter jvmCpuRecentUtilization() {
        return meter(
                unit(sample("jvm.cpu.recent_utilization", OTEL, "GAUGE", "value", T1, 0.0002), "1"),
                unit(sample("jvm.cpu.recent_utilization", OTEL, "GAUGE", "value", T2, 0.00023432083622206815), "1"));
    }

    /** Discrete multi-series gauge whose series add up (threads by state and daemon). */
    static Meter jvmThreadCount() {
        List<ModelNode> samples = new ArrayList<>();
        for (long t : new long[]{T1, T2}) {
            samples.add(otelDiscrete("jvm.thread.count", "GAUGE", "value", t, 25, "{thread}",
                    "jvm.thread.daemon", "false", "jvm.thread.state", "runnable"));
            samples.add(otelDiscrete("jvm.thread.count", "GAUGE", "value", t, 8, "{thread}",
                    "jvm.thread.daemon", "true", "jvm.thread.state", "waiting"));
            samples.add(otelDiscrete("jvm.thread.count", "GAUGE", "value", t, 32, "{thread}",
                    "jvm.thread.daemon", "false", "jvm.thread.state", "waiting"));
        }
        return meter(samples.toArray(ModelNode[]::new));
    }

    /** Used memory per pool, pairs with {@link #jvmMemoryLimit()}, which has no limit for Eden. */
    static Meter jvmMemoryUsedOtel() {
        List<ModelNode> samples = new ArrayList<>();
        for (long t : new long[]{T1, T2}) {
            samples.add(otelDiscrete("jvm.memory.used", "GAUGE", "value", t, 26_214_400, "By",
                    "jvm.memory.pool.name", "G1 Eden Space", "jvm.memory.type", "heap"));
            samples.add(otelDiscrete("jvm.memory.used", "GAUGE", "value", t, 45_172_072, "By",
                    "jvm.memory.pool.name", "G1 Old Gen", "jvm.memory.type", "heap"));
        }
        return meter(samples.toArray(ModelNode[]::new));
    }

    /** Discrete byte gauge with unit {@code By}. */
    static Meter jvmMemoryLimit() {
        return meter(
                otelDiscrete("jvm.memory.limit", "GAUGE", "value", T1, 536_870_912, "By",
                        "jvm.memory.pool.name", "G1 Old Gen", "jvm.memory.type", "heap"),
                otelDiscrete("jvm.memory.limit", "GAUGE", "value", T2, 536_870_912, "By",
                        "jvm.memory.pool.name", "G1 Old Gen", "jvm.memory.type", "heap"));
    }

    /** Monotonic sum, arrives as {@code COUNTER} with statistic {@code sum}. */
    static Meter jvmCpuTime() {
        return meter(
                otel("jvm.cpu.time", "COUNTER", "sum", T1, 890.0, "s"),
                otel("jvm.cpu.time", "COUNTER", "sum", T2, 890.485963, "s"));
    }

    /** Distribution summary with only an unbounded bucket: no histogram. */
    static Meter otelCollectionDuration() {
        String[] tags = {"otel.component.name", "periodic_metric_reader/0", "otel.component.type",
                "periodic_metric_reader"};
        return meter(
                otel("otel.sdk.metric_reader.collection.duration", "DISTRIBUTION_SUMMARY", "max", T1, 0.078883833, "s",
                        tags),
                otel("otel.sdk.metric_reader.collection.duration", "DISTRIBUTION_SUMMARY", "sum", T1, 14.57, "s", tags),
                bucketUnit(withBuckets(otel("otel.sdk.metric_reader.collection.duration", "DISTRIBUTION_SUMMARY",
                        "count", T1, 13_028, null, tags), new double[]{}, new long[]{13_028})),
                otel("otel.sdk.metric_reader.collection.duration", "DISTRIBUTION_SUMMARY", "max", T2, 0.078883833, "s",
                        tags),
                otel("otel.sdk.metric_reader.collection.duration", "DISTRIBUTION_SUMMARY", "sum", T2, 14.57624233599991,
                        "s", tags),
                bucketUnit(withBuckets(otel("otel.sdk.metric_reader.collection.duration", "DISTRIBUTION_SUMMARY",
                        "count", T2, 13_029, null, tags), new double[]{}, new long[]{13_029})));
    }

    /** Distribution summary with bounded buckets: a histogram. */
    static Meter jvmGcDuration() {
        String[] tags = {"jvm.gc.action", "end of minor GC", "jvm.gc.name", "G1 Young Generation"};
        double[] bounds = {0.01, 0.1, 1.0, 10.0};
        return meter(
                otel("jvm.gc.duration", "DISTRIBUTION_SUMMARY", "max", T1, 0.728, "s", tags),
                otel("jvm.gc.duration", "DISTRIBUTION_SUMMARY", "sum", T1, 30.9, "s", tags),
                bucketUnit(withBuckets(otel("jvm.gc.duration", "DISTRIBUTION_SUMMARY", "count", T1, 5305, null, tags),
                        bounds, new long[]{5172, 127, 6, 0, 0})),
                otel("jvm.gc.duration", "DISTRIBUTION_SUMMARY", "max", T2, 0.728, "s", tags),
                otel("jvm.gc.duration", "DISTRIBUTION_SUMMARY", "sum", T2, 30.905000000000598, "s", tags),
                bucketUnit(withBuckets(otel("jvm.gc.duration", "DISTRIBUTION_SUMMARY", "count", T2, 5307, null, tags),
                        bounds, new long[]{5174, 127, 6, 0, 0})));
    }

    // ------------------------------------------------------ helpers

    private static ModelNode memory(String name, long timestamp, double value, String... tags) {
        return unit(sample(name, MICROMETER, "GAUGE", "value", timestamp, value, tags), "bytes");
    }

    private static ModelNode otel(String name, String type, String statistic, long timestamp, double value, String unit,
            String... tags) {
        ModelNode node = with(sample(name, OTEL, type, statistic, timestamp, value, tags), "temporality", "CUMULATIVE");
        node.get("start-time").set(START);
        return unit == null ? node : unit(node, unit);
    }

    private static ModelNode otelDiscrete(String name, String type, String statistic, long timestamp, double value,
            String unit, String... tags) {
        return with(otel(name, type, statistic, timestamp, value, unit, tags), "discrete", true);
    }

    private static ModelNode unit(ModelNode node, String unit) {
        return with(node, "unit", unit);
    }

    private static ModelNode bucketUnit(ModelNode node) {
        return with(node, "bucket-unit", "s");
    }

    private TelemetryFixtures() {
    }
}
