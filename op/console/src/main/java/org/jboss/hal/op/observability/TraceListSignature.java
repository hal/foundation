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

import java.util.ArrayList;
import java.util.List;

import org.jboss.hal.model.observability.Trace;

/**
 * What {@link TraceList} shows: the ID and span count of every trace matching the filter, in order, plus the filter text.
 * Two renders with an equal signature show the same rows, so {@link TraceList#update} can skip rebuilding the table.
 */
record TraceListSignature(List<Row> rows, String filterText) {

    /** The trace ID and span count determine everything the list shows for a trace (name, times, status, spans). */
    record Row(String traceId, int spanCount) {}

    static TraceListSignature of(List<Trace> traces, ObservabilityFilter filter) {
        List<Row> rows = new ArrayList<>();
        for (Trace trace : traces) {
            if (filter.matches(trace)) {
                rows.add(new Row(trace.traceId(), trace.spanCount()));
            }
        }
        return new TraceListSignature(List.copyOf(rows), filter.text());
    }
}
