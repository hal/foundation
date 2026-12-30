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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * One trace: the spans of a single {@code trace-id}, grouped into a tree. Built only by {@link Traces#of(List)}.
 * Immutable.
 */
public final class Trace {

    private static final double MIN_LAYOUT_MS = 1.0;
    private static final Comparator<Span> BY_START = Comparator.comparingLong(Span::timestamp)
            .thenComparing(Span::spanId);

    private final String traceId;
    private final Map<String, List<Span>> childrenById;
    private final Map<String, Integer> depthById;
    private final Map<String, Double> offsetById;
    private final Map<String, Double> widthById;
    private final List<Span> topLevel;
    private final List<Span> spans;
    private final Span root;
    private final boolean complete;
    private final boolean hasError;
    private final long start;
    private final double duration;

    Trace(String traceId, List<Span> spans) {
        this.traceId = traceId;

        Map<String, Span> byId = new HashMap<>();
        for (Span span : spans) {
            byId.put(span.spanId(), span);
        }

        List<Span> top = new ArrayList<>();
        Map<String, List<Span>> children = new HashMap<>();
        boolean error = false;
        long earliestStart = Long.MAX_VALUE;
        double latestEnd = Double.NEGATIVE_INFINITY;
        for (Span span : spans) {
            String parentId = span.parentSpanId();
            if (parentId.isEmpty() || !byId.containsKey(parentId)) {
                top.add(span);
            } else {
                children.computeIfAbsent(parentId, __ -> new ArrayList<>()).add(span);
            }
            error = error || span.status() == SpanStatus.ERROR;
            earliestStart = Math.min(earliestStart, span.timestamp());
            latestEnd = Math.max(latestEnd, span.end());
        }
        top.sort(BY_START);
        Map<String, List<Span>> sortedChildren = new HashMap<>();
        children.forEach((parentId, list) -> {
            list.sort(BY_START);
            sortedChildren.put(parentId, List.copyOf(list));
        });

        this.topLevel = List.copyOf(top);
        this.childrenById = Map.copyOf(sortedChildren);
        this.root = topLevel.get(0);
        this.complete = topLevel.size() == 1;
        this.hasError = error;
        this.start = earliestStart;
        this.duration = Math.max(latestEnd - start, root.duration());

        List<Span> order = new ArrayList<>(spans.size());
        Map<String, Integer> depths = new HashMap<>();
        Map<String, Double> offsets = new HashMap<>();
        Map<String, Double> widths = new HashMap<>();
        double total = Math.max(duration, MIN_LAYOUT_MS);
        for (Span span : topLevel) {
            walk(span, 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, total, order, depths, offsets, widths);
        }
        this.spans = List.copyOf(order);
        this.depthById = Map.copyOf(depths);
        this.offsetById = Map.copyOf(offsets);
        this.widthById = Map.copyOf(widths);
    }

    private void walk(Span span, int depth, double lowerBound, double upperBound, double total, List<Span> order,
            Map<String, Integer> depths, Map<String, Double> offsets, Map<String, Double> widths) {
        double clampedStart = clamp(span.timestamp(), lowerBound, upperBound);
        double clampedEnd = clamp(span.end(), clampedStart, upperBound);

        order.add(span);
        depths.put(span.spanId(), depth);
        offsets.put(span.spanId(), (clampedStart - start) / total);
        widths.put(span.spanId(), (clampedEnd - clampedStart) / total);

        for (Span child : children(span)) {
            walk(child, depth + 1, clampedStart, clampedEnd, total, order, depths, offsets, widths);
        }
    }

    private static double clamp(double value, double lowerBound, double upperBound) {
        return Math.max(lowerBound, Math.min(upperBound, value));
    }

    public String traceId() {
        return traceId;
    }

    public Span root() {
        return root;
    }

    /** The spans without a parent in this trace, ordered by start (tie: span ID). */
    public List<Span> topLevel() {
        return topLevel;
    }

    /** The direct children of the given span, ordered by start (tie: span ID); empty for a leaf. */
    public List<Span> children(Span span) {
        return childrenById.getOrDefault(span.spanId(), List.of());
    }

    /** 0 for a top-level span. */
    public int depth(Span span) {
        return depthById.getOrDefault(span.spanId(), 0);
    }

    /** All spans, depth-first, children ordered by start (tie: span ID). */
    public List<Span> spans() {
        return spans;
    }

    public String name() {
        return root.name();
    }

    /** The earliest {@link Span#timestamp()}. */
    public long start() {
        return start;
    }

    /** {@code max(latest end − start(), root().duration())}, using the raw (unclamped) span values. */
    public double duration() {
        return duration;
    }

    public int spanCount() {
        return spans.size();
    }

    public boolean hasError() {
        return hasError;
    }

    /** {@code true} if this trace has exactly one top-level span. */
    public boolean complete() {
        return complete;
    }

    /** The clamped layout offset of the given span, as a fraction of the trace's total layout width, in {@code [0, 1]}. */
    public double offset(Span span) {
        return offsetById.getOrDefault(span.spanId(), 0.0);
    }

    /** The clamped layout width of the given span, as a fraction of the trace's total layout width, in {@code [0, 1]}. */
    public double width(Span span) {
        return widthById.getOrDefault(span.spanId(), 0.0);
    }
}
