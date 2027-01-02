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
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.jboss.hal.model.observability.Meter;
import org.jboss.hal.model.observability.MetricSource;
import org.jboss.hal.model.observability.MetricUnit;
import org.jboss.hal.model.observability.MetricUnit.Category;
import org.jboss.hal.model.observability.Series;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

import static org.jboss.hal.op.observability.ChartKind.COUNTER;
import static org.jboss.hal.op.observability.ChartKind.DISTRIBUTION;
import static org.jboss.hal.op.observability.ChartKind.GAUGE;
import static org.jboss.hal.op.observability.TestSamples.meter;
import static org.jboss.hal.op.observability.TestSamples.sample;
import static org.jboss.hal.op.observability.TestSamples.with;
import static org.jboss.hal.op.observability.TestSamples.withBuckets;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

/**
 * Specification of {@link ChartPlan}: one row per meter taken from a real {@code read-telemetry} result, plus edge cases for
 * the precedence between rules. A new rule adds rows here.
 */
class ChartPlanTest {

    /**
     * @param name      the meter name, used as test name
     * @param meter     the meter under test
     * @param kind      expected chart kind (rules 1 and 2)
     * @param unit      expected category of the display unit (rule 3)
     * @param statistic expected statistic of the first series (rule 4), {@code null} for none
     * @param step      expected step interpolation of the first series (rule 5)
     * @param stacked   expected stacking (rule 7)
     * @param constant  expected constant presentation (rule 8)
     * @param histogram expected bucket bars in the detail chart (rule 1)
     */
    private record Row(String name, Supplier<Meter> meter, ChartKind kind, Category unit, String statistic,
            boolean step, boolean stacked, boolean constant, boolean histogram) {}

    private static final List<Row> ROWS = List.of(
            // micrometer
            new Row("jvm.threads.live", TelemetryFixtures::jvmThreadsLive, GAUGE, Category.COUNT, "value", false, false,
                    false, false),
            new Row("process.cpu.usage", TelemetryFixtures::processCpuUsage, GAUGE, Category.RATIO, "value", false,
                    false, false, false),
            new Row("cpu_process_cpu_load", TelemetryFixtures::cpuProcessCpuLoad, GAUGE, Category.RATIO, "value", false,
                    false, false, false),
            new Row("cpu_system_load_average", TelemetryFixtures::cpuSystemLoadAverage, GAUGE, Category.UNITLESS, "value",
                    false, false, false, false),
            new Row("jvm.memory.max", TelemetryFixtures::jvmMemoryMax, GAUGE, Category.BYTES, "value", false, true, true,
                    false),
            new Row("jvm.threads.states", TelemetryFixtures::jvmThreadsStates, GAUGE, Category.COUNT, "value", false,
                    true, false, false),
            new Row("system.cpu.count", TelemetryFixtures::systemCpuCount, GAUGE, Category.UNITLESS, "value", false,
                    false, true, false),
            new Row("jvm_uptime", TelemetryFixtures::jvmUptime, GAUGE, Category.DURATION, "value", false, false, true, false),
            new Row("cpu_process_cpu_time", TelemetryFixtures::cpuProcessCpuTime, COUNTER, Category.DURATION, "value",
                    false, false, false, false),
            new Row("jvm.threads.started", TelemetryFixtures::jvmThreadsStarted, COUNTER, Category.COUNT, "count",
                    false, false, false, false),
            new Row("process.cpu.time", TelemetryFixtures::processCpuTime, COUNTER, Category.DURATION, "count",
                    false, false, false, false),
            new Row("jvm.gc.pause", TelemetryFixtures::jvmGcPause, DISTRIBUTION, Category.DURATION, "total", false,
                    false, false, false),
            // opentelemetry
            new Row("jvm.cpu.recent_utilization", TelemetryFixtures::jvmCpuRecentUtilization, GAUGE, Category.RATIO,
                    "value", false, false, false, false),
            new Row("jvm.thread.count", TelemetryFixtures::jvmThreadCount, GAUGE, Category.COUNT, "value", true, true,
                    false, false),
            new Row("jvm.memory.limit", TelemetryFixtures::jvmMemoryLimit, GAUGE, Category.BYTES, "value", true, false,
                    true, false),
            new Row("jvm.cpu.time", TelemetryFixtures::jvmCpuTime, COUNTER, Category.DURATION, "sum", false, false,
                    false, false),
            new Row("otel.sdk.metric_reader.collection.duration", TelemetryFixtures::otelCollectionDuration,
                    DISTRIBUTION, Category.DURATION, "sum", false, false, false, false),
            new Row("jvm.gc.duration", TelemetryFixtures::jvmGcDuration, DISTRIBUTION, Category.DURATION, "sum", false,
                    false, false, true));

    @TestFactory
    Stream<DynamicTest> realMeters() {
        return ROWS.stream().map(row -> dynamicTest(row.name(), () -> {
            Meter meter = row.meter().get();
            ChartPlan plan = ChartPlan.of(meter);
            Series first = meter.series().get(0);
            assertAll(
                    () -> assertEquals(row.kind(), plan.kind(), "kind"),
                    () -> assertEquals(row.unit(), plan.unit().category(), "unit"),
                    () -> assertEquals(Optional.ofNullable(row.statistic()), plan.statistic(first), "statistic"),
                    () -> assertEquals(row.step(), plan.step(first), "step"),
                    () -> assertEquals(row.stacked(), plan.stacked(), "stacked"),
                    () -> assertEquals(row.constant(), plan.constant(), "constant"),
                    () -> assertEquals(row.histogram(), plan.histogram(), "histogram"));
        }));
    }

    // ------------------------------------------------------ rule 1: bounded buckets

    @Test
    void boundedBucketsAddBarsButKeepTheTrendOfTheType() {
        ChartPlan plan = ChartPlan.of(meter(withBuckets(
                sample("x", "micrometer", "TIMER", "count", 1, 31),
                new double[]{0.01}, new long[]{29, 2})));

        assertTrue(plan.histogram());
        assertEquals(DISTRIBUTION, plan.kind());
    }

    @Test
    void unboundedBucketIsNoHistogram() {
        assertFalse(ChartPlan.of(meter(withBuckets(
                sample("x", "opentelemetry", "DISTRIBUTION_SUMMARY", "count", 1, 5),
                new double[]{}, new long[]{5}))).histogram());
    }

    // ------------------------------------------------------ rule 2: meter type

    @Test
    void unknownTypeIsGauge() {
        assertEquals(GAUGE, ChartPlan.of(meter(sample("x", "micrometer", "OTHER", "value", 1, 5))).kind());
    }

    // ------------------------------------------------------ rule 3: ratios

    @Test
    void ratioNameWinsOverReportedUnit() {
        assertEquals(Category.RATIO, ChartPlan.of(meter(
                with(sample("system.cpu.usage", "micrometer", "GAUGE", "value", 1, 0.1), "unit", "seconds")))
                .unit().category());
    }

    @Test
    void unitOneIsRatioOnlyForOpenTelemetry() {
        assertEquals(Category.RATIO, ChartPlan.of(meter(
                with(sample("x.utilization", "opentelemetry", "GAUGE", "value", 1, 0.5), "unit", "1"))).unit().category());
        assertEquals(Category.UNITLESS, ChartPlan.of(meter(
                with(sample("x", "micrometer", "GAUGE", "value", 1, 0.5), "unit", "1"))).unit().category());
    }

    @Test
    void samplesOfRatioMetersAreRatios() {
        Meter meter = TelemetryFixtures.processCpuUsage();
        assertEquals(Category.RATIO, ChartPlan.of(meter).unit(meter.series().get(0).samples().get(0)).category());
    }

    @Test
    void curatedUnitIsInNanoseconds() {
        MetricUnit unit = ChartPlan.of(TelemetryFixtures.processCpuTime()).unit();
        assertEquals(1e-9, unit.factor());
    }

    @Test
    void reportedUnitWinsOverCuratedUnit() {
        assertEquals(1.0, ChartPlan.of(meter(
                with(sample("process.cpu.time", "micrometer", "COUNTER", "total", 1, 5), "unit", "seconds")))
                .unit().factor());
    }

    @Test
    void curatedCountNounIsPluralised() {
        MetricUnit unit = ChartPlan.of(meter(sample("undertow.request.count", "micrometer", "COUNTER", "count", 1, 5)))
                .unit();
        assertEquals(Category.COUNT, unit.category());
        assertEquals("requests", unit.label(2));
    }

    @Test
    void undertowSessionCountersCountSessions() {
        for (String name : List.of("undertow.sessions.created", "undertow.rejected.sessions", "undertow.expired.sessions")) {
            MetricUnit unit = ChartPlan.of(meter(sample(name, "micrometer", "COUNTER", "count", 1, 5))).unit();
            assertEquals(Category.COUNT, unit.category(), name);
            assertEquals("sessions", unit.label(0), name);
        }
    }

    @Test
    void undertowSessionGaugesCountSessions() {
        for (String name : List.of("undertow.active.sessions", "undertow.highest.session.count",
                "undertow.max.active.sessions")) {
            MetricUnit unit = ChartPlan.of(meter(sample(name, "micrometer", "GAUGE", "value", 1, 5))).unit();
            assertEquals(Category.COUNT, unit.category(), name);
            assertEquals("sessions", unit.label(0), name);
        }
    }

    @Test
    void staticMetersAreConstant() {
        assertTrue(ChartPlan.of(meter(sample("undertow.max.active.sessions", "micrometer", "GAUGE", "value", 1, -1)))
                .constant());
    }

    @Test
    void undertowTotalRequestTimeIsInSeconds() {
        MetricUnit unit = ChartPlan.of(meter(sample("undertow.total.request.time", "micrometer", "COUNTER", "count", 1, 5)))
                .unit();
        assertEquals(Category.DURATION, unit.category());
        assertEquals(1.0, unit.factor());
    }

    @Test
    void curatedUnitOnlyForMicrometer() {
        assertEquals(Category.UNITLESS, ChartPlan.of(meter(
                sample("process.cpu.time", "opentelemetry", "COUNTER", "sum", 1, 5))).unit().category());
    }

    @Test
    void samplesWithoutUnitOfCuratedMetersGetTheCuratedUnit() {
        Meter meter = TelemetryFixtures.processCpuTime();
        assertEquals(Category.DURATION, ChartPlan.of(meter).unit(meter.series().get(0).samples().get(0)).category());
    }

    @Test
    void samplesOfOtherMetersKeepTheirUnit() {
        Meter meter = TelemetryFixtures.jvmGcPause();
        ChartPlan plan = ChartPlan.of(meter);
        List<Category> categories = meter.series().get(0).samples().stream()
                .map(sample -> plan.unit(sample).category())
                .distinct()
                .sorted()
                .toList();

        // count has no unit, total and max are seconds
        assertEquals(List.of(Category.DURATION, Category.UNITLESS), categories);
    }

    // ------------------------------------------------------ rule 4: statistic

    @Test
    void gaugeFallsBackToActiveThenFirstStatistic() {
        assertEquals(Optional.of("active"), statistic("GAUGE", "active"));
        assertEquals(Optional.of("foo"), statistic("GAUGE", "foo"));
    }

    @Test
    void counterPrefersCountThenSumThenTotalThenValue() {
        assertEquals(Optional.of("total"), statistic("COUNTER", "total"));
        assertEquals(Optional.of("value"), statistic("COUNTER", "value"));
        assertEquals(Optional.of("value"), statistic("COUNTER", "foo"));
    }

    @Test
    void distributionUsesSumOrTotal() {
        assertEquals(Optional.of("total"), statistic("TIMER", "count"));
    }

    // ------------------------------------------------------ rule 5: step

    @Test
    void activeOnlyGaugeIsStep() {
        Meter meter = meter(sample("g", "micrometer", "GAUGE", "active", 1, 1));
        assertTrue(ChartPlan.of(meter).step(meter.series().get(0)));
    }

    @Test
    void stepOnlyAppliesToGauges() {
        Meter meter = meter(with(sample("c", "opentelemetry", "COUNTER", "sum", 1, 1), "discrete", true));
        assertFalse(ChartPlan.of(meter).step(meter.series().get(0)));
    }

    // ------------------------------------------------------ rule 6: undefined values

    @Test
    void negativeBytesOfGaugesAreUndefined() {
        ChartPlan plan = ChartPlan.of(TelemetryFixtures.jvmMemoryMax());

        assertFalse(plan.defined(-1));
        assertTrue(plan.defined(0));
        assertTrue(plan.defined(536_870_912));
    }

    @Test
    void negativeValuesOfOtherUnitsAndKindsStayDefined() {
        // a negative count gauge is unusual, but not the "no maximum" convention
        assertTrue(ChartPlan.of(meter(with(sample("g", "micrometer", "GAUGE", "value", 1, -1), "unit", "threads")))
                .defined(-1));
        assertTrue(ChartPlan.of(meter(with(sample("c", "micrometer", "COUNTER", "count", 1, -1), "unit", "bytes")))
                .defined(-1));
    }

    // ------------------------------------------------------ rule 7: stacking

    @Test
    void multiSeriesGaugesWithoutCountOrBytesAreNotStacked() {
        assertFalse(ChartPlan.of(meter(
                sample("io.connection.count", "micrometer", "GAUGE", "value", 1, 1, "name", "a"),
                sample("io.connection.count", "micrometer", "GAUGE", "value", 1, 2, "name", "b"))).stacked());
        assertFalse(ChartPlan.of(meter(
                with(sample("system.cpu.usage", "micrometer", "GAUGE", "value", 1, 0.1, "cpu", "0"), "unit", "bytes"),
                with(sample("system.cpu.usage", "micrometer", "GAUGE", "value", 1, 0.2, "cpu", "1"), "unit", "bytes")))
                .stacked());
    }

    @Test
    void onlyGaugesAreStacked() {
        assertFalse(ChartPlan.of(meter(
                with(sample("undertow.bytes.sent", "micrometer", "COUNTER", "count", 1, 1, "name", "a"), "unit", "bytes"),
                with(sample("undertow.bytes.sent", "micrometer", "COUNTER", "count", 1, 2, "name", "b"), "unit", "bytes")))
                .stacked());
    }

    // ------------------------------------------------------ rule 8: constant meters

    @Test
    void flatGaugesThatAreNotListedKeepTheirChart() {
        // io.queue.size sits at 0 until it doesn't
        assertFalse(ChartPlan.of(meter(
                sample("io.queue.size", "micrometer", "GAUGE", "value", 1, 0),
                sample("io.queue.size", "micrometer", "GAUGE", "value", 2, 0))).constant());
    }

    @Test
    void constantNamesApplyToBothSources() {
        assertTrue(ChartPlan.of(meter(sample("jvm.cpu.count", "opentelemetry", "GAUGE", "value", 1, 10))).constant());
        assertTrue(ChartPlan.of(meter(sample("cpu_available_processors", "micrometer", "GAUGE", "value", 1, 10)))
                .constant());
    }

    // ------------------------------------------------------ rule 9: limits

    @Test
    void usedMetersReferenceTheirLimit() {
        assertEquals(new ChartPlan.Limit("jvm.memory.limit", MetricSource.OPENTELEMETRY,
                List.of("jvm.memory.pool.name", "jvm.memory.type")),
                ChartPlan.of(TelemetryFixtures.jvmMemoryUsedOtel()).limit());
        assertEquals(new ChartPlan.Limit("jvm.memory.max", MetricSource.MICROMETER, List.of("area", "id")),
                ChartPlan.of(TelemetryFixtures.jvmMemoryUsedMicrometer()).limit());
        assertEquals(new ChartPlan.Limit("memory_max_heap", MetricSource.MICROMETER, List.of()),
                ChartPlan.of(TelemetryFixtures.memoryUsedHeap()).limit());
    }

    @Test
    void otherMetersHaveNoLimit() {
        assertNull(ChartPlan.of(TelemetryFixtures.jvmThreadsLive()).limit());
        assertNull(ChartPlan.of(TelemetryFixtures.jvmMemoryLimit()).limit());
    }

    @Test
    void limitsAreSourceSpecific() {
        // memory_used_heap is a Micrometer name
        assertNull(ChartPlan.of(meter(sample("memory_used_heap", "opentelemetry", "GAUGE", "value", 1, 1))).limit());
    }

    // ------------------------------------------------------ rule 10: sparkline lines

    @Test
    void multiSeriesMetersThatAreNotStackedDrawLines() {
        // unitless: not stacked (rule 7)
        assertTrue(ChartPlan.of(meter(
                sample("x", "micrometer", "GAUGE", "value", 1, 0.5, "id", "a"),
                sample("x", "micrometer", "GAUGE", "value", 1, 0.7, "id", "b"))).lines());
    }

    @Test
    void stackedAndSingleSeriesMetersDrawAreas() {
        assertFalse(ChartPlan.of(TelemetryFixtures.jvmThreadsStates()).lines());
        assertFalse(ChartPlan.of(TelemetryFixtures.jvmThreadsLive()).lines());
    }

    // ------------------------------------------------------ helpers

    private static Optional<String> statistic(String type, String statistic) {
        Meter meter = meter(sample("m", "micrometer", type, statistic, 1, 1));
        return ChartPlan.of(meter).statistic(meter.series().get(0));
    }
}
