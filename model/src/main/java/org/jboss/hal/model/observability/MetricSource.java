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

/** The library that produced a metric sample. */
public enum MetricSource {

    MICROMETER("micrometer"), OPENTELEMETRY("opentelemetry"), UNDEFINED("");

    /** Returns the source for the given id as used by {@code read-telemetry}, or {@link #UNDEFINED} if unknown. */
    public static MetricSource of(String id) {
        if (id != null && !id.isEmpty()) {
            for (MetricSource source : values()) {
                if (source != UNDEFINED && source.id.equals(id)) {
                    return source;
                }
            }
        }
        return UNDEFINED;
    }

    private final String id;

    MetricSource(String id) {
        this.id = id;
    }

    /** The id as used by {@code read-telemetry} ({@code micrometer} or {@code opentelemetry}). */
    public String id() {
        return id;
    }
}
