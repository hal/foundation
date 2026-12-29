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

import java.util.Map;

import org.jboss.hal.model.observability.MetricSource;
import org.junit.jupiter.api.Test;

import static org.jboss.hal.op.observability.TestSamples.meter;
import static org.jboss.hal.op.observability.TestSamples.sample;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObservabilityFilterTest {

    @Test
    void roundTripsQuery() {
        ObservabilityFilter f = new ObservabilityFilter("foo.war", MetricSource.MICROMETER, "jvm.mem");

        assertEquals(Map.of("deployment", "foo.war", "source", "micrometer", "filter", "jvm.mem"), f.toQuery());
        assertEquals(f, ObservabilityFilter.of(f.toQuery()));
        assertEquals(Map.of(), ObservabilityFilter.DEFAULT.toQuery());
        assertEquals(ObservabilityFilter.DEFAULT, ObservabilityFilter.of(Map.of()));
    }

    @Test
    void unknownSourceFallsBackToAll() {
        assertEquals(MetricSource.UNDEFINED, ObservabilityFilter.of(Map.of("source", "bogus")).source());
    }

    @Test
    void matchesNameCaseInsensitively() {
        ObservabilityFilter f = ObservabilityFilter.DEFAULT.withText("JVM.Mem");

        assertTrue(f.matches(meter(sample("jvm.memory.used", "micrometer", "GAUGE", "value", 1, 1))));
        assertFalse(f.matches(meter(sample("process.cpu.usage", "micrometer", "GAUGE", "value", 1, 1))));
        assertTrue(ObservabilityFilter.DEFAULT.matches(meter(sample("x", "micrometer", "GAUGE", "value", 1, 1))));
    }

    @Test
    void withersReplaceOneField() {
        ObservabilityFilter f = ObservabilityFilter.DEFAULT.withDeployment("a.war").withSource(MetricSource.OPENTELEMETRY);

        assertEquals(new ObservabilityFilter("a.war", MetricSource.OPENTELEMETRY, ""), f);
        assertEquals("", f.withDeployment("").deployment());
    }
}
