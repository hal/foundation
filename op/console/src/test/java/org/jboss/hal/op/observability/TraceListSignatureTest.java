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

import org.jboss.hal.model.observability.Trace;
import org.junit.jupiter.api.Test;

import static org.jboss.hal.op.observability.TestSpans.span;
import static org.jboss.hal.op.observability.TestSpans.trace;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class TraceListSignatureTest {

    private static final ObservabilityFilter FILTER = ObservabilityFilter.DEFAULT.withDeployment("app.war");

    @Test
    void equalForTheSameTracesAndFilterText() {
        List<Trace> traces = List.of(trace(span("a", 1, 10, "OK", "t1", "s1", null)));

        assertEquals(TraceListSignature.of(traces, FILTER), TraceListSignature.of(traces, FILTER));
    }

    @Test
    void equalForDifferentTraceInstancesWithTheSameIdAndSpanCount() {
        List<Trace> first = List.of(trace(span("a", 1, 10, "OK", "t1", "s1", null)));
        List<Trace> second = List.of(trace(span("a", 1, 10, "OK", "t1", "s1", null)));

        assertEquals(TraceListSignature.of(first, FILTER), TraceListSignature.of(second, FILTER));
    }

    @Test
    void differsWhenASpanIsAddedToATrace() {
        List<Trace> before = List.of(trace(span("a", 1, 10, "OK", "t1", "s1", null)));
        List<Trace> after = List.of(trace(
                span("a", 1, 10, "OK", "t1", "s1", null),
                span("b", 2, 5, "OK", "t1", "s2", "s1")));

        assertNotEquals(TraceListSignature.of(before, FILTER), TraceListSignature.of(after, FILTER));
    }

    @Test
    void differsWhenATraceIsAddedOrRemoved() {
        Trace t1 = trace(span("a", 1, 10, "OK", "t1", "s1", null));
        Trace t2 = trace(span("b", 2, 10, "OK", "t2", "s2", null));

        assertNotEquals(TraceListSignature.of(List.of(t1), FILTER), TraceListSignature.of(List.of(t1, t2), FILTER));
    }

    @Test
    void differsWhenTheOrderChanges() {
        Trace t1 = trace(span("a", 1, 10, "OK", "t1", "s1", null));
        Trace t2 = trace(span("b", 2, 10, "OK", "t2", "s2", null));

        assertNotEquals(TraceListSignature.of(List.of(t1, t2), FILTER), TraceListSignature.of(List.of(t2, t1), FILTER));
    }

    @Test
    void differsWhenTheFilterTextChanges() {
        Trace t1 = trace(span("a", 1, 10, "OK", "t1", "s1", null));

        assertNotEquals(TraceListSignature.of(List.of(t1), FILTER), TraceListSignature.of(List.of(t1), FILTER.withText("x")));
    }

    @Test
    void excludesTracesThatDoNotMatchTheFilterText() {
        Trace matching = trace(span("checkout", 1, 10, "OK", "t1", "s1", null));
        Trace notMatching = trace(span("login", 2, 10, "OK", "t2", "s2", null));
        ObservabilityFilter filtered = FILTER.withText("checkout");

        TraceListSignature signature = TraceListSignature.of(List.of(matching, notMatching), filtered);

        assertEquals(1, signature.rows().size());
        assertEquals("t1", signature.rows().get(0).traceId());
    }
}
