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

import org.jboss.hal.dmr.ModelNode;
import org.junit.jupiter.api.Test;

import static org.jboss.hal.model.observability.Spans.span;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpanTest {

    @Test
    void readsAllFields() {
        Span s = span("trace-1", "span-1", "span-0", "GET /api", 1000L, 42.0, "OK",
                "http.method", "GET", "http.status_code", "200");

        assertEquals("trace-1", s.traceId());
        assertEquals("span-1", s.spanId());
        assertEquals("span-0", s.parentSpanId());
        assertTrue(s.hasParent());
        assertEquals("GET /api", s.name());
        assertEquals(1000L, s.timestamp());
        assertEquals(42.0, s.duration());
        assertEquals(1042.0, s.end());
        assertEquals(SpanStatus.OK, s.status());
        assertEquals(Map.of("http.method", "GET", "http.status_code", "200"), s.attributes());
        assertEquals(List.of("http.method", "http.status_code"), List.copyOf(s.attributes().keySet()));
    }

    @Test
    void rootHasNoParent() {
        Span s = span("trace-1", "span-1", null, "GET /api", 1000L, 42.0, "OK");

        assertEquals("", s.parentSpanId());
        assertFalse(s.hasParent());
    }

    @Test
    void missingFieldsHaveDefaults() {
        Span s = new Span(new ModelNode());

        assertEquals("", s.traceId());
        assertEquals("", s.spanId());
        assertEquals("", s.parentSpanId());
        assertFalse(s.hasParent());
        assertEquals("", s.name());
        assertEquals(0L, s.timestamp());
        assertEquals(0.0, s.duration());
        assertEquals(SpanStatus.UNDEFINED, s.status());
        assertEquals(Map.of(), s.attributes());
    }

    @Test
    void unknownStatusIsUndefined() {
        Span s = span("trace-1", "span-1", null, "GET /api", 1000L, 42.0, "BOGUS");

        assertEquals(SpanStatus.UNDEFINED, s.status());
    }
}
