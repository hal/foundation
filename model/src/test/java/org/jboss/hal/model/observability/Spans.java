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

import org.jboss.hal.dmr.ModelNode;

/** Builds {@code read-telemetry} trace spans for tests, using the field names of the server's reply. */
final class Spans {

    static Span span(String traceId, String spanId, String parentSpanId, String name, long timestamp, double duration,
            String status, String... attributeKeyValues) {
        ModelNode node = new ModelNode();
        node.get("trace-id").set(traceId);
        node.get("span-id").set(spanId);
        if (parentSpanId != null) {
            node.get("parent-span-id").set(parentSpanId);
        }
        node.get("name").set(name);
        node.get("timestamp").set(timestamp);
        node.get("duration").set(duration);
        node.get("status").set(status);
        ModelNode attributes = node.get("attributes").setEmptyObject();
        for (int i = 0; i + 1 < attributeKeyValues.length; i += 2) {
            attributes.get(attributeKeyValues[i]).set(attributeKeyValues[i + 1]);
        }
        return new Span(node);
    }

    private Spans() {
    }
}
