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

import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

import org.jboss.hal.dmr.ModelNode;
import org.jboss.hal.dmr.ModelNodeHelper;
import org.jboss.hal.dmr.Property;

/**
 * One span of a {@code read-telemetry} trace reply. This is the only class that knows the field names of the reply; the
 * raw node stays available for showing all fields.
 */
public class Span extends ModelNode {

    private static final String ATTRIBUTES = "attributes";
    private static final String DURATION = "duration";
    private static final String NAME = "name";
    private static final String PARENT_SPAN_ID = "parent-span-id";
    private static final String SPAN_ID = "span-id";
    private static final String STATUS = "status";
    private static final String TIMESTAMP = "timestamp";
    private static final String TRACE_ID = "trace-id";

    public Span(ModelNode node) {
        set(node);
    }

    public String name() {
        return text(NAME);
    }

    /** Epoch milliseconds, 0 if undefined. */
    public long timestamp() {
        return hasDefined(TIMESTAMP) ? get(TIMESTAMP).asLong() : 0;
    }

    /** Duration in milliseconds, 0 if undefined or not finite. */
    public double duration() {
        if (hasDefined(DURATION)) {
            double value = get(DURATION).asDouble();
            return Double.isFinite(value) ? value : 0;
        }
        return 0;
    }

    /** {@code timestamp() + duration()}. */
    public double end() {
        return timestamp() + duration();
    }

    public SpanStatus status() {
        return ModelNodeHelper.asEnumValue(this, STATUS, SpanStatus::valueOf, SpanStatus.UNDEFINED);
    }

    public String traceId() {
        return text(TRACE_ID);
    }

    public String spanId() {
        return text(SPAN_ID);
    }

    /** Empty if this is a root span. */
    public String parentSpanId() {
        return text(PARENT_SPAN_ID);
    }

    public boolean hasParent() {
        return hasDefined(PARENT_SPAN_ID);
    }

    /** The tag set sorted by key, empty if there are no attributes. */
    public Map<String, String> attributes() {
        if (!hasDefined(ATTRIBUTES)) {
            return Collections.emptyMap();
        }
        Map<String, String> attributes = new TreeMap<>();
        for (Property property : get(ATTRIBUTES).asPropertyList()) {
            attributes.put(property.getName(), property.getValue().asString());
        }
        return Collections.unmodifiableMap(attributes);
    }

    private String text(String field) {
        return hasDefined(field) ? get(field).asString() : "";
    }
}
