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

import static org.jboss.hal.op.observability.ObservabilityView.METRICS;
import static org.jboss.hal.op.observability.ObservabilityView.TRACES;
import static org.jboss.hal.op.observability.TestSamples.meter;
import static org.jboss.hal.op.observability.TestSamples.sample;
import static org.jboss.hal.op.observability.TestSpans.span;
import static org.jboss.hal.op.observability.TestSpans.trace;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObservabilityFilterTest {

    @Test
    void roundTripsQuery() {
        ObservabilityFilter f = new ObservabilityFilter("foo.war", MetricSource.MICROMETER, "jvm.mem", METRICS, false);

        assertEquals(Map.of("deployment", "foo.war", "source", "micrometer", "filter", "jvm.mem"), f.toQuery());
        assertEquals(f, ObservabilityFilter.of(f.toQuery()));
        assertEquals(Map.of(), ObservabilityFilter.DEFAULT.toQuery());
        assertEquals(ObservabilityFilter.DEFAULT, ObservabilityFilter.of(Map.of()));

        ObservabilityFilter traces = new ObservabilityFilter("foo.war", MetricSource.MICROMETER, "jvm.mem", TRACES, false);
        assertEquals(Map.of("deployment", "foo.war", "source", "micrometer", "filter", "jvm.mem", "view", "traces"),
                traces.toQuery());
        assertEquals(traces, ObservabilityFilter.of(traces.toQuery()));
    }

    @Test
    void unknownSourceFallsBackToAll() {
        assertEquals(MetricSource.UNDEFINED, ObservabilityFilter.of(Map.of("source", "bogus")).source());
    }

    @Test
    void unknownViewFallsBackToMetrics() {
        assertEquals(METRICS, ObservabilityFilter.of(Map.of("view", "bogus")).view());
    }

    @Test
    void matchesNameCaseInsensitively() {
        ObservabilityFilter f = ObservabilityFilter.DEFAULT.withText("JVM.Mem");

        assertTrue(f.matches(meter(sample("jvm.memory.used", "micrometer", "GAUGE", "value", 1, 1))));
        assertFalse(f.matches(meter(sample("process.cpu.usage", "micrometer", "GAUGE", "value", 1, 1))));
        assertTrue(ObservabilityFilter.DEFAULT.matches(meter(sample("x", "micrometer", "GAUGE", "value", 1, 1))));
    }

    @Test
    void matchesTraceNameCaseInsensitively() {
        ObservabilityFilter f = ObservabilityFilter.DEFAULT.withText("get /ORD");

        assertTrue(f.matches(trace(span("GET /orders", 1, 10, "OK", "t1", "s1", ""))));
        assertFalse(f.matches(trace(span("health", 1, 10, "OK", "t2", "s2", ""))));
    }

    @Test
    void withersReplaceOneField() {
        ObservabilityFilter f = ObservabilityFilter.DEFAULT.withDeployment("a.war").withSource(MetricSource.OPENTELEMETRY);

        assertEquals(new ObservabilityFilter("a.war", MetricSource.OPENTELEMETRY, "", METRICS, false), f);
        assertEquals("", f.withDeployment("").deployment());
    }

    @Test
    void showAllIsPersistedOnlyIfSet() {
        ObservabilityFilter all = ObservabilityFilter.DEFAULT.withShowAll(true);

        assertEquals(Map.of("all", "true"), all.toQuery());
        assertEquals(all, ObservabilityFilter.of(all.toQuery()));
        assertFalse(ObservabilityFilter.of(Map.of("all", "bogus")).showAll());
    }

    @Test
    void withViewKeepsShowAll() {
        assertTrue(ObservabilityFilter.DEFAULT.withShowAll(true).withView(TRACES).showAll());
    }

    @Test
    void withViewClearsText() {
        ObservabilityFilter f = ObservabilityFilter.DEFAULT.withText("jvm").withView(TRACES);

        assertEquals("", f.text());
        assertEquals(TRACES, f.view());
    }
}
