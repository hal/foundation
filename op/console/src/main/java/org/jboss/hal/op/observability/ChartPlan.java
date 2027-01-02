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
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.jboss.hal.model.observability.Meter;
import org.jboss.hal.model.observability.MeterCatalog;
import org.jboss.hal.model.observability.MetricSample;
import org.jboss.hal.model.observability.MetricSource;
import org.jboss.hal.model.observability.MetricUnit;
import org.jboss.hal.model.observability.Series;

/**
 * How a meter is charted. This is the <strong>single place</strong> that decides it: card, detail chart and modal read the
 * plan and make no decisions of their own. {@link #of(Meter)} applies the rules below in this order; a new rule gets a
 * number, a Javadoc entry here and a row in {@code ChartPlanTest}.
 *
 * <h2>Meter rules</h2>
 * <ol>
 *     <li><strong>Bounded buckets → {@linkplain #histogram() bars}.</strong> If any series has a bucket with a lower or
 *     upper bound, the detail chart shows bars of the recordings within the window
 *     ({@link org.jboss.hal.model.observability.MetricMath#recentBuckets(List, org.jboss.hal.model.observability.Temporality)
 *     recent bucket counts}). Cumulative counts cover the time since server start and barely change, so they stay in
 *     the data table. The card keeps the trend of rule 2. A single unbounded bucket (as OpenTelemetry reports for
 *     summaries without boundaries) doesn't count. Example: {@code jvm.gc.duration} (OpenTelemetry).</li>
 *     <li><strong>Meter type → kind.</strong> {@code COUNTER} → {@link ChartKind#COUNTER} (rate per second);
 *     {@code TIMER} and {@code DISTRIBUTION_SUMMARY} → {@link ChartKind#DISTRIBUTION} (mean);
 *     {@code GAUGE}, {@code UNDEFINED} and unknown types → {@link ChartKind#GAUGE} (current value).
 *     Examples: {@code jvm.threads.started}, {@code jvm.gc.pause}, {@code jvm.threads.live}.
 *     Meters in {@link #CUMULATIVE} are reported as gauges but only count up, like a counter: they are
 *     {@link ChartKind#COUNTER}s, whatever their type, so that the chart shows how fast they grow instead of an
 *     ever-growing total. Example: {@code cpu_process_cpu_time} (Micrometer, in seconds), shown in ms/s like
 *     {@code jvm.cpu.time}.</li>
 *     <li><strong>Ratios → {@linkplain MetricUnit#ratio() ratio unit}.</strong> Values between 0 and 1, displayed as
 *     percentage:
 *     <ul>
 *         <li>OpenTelemetry meters with the dimensionless unit {@value MetricUnit#DIMENSIONLESS} (semantic conventions use
 *         it for ratios such as utilizations). Example: {@code jvm.cpu.recent_utilization}.</li>
 *         <li>Meters in {@link #RATIOS}. Micrometer reports them without a unit, so only the name tells; the list wins
 *         over the reported unit. Example: {@code process.cpu.usage}.</li>
 *     </ul>
 *     <strong>Curated units.</strong> Micrometer meters in {@link #UNITS} get the listed unit when the server reports
 *     none. The server converts their values to base units but drops the unit for counters (tracked in #572); drop
 *     entries once it reports them. Examples: {@code process.cpu.time} (CPU nanoseconds), shown in ms/s like
 *     {@code jvm.cpu.time}; {@code jvm.threads.started} (threads), shown in threads/s instead of a bare "/s".
 *     All other meters use the reported unit. In the data table, every sample of a ratio meter is a ratio; samples
 *     without unit of a meter in {@link #UNITS} get the curated unit; samples of other meters keep their own unit
 *     ({@link #unit(MetricSample)}), e.g. a timer's {@code count} has none.</li>
 * </ol>
 *
 * <h2>Series rules</h2>
 * <ol start="4">
 *     <li><strong>Plotted statistic</strong> ({@link #statistic(Series)}):
 *     <ul>
 *         <li>gauge: {@code value}, else {@code active}, else the first statistic;</li>
 *         <li>counter: {@code count} (Micrometer), else {@code sum} (OpenTelemetry), else {@code total}, else
 *         {@code value}; plotted as rate;</li>
 *         <li>distribution: {@code sum} (OpenTelemetry) or else {@code total} (Micrometer); plotted as mean, divided by
 *         {@code count}.</li>
 *     </ul></li>
 *     <li><strong>Step interpolation</strong> ({@link #step(Series)}): gauges that are discrete, or that report
 *     {@code active} but no {@code value}. Their values jump instead of changing continuously. Rates and means are never
 *     steps. Example: {@code jvm.thread.count} (OpenTelemetry, discrete).</li>
 *     <li><strong>Undefined values</strong> ({@link #defined(double)}): negative values of byte gauges. Micrometer reports
 *     {@code -1} for memory pools without a maximum; such readings are not plotted and shown as missing in the data table.
 *     A series made only of undefined readings has no line. Example: {@code jvm.memory.max} for
 *     {@code G1 Eden Space} (Micrometer).</li>
 * </ol>
 *
 * <h2>Presentation rules</h2>
 * <ol start="7">
 *     <li><strong>Stacked areas</strong> ({@link #stacked()}): gauges with more than one series whose unit is a count or
 *     bytes. Their series are parts of a whole, so they are stacked, the y-axis starts at 0 and the card shows the total
 *     instead of the number of series. Ratios, durations and unitless meters (the server sends no unit for some Micrometer
 *     meters, so they might not add up) are not stacked; neither are counters, for now.
 *     Examples: {@code jvm.thread.count} (OpenTelemetry), {@code jvm.threads.states} (Micrometer).</li>
 *     <li><strong>Constant meters</strong> ({@link #constant()}): {@linkplain MeterCatalog#isStatic(String) static meters} never change (CPU counts,
 *     pool sizes, limits) or only count up ({@code jvm_uptime}). A sparkline of them is a flat or straight line without
 *     information, so the card shows only the value. The other rules still apply, e.g. a multi-series constant shows the
 *     total. Values that are flat over the window are <em>not</em> enough: {@code io.queue.size} sits at 0 until it
 *     doesn't. Examples: {@code system.cpu.count}, {@code jvm.memory.limit}.</li>
 *     <li><strong>Limits</strong> ({@link #limit()}): meters in {@link #LIMITS} have an upper bound in another meter of
 *     the same source, matched series by series on the given attributes. The server sends no metadata about bounds, so
 *     the pairs are curated. Undefined limits (rule 6) count as no limit. A single-series meter shows its limit as a
 *     threshold line in the detail chart; a multi-series meter shows each series' limit in the tooltip ("45 MB of
 *     512 MB"), because per-series lines don't fit stacked areas and a total isn't meaningful when only some series
 *     have a limit. Examples: {@code memory_used_heap} → {@code memory_max_heap}, {@code jvm.memory.used} →
 *     {@code jvm.memory.limit} (OpenTelemetry).</li>
 *     <li><strong>Sparkline lines</strong> ({@link #lines()}): meters with more than one series that are not stacked
 *     (rule 7) draw lines on their card. Overlapping areas would hide each other: the largest area covers the plot.
 *     Single-series and stacked meters draw areas; the detail chart always draws such series as lines.
 *     Examples: {@code jvm.gc.pause} (Micrometer, a series per GC action), {@code gc_time}.</li>
 * </ol>
 *
 * @param kind      the chart kind
 * @param unit      the unit to display values in
 * @param histogram whether the detail chart shows bucket bars
 * @param stacked   whether the series are stacked
 * @param constant  whether the meter is shown without a chart on its card
 * @param limit     where the limit of the meter is, {@code null} if it has none
 * @param lines     whether the card's sparkline draws lines instead of areas
 */
record ChartPlan(ChartKind kind, MetricUnit unit, boolean histogram, boolean stacked, boolean constant, Limit limit,
        boolean lines) {

    /**
     * Where the limit of a meter is (rule 9).
     *
     * @param name   the name of the limit meter
     * @param source the source of the limit meter, the same as the one of the meter
     * @param keys   the attributes whose values must be equal in a series and its limit series; empty for single-series
     *               meters
     */
    record Limit(String name, MetricSource source, List<String> keys) {}

    /** A meter with a limit, identified by name and source. */
    record UsedMeter(String name, MetricSource source) {}


    /** Meters whose values are ratios between 0 and 1 (rule 3). */
    static final Set<String> RATIOS = Set.of("system.cpu.usage", "process.cpu.usage", "cpu_process_cpu_load",
            "jvm.gc.overhead", "jvm.memory.usage.after.gc");

    /** Units of Micrometer meters that the server reports without unit (rule 3). */
    static final Map<String, String> UNITS = Map.ofEntries(
            Map.entry("process.cpu.time", "ns"),
            Map.entry("gc_time", "seconds"),
            Map.entry("undertow.processing.time", "seconds"),
            Map.entry("jvm.gc.memory.allocated", "bytes"),
            Map.entry("jvm.gc.memory.promoted", "bytes"),
            Map.entry("undertow.bytes.received", "bytes"),
            Map.entry("undertow.bytes.sent", "bytes"),
            Map.entry("classloader_loaded_classes", "classes"),
            Map.entry("classloader_unloaded_classes", "classes"),
            Map.entry("jvm.classes.loaded.count", "classes"),
            Map.entry("jvm.classes.unloaded", "classes"),
            Map.entry("jvm.threads.started", "threads"),
            Map.entry("undertow.request.count", "{request}"),
            Map.entry("undertow.error.count", "{error}"),
            Map.entry("undertow.total.request.time", "seconds"),
            Map.entry("undertow.sessions.created", "{session}"),
            Map.entry("undertow.rejected.sessions", "{session}"),
            Map.entry("undertow.expired.sessions", "{session}"),
            Map.entry("undertow.active.sessions", "{session}"),
            Map.entry("undertow.highest.session.count", "{session}"),
            Map.entry("undertow.max.active.sessions", "{session}"));

    /** Gauges that only count up and are charted as counters (rule 2). */
    static final Set<String> CUMULATIVE = Set.of("cpu_process_cpu_time");

    /** Meters with a limit in another meter of the same source (rule 9). */
    static final Map<UsedMeter, Limit> LIMITS = Map.of(
            new UsedMeter("jvm.memory.used", MetricSource.OPENTELEMETRY),
            new Limit("jvm.memory.limit", MetricSource.OPENTELEMETRY, List.of("jvm.memory.pool.name", "jvm.memory.type")),
            new UsedMeter("jvm.memory.used", MetricSource.MICROMETER),
            new Limit("jvm.memory.max", MetricSource.MICROMETER, List.of("area", "id")),
            new UsedMeter("memory_used_heap", MetricSource.MICROMETER),
            new Limit("memory_max_heap", MetricSource.MICROMETER, List.of()),
            new UsedMeter("jvm.gc.live.data.size", MetricSource.MICROMETER),
            new Limit("jvm.gc.max.data.size", MetricSource.MICROMETER, List.of()),
            new UsedMeter("io.busy.task.thread.count", MetricSource.MICROMETER),
            new Limit("io.max.pool.size", MetricSource.MICROMETER, List.of("name", "type")));

    static final String ACTIVE = "active";
    static final String COUNT = "count";
    static final String SUM = "sum";
    static final String TOTAL = "total";
    static final String VALUE = "value";
    private static final List<String> COUNTER_STATISTICS = List.of(COUNT, SUM, TOTAL);
    /** Unit categories whose values add up (rule 7). */
    private static final Set<MetricUnit.Category> ADDITIVE = Set.of(MetricUnit.Category.COUNT, MetricUnit.Category.BYTES);

    /** Applies the rules to a meter. */
    static ChartPlan of(Meter meter) {
        ChartKind kind = kind(meter);
        MetricUnit unit = unit(meter);
        boolean stacked = stacked(meter, kind, unit);
        return new ChartPlan(kind, unit, hasBoundedBuckets(meter), stacked, MeterCatalog.isStatic(meter.name()),
                LIMITS.get(new UsedMeter(meter.name(), meter.source())), meter.series().size() > 1 && !stacked);
    }

    /** Whether values are rates per second. */
    boolean rate() {
        return kind == ChartKind.COUNTER;
    }

    /** Rule 3 for a single sample in the data table. */
    MetricUnit unit(MetricSample sample) {
        if (unit.category() == MetricUnit.Category.RATIO) {
            return unit;
        }
        MetricUnit reported = MetricUnit.of(sample.unit());
        return reported.category() == MetricUnit.Category.UNITLESS
                ? curated(sample.name(), sample.source()).orElse(reported)
                : reported;
    }

    /** Rule 4: the statistic plotted for a series, empty for gauge series without statistics. */
    Optional<String> statistic(Series series) {
        Set<String> statistics = series.statistics();
        return switch (kind) {
            case GAUGE -> statistics.contains(VALUE) ? Optional.of(VALUE)
                    : statistics.contains(ACTIVE) ? Optional.of(ACTIVE)
                    : statistics.stream().findFirst();
            case COUNTER -> Optional.of(COUNTER_STATISTICS.stream().filter(statistics::contains).findFirst().orElse(VALUE));
            case DISTRIBUTION -> Optional.of(statistics.contains(SUM) ? SUM : TOTAL);
        };
    }

    /** Rule 5: whether a series is drawn with step interpolation. */
    boolean step(Series series) {
        return kind == ChartKind.GAUGE
                && (series.discrete() || !series.statistics().contains(VALUE) && series.statistics().contains(ACTIVE));
    }

    /**
     * Rule 6: whether a value is defined. Negative values of byte gauges are undefined: Micrometer reports {@code -1}
     * for memory pools without a maximum.
     */
    boolean defined(double value) {
        return !(kind == ChartKind.GAUGE && unit.category() == MetricUnit.Category.BYTES && value < 0);
    }

    // ------------------------------------------------------ meter rules

    /** Rule 2. */
    private static ChartKind kind(Meter meter) {
        if (CUMULATIVE.contains(meter.name())) {
            return ChartKind.COUNTER;
        }
        return switch (meter.type()) {
            case COUNTER -> ChartKind.COUNTER;
            case TIMER, DISTRIBUTION_SUMMARY -> ChartKind.DISTRIBUTION;
            default -> ChartKind.GAUGE;
        };
    }

    /** Rule 1. */
    private static boolean hasBoundedBuckets(Meter meter) {
        return meter.series().stream().anyMatch(series -> series.latestBuckets().stream()
                .anyMatch(bucket -> bucket.lower() != null || bucket.upper() != null));
    }

    /** Rule 3. */
    private static MetricUnit unit(Meter meter) {
        boolean dimensionless = meter.source() == MetricSource.OPENTELEMETRY
                && MetricUnit.DIMENSIONLESS.equals(meter.unit().label());
        if (dimensionless || RATIOS.contains(meter.name())) {
            return MetricUnit.ratio();
        }
        return meter.unit().category() == MetricUnit.Category.UNITLESS
                ? curated(meter.name(), meter.source()).orElse(meter.unit())
                : meter.unit();
    }

    /** Rule 3: the curated unit of a Micrometer meter, for meters and samples reported without unit. */
    private static Optional<MetricUnit> curated(String name, MetricSource source) {
        return source == MetricSource.MICROMETER ? Optional.ofNullable(UNITS.get(name)).map(MetricUnit::of) : Optional.empty();
    }

    /** Rule 7. */
    private static boolean stacked(Meter meter, ChartKind kind, MetricUnit unit) {
        return kind == ChartKind.GAUGE && meter.series().size() > 1 && ADDITIVE.contains(unit.category());
    }
}
