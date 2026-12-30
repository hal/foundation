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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Groups the spans of a {@code read-telemetry} trace reply into {@link Trace}s. */
public final class Traces {

    private static final Comparator<Trace> ORDER = Comparator.comparingLong(Trace::start)
            .reversed()
            .thenComparing(Trace::traceId);

    /**
     * Groups the spans by {@code traceId()}. Spans with an empty trace ID are skipped. The result is ordered newest
     * first by {@link Trace#start()} (tie: trace ID ascending).
     */
    public static List<Trace> of(List<Span> spans) {
        Map<String, List<Span>> byTraceId = new LinkedHashMap<>();
        for (Span span : spans) {
            String traceId = span.traceId();
            if (!traceId.isEmpty()) {
                byTraceId.computeIfAbsent(traceId, __ -> new ArrayList<>()).add(span);
            }
        }
        List<Trace> traces = new ArrayList<>(byTraceId.size());
        byTraceId.forEach((traceId, traceSpans) -> traces.add(new Trace(traceId, traceSpans)));
        traces.sort(ORDER);
        return List.copyOf(traces);
    }

    private Traces() {
    }
}
