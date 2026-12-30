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

/** The tab shown on the observability page, persisted as the {@code view} query parameter. */
enum ObservabilityView {

    METRICS("metrics"), TRACES("traces");

    /** Returns the view for the given id, or {@link #METRICS} if unknown or {@code null}. */
    static ObservabilityView of(String id) {
        if (id != null && !id.isEmpty()) {
            for (ObservabilityView view : values()) {
                if (view.id.equals(id)) {
                    return view;
                }
            }
        }
        return METRICS;
    }

    private final String id;

    ObservabilityView(String id) {
        this.id = id;
    }

    /** The id as used in the {@code view} query parameter. */
    String id() {
        return id;
    }
}
