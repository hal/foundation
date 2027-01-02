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
import org.jboss.hal.model.observability.Bucket;
import org.jboss.hal.model.observability.Meter;
import org.jboss.hal.model.observability.MeterCatalog;
import org.jboss.hal.model.observability.Meters;
import org.jboss.hal.model.observability.MetricSample;
import org.jboss.hal.model.observability.MetricUnit.Category;
import org.jboss.hal.model.observability.Reading;
import org.junit.jupiter.api.Test;

import static org.jboss.hal.op.observability.TestSamples.meter;
import static org.jboss.hal.op.observability.TestSamples.sample;
import static org.jboss.hal.op.observability.TestSamples.with;
import static org.jboss.hal.op.observability.TestSamples.withPercentiles;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MeterLinesTest {

    @Test
    void linesAreSortedByLabel() {
        List<Line> lines = MeterLines.sparkline(meter(
                sample("m", "micrometer", "GAUGE", "value", 1, 1, "id", "b"),
                sample("m", "micrometer", "GAUGE", "value", 1, 2, "id", "a")));

        assertEquals(List.of("id: a", "id: b"), lines.stream().map(Line::label).toList());
    }

    @Test
    void singleSeriesWithoutAttributesIsLabelledWithMeterName() {
        List<Line> lines = MeterLines.sparkline(meter(sample("m", "micrometer", "GAUGE", "value", 1, 1)));

        assertEquals(List.of("m"), lines.stream().map(Line::label).toList());
        assertEquals(List.of(new Reading(1, 1, -1)), lines.get(0).readings());
    }

    @Test
    void undefinedMaximaAreDropped() {
        List<Line> lines = MeterLines.sparkline(TelemetryFixtures.jvmMemoryMax());

        assertEquals(List.of("area: heap · id: G1 Eden Space", "area: heap · id: G1 Old Gen",
                "area: nonheap · id: Metaspace"), lines.stream().map(Line::label).toList());
        assertEquals(List.of(), lines.get(0).readings());
        assertEquals(2, lines.get(1).readings().size());
        assertEquals(List.of(), lines.get(2).readings());
    }

    @Test
    void totalsSumTheSeriesPerPoll() {
        List<Reading> totals = MeterLines.totals(MeterLines.sparkline(TelemetryFixtures.jvmThreadsStates()));

        assertEquals(List.of(TelemetryFixtures.T1, TelemetryFixtures.T2), totals.stream().map(Reading::time).toList());
        assertEquals(List.of(80.0, 80.0), totals.stream().map(Reading::value).toList());
    }

    @Test
    void totalsSkipUndefinedValues() {
        List<Reading> totals = MeterLines.totals(MeterLines.sparkline(TelemetryFixtures.jvmMemoryMax()));

        assertEquals(List.of(536_870_912.0, 536_870_912.0), totals.stream().map(Reading::value).toList());
    }

    @Test
    void stackedDomainStartsAtZeroAndCoversTheTotal() {
        assertArrayEquals(new double[]{0, 88}, MeterLines.stackedDomain(List.of(line(10, 20), line(30, 60))), 1e-9);
        assertArrayEquals(new double[]{0, 1}, MeterLines.stackedDomain(List.of(line(0, 0))), 1e-9);
        assertEquals(0, MeterLines.stackedDomain(List.of()).length);
    }

    @Test
    void limitMatchesSeriesByAttributes() {
        Meter used = TelemetryFixtures.jvmMemoryUsedOtel();
        List<Meter> meters = List.of(used, TelemetryFixtures.jvmMemoryLimit());
        ChartPlan plan = ChartPlan.of(used);

        // series are sorted by label: Eden, Old Gen
        assertEquals(List.of(), MeterLines.limit(plan, used.series().get(0), meters));
        assertEquals(List.of(536_870_912.0, 536_870_912.0),
                MeterLines.limit(plan, used.series().get(1), meters).stream().map(Reading::value).toList());
    }

    @Test
    void undefinedLimitIsNoLimit() {
        Meter used = TelemetryFixtures.jvmMemoryUsedMicrometer();
        List<Meter> meters = List.of(used, TelemetryFixtures.jvmMemoryMax());
        ChartPlan plan = ChartPlan.of(used);

        // Eden has -1 as maximum
        assertEquals(List.of(), MeterLines.limit(plan, used.series().get(0), meters));
        assertEquals(2, MeterLines.limit(plan, used.series().get(1), meters).size());
    }

    @Test
    void singleSeriesLimitNeedsNoKeys() {
        Meter used = TelemetryFixtures.memoryUsedHeap();
        List<Reading> limit = MeterLines.limit(ChartPlan.of(used), used.series().get(0),
                List.of(used, TelemetryFixtures.memoryMaxHeap()));

        assertEquals(List.of(536_870_912.0, 536_870_912.0), limit.stream().map(Reading::value).toList());
    }

    @Test
    void missingLimitMeterIsNoLimit() {
        Meter used = TelemetryFixtures.memoryUsedHeap();

        assertEquals(List.of(), MeterLines.limit(ChartPlan.of(used), used.series().get(0), List.of(used)));
        assertEquals(List.of(), MeterLines.limit(ChartPlan.of(TelemetryFixtures.jvmThreadsLive()),
                TelemetryFixtures.jvmThreadsLive().series().get(0), List.of()));
    }

    @Test
    void histogramSparklineIsMean() {
        List<Line> lines = MeterLines.sparkline(TelemetryFixtures.jvmGcDuration());

        assertEquals(1, lines.size());
        assertEquals(1, lines.get(0).readings().size());
        assertEquals(TelemetryFixtures.T2, lines.get(0).readings().get(0).time());
        assertEquals(0.0025, lines.get(0).readings().get(0).value(), 1e-9);
    }

    @Test
    void barsShowTheRecordingsWithinTheWindow() {
        Bars bars = MeterLines.bars(TelemetryFixtures.jvmGcDuration());

        assertEquals(List.of(new Bucket(null, 0.01, 2)), bars.buckets());
        assertEquals(Category.DURATION, bars.unit().category());
        assertEquals(TelemetryFixtures.T1, bars.from());
        assertEquals(TelemetryFixtures.T2, bars.to());
    }

    @Test
    void barsOfMeterWithoutBucketsAreEmpty() {
        Bars bars = MeterLines.bars(TelemetryFixtures.jvmThreadsLive());

        assertEquals(List.of(), bars.buckets());
    }

    @Test
    void counterSparklineIsRate() {
        List<Line> lines = MeterLines.sparkline(meter(
                sample("c", "micrometer", "COUNTER", "count", 1000, 10),
                sample("c", "micrometer", "COUNTER", "count", 3000, 20)));

        assertEquals(List.of(new Reading(3000, 5.0, -1)), lines.get(0).readings());
    }

    @Test
    void cumulativeGaugeSparklineIsRate() {
        List<Line> lines = MeterLines.sparkline(TelemetryFixtures.cpuProcessCpuTime());

        assertEquals(1, lines.get(0).readings().size());
        assertEquals(TelemetryFixtures.T2, lines.get(0).readings().get(0).time());
        assertEquals(0.05, lines.get(0).readings().get(0).value(), 1e-9);
    }

    @Test
    void openTelemetrySumCounterSparklineIsRate() {
        // monotonic OTel sums arrive as COUNTER with statistic "sum"
        ModelNode first = with(sample("c", "opentelemetry", "COUNTER", "sum", 1000, 10), "temporality", "CUMULATIVE");
        ModelNode second = with(sample("c", "opentelemetry", "COUNTER", "sum", 3000, 20), "temporality", "CUMULATIVE");
        first.get("start-time").set(500L);
        second.get("start-time").set(500L);

        List<Line> lines = MeterLines.sparkline(meter(first, second));

        assertEquals(1, lines.get(0).readings().size());
        assertEquals(3000, lines.get(0).readings().get(0).time());
        assertEquals(5.0, lines.get(0).readings().get(0).value());
    }

    @Test
    void distributionSparklineIsMean() {
        List<Line> lines = MeterLines.sparkline(timer());

        assertEquals(1, lines.size());
        assertEquals(List.of(new Reading(2000, 1.5, -1)), lines.get(0).readings());
    }

    @Test
    void distributionDetailHasMeanAndDashedMax() {
        List<Line> lines = MeterLines.detail(timer());

        assertEquals(List.of("mean", "max"), lines.stream().map(Line::label).toList());
        assertFalse(lines.get(0).dashed());
        assertTrue(lines.get(1).dashed());
    }

    @Test
    void distributionDetailAddsPercentilesAndPrefixesSeries() {
        List<Line> lines = MeterLines.detail(meter(
                sample("t", "micrometer", "TIMER", "count", 1000, 1, "uri", "/a"),
                withPercentiles(sample("t", "micrometer", "TIMER", "count", 2000, 2, "uri", "/a"), 0.5, 0.1, 0.99, 0.4),
                sample("t", "micrometer", "TIMER", "count", 1000, 1, "uri", "/b")));

        assertEquals(List.of("uri: /a · p50", "uri: /a · p99"), lines.stream().map(Line::label).toList());
    }

    @Test
    void discreteGaugesAreSteps() {
        assertTrue(MeterLines.detail(meter(with(sample("d", "micrometer", "GAUGE", "value", 1, 1), "discrete", true)))
                .get(0).step());
        assertFalse(MeterLines.detail(meter(sample("d", "micrometer", "GAUGE", "value", 1, 1))).get(0).step());
    }

    @Test
    void pairedTimeCounterSparklineIsMeanTimePerRequest() {
        Meter time = MeterCatalog.withMeans(Meters.of(List.of(
                new MetricSample(sample("undertow.request.count", "micrometer", "COUNTER", "count", 1000, 10)),
                new MetricSample(sample("undertow.request.count", "micrometer", "COUNTER", "count", 6000, 20)),
                new MetricSample(sample("undertow.total.request.time", "micrometer", "COUNTER", "count", 1000, 0.1)),
                new MetricSample(sample("undertow.total.request.time", "micrometer", "COUNTER", "count", 6000, 0.4)))))
                .get(1);
        ChartPlan plan = ChartPlan.of(time);

        assertEquals("undertow.total.request.time", time.name());
        assertFalse(plan.rate());
        assertEquals(Category.DURATION, plan.unit().category());
        List<Reading> means = MeterLines.sparkline(time).get(0).readings();
        assertEquals(1, means.size());
        assertEquals(6000, means.get(0).time());
        assertEquals(0.03, means.get(0).value(), 1e-9);
    }

    private static org.jboss.hal.model.observability.Meter timer() {
        return meter(
                sample("t", "micrometer", "TIMER", "count", 1000, 4),
                with(sample("t", "micrometer", "TIMER", "total", 1000, 10), "unit", "seconds"),
                with(sample("t", "micrometer", "TIMER", "max", 1000, 3), "unit", "seconds"),
                sample("t", "micrometer", "TIMER", "count", 2000, 6),
                with(sample("t", "micrometer", "TIMER", "total", 2000, 13), "unit", "seconds"),
                with(sample("t", "micrometer", "TIMER", "max", 2000, 2), "unit", "seconds"));
    }

    @Test
    void sparklineDomainPadsTheRange() {
        double[] domain = MeterLines.sparklineDomain(List.of(line(10, 20), line(30)));

        assertArrayEquals(new double[]{8, 32}, domain, 1e-9);
    }

    @Test
    void sparklineDomainCentresFlatSeries() {
        assertArrayEquals(new double[]{5, 15}, MeterLines.sparklineDomain(List.of(line(10, 10))), 1e-9);
        assertArrayEquals(new double[]{-15, -5}, MeterLines.sparklineDomain(List.of(line(-10))), 1e-9);
        assertArrayEquals(new double[]{-1, 1}, MeterLines.sparklineDomain(List.of(line(0, 0))), 1e-9);
    }

    @Test
    void sparklineDomainIsEmptyWithoutData() {
        assertEquals(0, MeterLines.sparklineDomain(List.of()).length);
        assertEquals(0, MeterLines.sparklineDomain(List.of(line(Double.NaN))).length);
    }

    @Test
    void sparklineDomainIgnoresNaNMixedWithFiniteValues() {
        assertArrayEquals(new double[]{9, 21}, MeterLines.sparklineDomain(List.of(line(Double.NaN, 10, 20))), 1e-9);
    }

    @Test
    void sparklineDomainPadsAllNegativeRange() {
        assertArrayEquals(new double[]{-32, -8}, MeterLines.sparklineDomain(List.of(line(-10, -20), line(-30))), 1e-9);
    }

    private static Line line(double... values) {
        List<Reading> readings = new ArrayList<>();
        for (int i = 0; i < values.length; i++) {
            readings.add(new Reading(i, values[i], -1));
        }
        return new Line("l", readings, false, false);
    }
}
