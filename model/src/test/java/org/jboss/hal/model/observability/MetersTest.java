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

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.jboss.hal.model.observability.Samples.sample;
import static org.jboss.hal.model.observability.Samples.sampleWithoutValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MetersTest {

    @Test
    void emptyReplyYieldsNoMeters() {
        assertEquals(List.of(), Meters.of(List.of()));
    }

    @Test
    void groupsByIdentityAndTagSet() {
        List<Meter> meters = Meters.of(List.of(
                sample("jvm.memory.used", "micrometer", "GAUGE", "value", 1000, 1, "id", "Eden").withUnit("bytes"),
                sample("jvm.memory.used", "micrometer", "GAUGE", "value", 1000, 2, "id", "Old").withUnit("bytes"),
                sample("jvm.memory.used", "opentelemetry", "GAUGE", "value", 1000, 3, "id", "Eden").withUnit("By"),
                sample("jvm.memory.used", "micrometer", "GAUGE", "value", 2000, 4, "id", "Eden").withUnit("bytes")));

        assertEquals(2, meters.size());
        Meter micrometer = meters.get(0);
        assertEquals("jvm.memory.used", micrometer.name());
        assertEquals(MetricSource.MICROMETER, micrometer.source());
        assertEquals(MeterType.GAUGE, micrometer.type());
        assertEquals(List.of("id: Eden", "id: Old"), micrometer.series().stream().map(Series::label).toList());
        assertEquals(List.of(new Reading(1000, 1, -1), new Reading(2000, 4, -1)),
                micrometer.series().get(0).readings("value"));
        assertEquals(MetricUnit.Category.BYTES, micrometer.unit().category());
        assertEquals(MetricSource.OPENTELEMETRY, meters.get(1).source());
    }

    @Test
    void keepsStatisticsApartWithinASeries() {
        List<Meter> meters = Meters.of(List.of(
                sample("jvm.gc.pause", "micrometer", "TIMER", "count", 1000, 3, "gc", "G1"),
                sample("jvm.gc.pause", "micrometer", "TIMER", "total", 1000, 0.5, "gc", "G1").withUnit("seconds"),
                sample("jvm.gc.pause", "micrometer", "TIMER", "max", 1000, 0.2, "gc", "G1").withUnit("seconds")));

        assertEquals(1, meters.size());
        Series series = meters.get(0).series().get(0);
        assertEquals(Set.of("count", "total", "max"), series.statistics());
        assertEquals(List.of(new Reading(1000, 0.5, -1)), series.readings("total"));
        assertEquals(List.of(), series.readings("value"));
        assertEquals(MetricUnit.Category.DURATION, meters.get(0).unit().category());
        assertEquals(3, series.samples().size());
    }

    @Test
    void skipsSamplesWithoutFiniteValue() {
        List<Meter> meters = Meters.of(List.of(
                sampleWithoutValue("a", "micrometer", "GAUGE", "value", 1000),
                sample("a", "micrometer", "GAUGE", "value", 2000, Double.NaN),
                sample("b", "micrometer", "GAUGE", "value", 1000, Double.NaN),
                sample("a", "micrometer", "GAUGE", "value", 3000, 7)));

        assertEquals(1, meters.size());
        assertEquals(List.of(new Reading(3000, 7, -1)), meters.get(0).series().get(0).readings("value"));
    }

    @Test
    void readingsAreTimeOrderedEvenIfRepliesAreNot() {
        List<Meter> meters = Meters.of(List.of(
                sample("a", "micrometer", "GAUGE", "value", 3000, 3),
                sample("a", "micrometer", "GAUGE", "value", 1000, 1),
                sample("a", "micrometer", "GAUGE", "value", 2000, 2)));

        assertEquals(List.of(1000L, 2000L, 3000L),
                meters.get(0).series().get(0).readings("value").stream().map(Reading::time).toList());
    }

    @Test
    void sortsMetersByNameThenSource() {
        List<Meter> meters = Meters.of(List.of(
                sample("b", "micrometer", "GAUGE", "value", 1, 1),
                sample("a", "opentelemetry", "GAUGE", "value", 1, 1),
                sample("A", "micrometer", "GAUGE", "value", 1, 1),
                sample("a", "micrometer", "GAUGE", "value", 1, 1)));

        assertEquals(List.of("A|MICROMETER", "a|MICROMETER", "a|OPENTELEMETRY", "b|MICROMETER"),
                meters.stream().map(m -> m.name() + "|" + m.source()).toList());
    }

    @Test
    void keysDistinguishTypeAndTemporality() {
        List<Meter> meters = Meters.of(List.of(
                sample("x", "opentelemetry", "COUNTER", "count", 1, 1).withTemporality("CUMULATIVE", 0),
                sample("x", "opentelemetry", "COUNTER", "count", 1, 1).withTemporality("DELTA", 0)));

        assertEquals(2, meters.size());
        assertEquals("x|opentelemetry|COUNTER|CUMULATIVE", meters.get(0).key());
        assertEquals(Temporality.DELTA, meters.get(1).temporality());
    }

    @Test
    void seriesExposeStartTimesBucketsPercentilesAndDiscrete() {
        List<Meter> meters = Meters.of(List.of(
                sample("h", "opentelemetry", "DISTRIBUTION_SUMMARY", "count", 1000, 2)
                        .withTemporality("CUMULATIVE", 10)
                        .withBuckets(new double[]{0.1}, new long[]{1, 1}),
                sample("h", "opentelemetry", "DISTRIBUTION_SUMMARY", "count", 2000, 5)
                        .withTemporality("CUMULATIVE", 10)
                        .withBuckets(new double[]{0.1}, new long[]{4, 1})
                        .withPercentiles("s", 0.5, 0.05)));

        Series series = meters.get(0).series().get(0);
        assertEquals(List.of(new Reading(1000, 2, 10), new Reading(2000, 5, 10)), series.readings("count"));
        assertEquals(List.of(new Bucket(null, 0.1, 4), new Bucket(0.1, null, 1)), series.latestBuckets());
        assertEquals(List.of(new Percentile(0.5, 0.05)), series.latestPercentiles());
        assertEquals(Map.of(0.5, List.of(new Reading(2000, 0.05, 10))), series.percentileReadings());
        assertEquals("s", series.percentileUnit());
        assertEquals("", series.label());
    }

    @Test
    void discreteFollowsLatestSample() {
        List<Meter> meters = Meters.of(List.of(
                sample("d", "micrometer", "GAUGE", "value", 1000, 1).withDiscrete(true)));

        assertTrue(meters.get(0).series().get(0).discrete());
    }
}
