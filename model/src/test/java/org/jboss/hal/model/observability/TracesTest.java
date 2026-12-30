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
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import static org.jboss.hal.model.observability.Spans.span;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TracesTest {

    @Test
    void emptyReplyYieldsNoTraces() {
        assertEquals(List.of(), Traces.of(List.of()));
    }

    @Test
    void groupsByTraceIdNewestFirst() {
        Span a = span("a", "a1", null, "a-root", 1000, 10, "OK");
        Span b = span("b", "b1", null, "b-root", 2000, 10, "OK");

        List<Trace> traces = Traces.of(List.of(a, b));

        assertEquals(List.of("b", "a"), traces.stream().map(Trace::traceId).toList());
    }

    @Test
    void buildsTreeOrderedByStart() {
        Span r = span("t", "r", null, "r", 1000, 10, "OK");
        Span c1 = span("t", "c1", "r", "c1", 1001, 5, "OK");
        Span c2 = span("t", "c2", "r", "c2", 1005, 5, "OK");
        Span g = span("t", "g", "c1", "g", 1002, 2, "OK");

        Trace trace = Traces.of(List.of(c2, g, r, c1)).get(0);

        assertEquals(List.of("r", "c1", "g", "c2"), trace.spans().stream().map(Span::spanId).toList());
        assertEquals(2, trace.depth(g));
        assertEquals(List.of(c1, c2), trace.children(r));
        assertEquals(4, trace.spanCount());
        assertTrue(trace.complete());
    }

    @Test
    void singleTopLevelSpanWithMissingParentIsRoot() {
        Span top = span("t", "s1", "remote", "root", 1000, 10, "OK");

        Trace trace = Traces.of(List.of(top)).get(0);

        assertTrue(trace.complete());
        assertEquals(top, trace.root());
    }

    @Test
    void severalTopLevelSpansAreIncomplete() {
        Span s1 = span("t", "s1", "missing1", "first", 1000, 10, "OK");
        Span s2 = span("t", "s2", "missing2", "second", 1005, 10, "OK");

        Trace trace = Traces.of(List.of(s2, s1)).get(0);

        assertFalse(trace.complete());
        assertEquals(s1, trace.root());
        assertEquals("first", trace.name());
    }

    @Test
    void durationSpansEarliestStartToLatestEnd() {
        Span root = span("t", "r", null, "r", 1000, 10, "OK");
        Span child = span("t", "c", "r", "c", 1008, 5, "OK");

        Trace trace = Traces.of(List.of(root, child)).get(0);

        assertEquals(13.0, trace.duration(), 1e-9);
    }

    @Test
    void hasErrorIfAnySpanFailed() {
        Span root = span("t", "r", null, "r", 1000, 10, "OK");
        Span child = span("t", "c", "r", "c", 1001, 5, "ERROR");
        Trace failing = Traces.of(List.of(root, child)).get(0);
        assertTrue(failing.hasError());

        Span okRoot = span("u", "r", null, "r", 1000, 10, "OK");
        Span unsetChild = span("u", "c", "r", "c", 1001, 5, "UNSET");
        Trace ok = Traces.of(List.of(okRoot, unsetChild)).get(0);
        assertFalse(ok.hasError());
    }

    @Test
    void childIsClampedIntoParent() {
        Span root = span("t", "r", null, "r", 1000, 0.4, "OK");
        Span c1 = span("t", "c1", "r", "c1", 1000, 0.3, "OK");
        Span c2 = span("t", "c2", "r", "c2", 1001, 0.2, "OK");

        Trace trace = Traces.of(List.of(root, c1, c2)).get(0);

        for (Span span : List.of(root, c1, c2)) {
            assertTrue(trace.offset(span) >= 0, "offset of " + span.spanId());
            assertTrue(trace.offset(span) + trace.width(span) <= 1 + 1e-9, "offset+width of " + span.spanId());
        }
        assertTrue(trace.offset(c2) + trace.width(c2) <= trace.offset(root) + trace.width(root) + 1e-9);
    }

    @Test
    void zeroDurationTraceHasFiniteLayout() {
        Span only = span("t", "s", null, "s", 1000, 0, "OK");

        Trace trace = Traces.of(List.of(only)).get(0);

        assertEquals(0.0, trace.offset(only), 1e-9);
        assertEquals(0.0, trace.width(only), 1e-9);
        assertTrue(Double.isFinite(trace.offset(only)));
        assertTrue(Double.isFinite(trace.width(only)));
    }

    @Test
    void skipsSpansWithoutTraceId() {
        Span bad = span("", "s", null, "s", 1000, 10, "OK");
        Span good = span("t", "g", null, "g", 1000, 10, "OK");

        List<Trace> traces = Traces.of(List.of(bad, good));

        assertEquals(1, traces.size());
        assertEquals("t", traces.get(0).traceId());
    }

    @Test
    void selfParentSpanIsIncompleteWithoutCrash() {
        Span self = span("t", "x", "x", "x", 1000, 10, "OK");

        Trace trace = Traces.of(List.of(self)).get(0);

        assertEquals(List.of("x"), trace.spans().stream().map(Span::spanId).toList());
        assertEquals(1, trace.spanCount());
        assertFalse(trace.complete());
    }

    @Test
    void twoSpanCycleKeepsBothSpansAndIsIncomplete() {
        Span a = span("t", "a", "b", "a", 1000, 10, "OK");
        Span b = span("t", "b", "a", "b", 1001, 10, "OK");

        Trace trace = Traces.of(List.of(a, b)).get(0);

        assertEquals(Set.of("a", "b"), trace.spans().stream().map(Span::spanId).collect(Collectors.toSet()));
        assertEquals(2, trace.spanCount());
        assertFalse(trace.complete());
    }

    @Test
    void duplicateSpanIdsKeepFirstAndAvoidStackOverflow() {
        Span p = span("t", "x", null, "P", 1000, 10, "OK");
        Span q = span("t", "x", "x", "Q", 1001, 10, "OK");

        Trace trace = Traces.of(List.of(p, q)).get(0);

        assertEquals(1, trace.spanCount());
        assertEquals("P", trace.name());
    }
}
