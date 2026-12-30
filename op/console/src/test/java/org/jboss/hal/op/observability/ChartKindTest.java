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

import org.junit.jupiter.api.Test;

import static org.jboss.hal.op.observability.ChartKind.COUNTER;
import static org.jboss.hal.op.observability.ChartKind.DISTRIBUTION;
import static org.jboss.hal.op.observability.ChartKind.GAUGE;
import static org.jboss.hal.op.observability.ChartKind.HISTOGRAM;
import static org.jboss.hal.op.observability.TestSamples.meter;
import static org.jboss.hal.op.observability.TestSamples.sample;
import static org.jboss.hal.op.observability.TestSamples.withBuckets;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ChartKindTest {

    @Test
    void classifiesByTypeAndBuckets() {
        assertEquals(GAUGE, ChartKind.of(meter(sample("jvm.threads.live", "micrometer", "GAUGE", "value", 1, 5))));
        assertEquals(COUNTER, ChartKind.of(meter(sample("jvm.gc.memory.allocated", "micrometer", "COUNTER", "count", 1, 5))));
        assertEquals(DISTRIBUTION, ChartKind.of(meter(sample("jvm.gc.pause", "micrometer", "TIMER", "count", 1, 5))));
        assertEquals(DISTRIBUTION, ChartKind.of(meter(sample("x", "opentelemetry", "DISTRIBUTION_SUMMARY", "count", 1, 5))));
        assertEquals(HISTOGRAM, ChartKind.of(meter(withBuckets(
                sample("jvm.gc.duration", "opentelemetry", "DISTRIBUTION_SUMMARY", "count", 1, 31),
                new double[]{0.01}, new long[]{29, 2}))));
    }

    @Test
    void bucketsWithoutBoundsAreNoHistogram() {
        assertEquals(DISTRIBUTION, ChartKind.of(meter(withBuckets(
                sample("otel.sdk.duration", "opentelemetry", "DISTRIBUTION_SUMMARY", "count", 1, 5055),
                new double[]{}, new long[]{5055}))));
    }

    @Test
    void unknownTypeIsGauge() {
        assertEquals(GAUGE, ChartKind.of(meter(sample("x", "micrometer", "OTHER", "value", 1, 5))));
    }
}
