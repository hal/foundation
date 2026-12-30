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

import org.jboss.hal.dmr.ModelNode;
import org.jboss.hal.model.observability.Span;
import org.jboss.hal.model.observability.Trace;
import org.jboss.hal.model.observability.Traces;

/** Builds {@code read-telemetry} trace spans and traces for tests (mirrors the helper in the model module). */
final class TestSpans {

    static ModelNode span(String name, long timestamp, double duration, String status, String traceId, String spanId,
            String parentSpanId, String... attributeKeyValues) {
        ModelNode node = new ModelNode();
        node.get("name").set(name);
        node.get("timestamp").set(timestamp);
        node.get("duration").set(duration);
        node.get("status").set(status);
        node.get("trace-id").set(traceId);
        node.get("span-id").set(spanId);
        if (parentSpanId != null && !parentSpanId.isEmpty()) {
            node.get("parent-span-id").set(parentSpanId);
        }
        ModelNode attributes = node.get("attributes").setEmptyObject();
        for (int i = 0; i + 1 < attributeKeyValues.length; i += 2) {
            attributes.get(attributeKeyValues[i]).set(attributeKeyValues[i + 1]);
        }
        return node;
    }

    /** Groups the spans and returns the only trace. */
    static Trace trace(ModelNode... spans) {
        List<Trace> traces = Traces.of(java.util.Arrays.stream(spans).map(Span::new).toList());
        if (traces.size() != 1) {
            throw new IllegalArgumentException("Expected one trace, got " + traces);
        }
        return traces.get(0);
    }

    private TestSpans() {
    }
}
