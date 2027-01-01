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

import org.junit.jupiter.api.Test;

import static org.jboss.hal.model.observability.Samples.sample;
import static org.jboss.hal.model.observability.Samples.sampleWithoutValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MetricSampleTest {

    @Test
    void readsTypedFields() {
        MetricSample s = sample("jvm.memory.used", "micrometer", "GAUGE", "value", 1000L, 42.0,
                "id", "G1 Eden", "area", "heap").withUnit("bytes");

        assertEquals("jvm.memory.used", s.name());
        assertEquals(MetricSource.MICROMETER, s.source());
        assertEquals(1000L, s.timestamp());
        assertEquals(MeterType.GAUGE, s.meterType());
        assertEquals("value", s.statistic());
        assertEquals(Map.of("area", "heap", "id", "G1 Eden"), s.attributes());
        assertEquals(List.of("area", "id"), List.copyOf(s.attributes().keySet()));
        assertTrue(s.hasValue());
        assertEquals(42.0, s.value());
        assertEquals("bytes", s.unit());
        assertEquals(-1L, s.startTime());
        assertEquals(Temporality.UNDEFINED, s.temporality());
        assertFalse(s.discrete());
    }

    @Test
    void readsOpenTelemetryFields() {
        MetricSample s = sample("jvm.cpu.time", "opentelemetry", "COUNTER", "count", 2000L, 3.5)
                .withTemporality("CUMULATIVE", 500L);

        assertEquals(MetricSource.OPENTELEMETRY, s.source());
        assertEquals(Temporality.CUMULATIVE, s.temporality());
        assertEquals(500L, s.startTime());
    }

    @Test
    void bucketsDeriveLowerBoundsAndOpenEnd() {
        MetricSample s = sample("jvm.gc.duration", "opentelemetry", "DISTRIBUTION_SUMMARY", "count", 1000L, 31)
                .withBuckets(new double[]{0.01, 0.1}, new long[]{29, 2, 0});

        assertEquals(List.of(new Bucket(null, 0.01, 29), new Bucket(0.01, 0.1, 2), new Bucket(0.1, null, 0)),
                s.buckets());
    }

    @Test
    void percentilesAreSortedByRank() {
        MetricSample s = sample("http.requests", "micrometer", "TIMER", "count", 1000L, 10)
                .withPercentiles("seconds", 0.99, 0.5, 0.5, 0.1);

        assertEquals(List.of(new Percentile(0.5, 0.1), new Percentile(0.99, 0.5)), s.percentiles());
        assertEquals("seconds", s.percentileUnit());
    }


    @Test
    void bucketsAndPercentilesAreParsedOnce() {
        MetricSample s = sample("http.requests", "micrometer", "TIMER", "count", 1000L, 10)
                .withBuckets(new double[]{0.01}, new long[]{9, 1})
                .withPercentiles("seconds", 0.5, 0.1);

        assertSame(s.buckets(), s.buckets());
        assertSame(s.percentiles(), s.percentiles());
    }

    @Test
    void unknownEnumsAreUndefined() {
        MetricSample s = sample("x", "foo", "BAR", "value", 1L, 1);

        assertEquals(MetricSource.UNDEFINED, s.source());
        assertEquals(MeterType.UNDEFINED, s.meterType());
    }

    @Test
    void undefinedValueHasNoValue() {
        assertFalse(sampleWithoutValue("x", "micrometer", "GAUGE", "value", 1L).hasValue());
        assertFalse(sample("x", "micrometer", "GAUGE", "value", 1L, Double.NaN).hasValue());
    }

    @Test
    void optionalFieldsDefaultToEmpty() {
        MetricSample s = sample("x", "micrometer", "GAUGE", "value", 1L, 1);
        s.remove("attributes");

        assertEquals(Map.of(), s.attributes());
        assertEquals("", s.unit());
        assertEquals(List.of(), s.buckets());
        assertEquals(List.of(), s.percentiles());
        assertEquals("", s.bucketUnit());
    }

    @Test
    void sourceIds() {
        assertEquals("micrometer", MetricSource.MICROMETER.id());
        assertEquals(MetricSource.OPENTELEMETRY, MetricSource.of("opentelemetry"));
        assertEquals(MetricSource.UNDEFINED, MetricSource.of(""));
        assertEquals(MetricSource.UNDEFINED, MetricSource.of(null));
    }
}
