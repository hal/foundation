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
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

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

    Trace(String traceId, List<Span> rawSpans) {
        this.traceId = traceId;

        Classification classification = classify(rawSpans);
        this.topLevel = classification.naturalTop();
        this.childrenById = classification.children();
        this.complete = topLevel.size() == 1;
        this.hasError = classification.hasError();
        this.start = classification.start();
        this.root = topLevel.isEmpty()
                ? classification.dedupedSpans().stream().min(BY_START).orElseThrow()
                : topLevel.get(0);
        this.duration = Math.max(classification.latestEnd() - start, root.duration());

        Layout layout = layout(classification.dedupedSpans());
        this.spans = layout.order();
        this.depthById = layout.depths();
        this.offsetById = layout.offsets();
        this.widthById = layout.widths();
    }

    /**
     * Groups the (de-duplicated, first span per ID wins) spans into top-level spans (no parent, or parent not present
     * in this trace) and a children-by-parent-ID map, and collects the error/start/end aggregates in the same pass.
     */
    private static Classification classify(List<Span> rawSpans) {
        Map<String, Span> byId = new LinkedHashMap<>();
        for (Span span : rawSpans) {
            byId.putIfAbsent(span.spanId(), span);
        }
        List<Span> dedupedSpans = List.copyOf(byId.values());

        List<Span> top = new ArrayList<>();
        Map<String, List<Span>> children = new HashMap<>();
        boolean error = false;
        long earliestStart = Long.MAX_VALUE;
        double latestEnd = Double.NEGATIVE_INFINITY;
        for (Span span : dedupedSpans) {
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

        return new Classification(dedupedSpans, List.copyOf(top), Map.copyOf(sortedChildren), error, earliestStart,
                latestEnd);
    }

    /**
     * Walks the tree depth-first from the natural top-level spans to compute the traversal order, depths and clamped
     * layout. A span is never visited twice, which also protects against a parent cycle: any span not reached from a
     * top-level span (because it sits in a cycle with no natural top-level span of its own) is walked afterward, in
     * start order, as an additional traversal root.
     */
    private Layout layout(List<Span> dedupedSpans) {
        double total = Math.max(duration, MIN_LAYOUT_MS);
        List<Span> order = new ArrayList<>(dedupedSpans.size());
        Map<String, Integer> depths = new HashMap<>();
        Map<String, Double> offsets = new HashMap<>();
        Map<String, Double> widths = new HashMap<>();
        Set<String> visited = new HashSet<>();

        for (Span span : topLevel) {
            walk(span, 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, total, visited, order, depths, offsets,
                    widths);
        }
        List<Span> unvisited = new ArrayList<>();
        for (Span span : dedupedSpans) {
            if (!visited.contains(span.spanId())) {
                unvisited.add(span);
            }
        }
        unvisited.sort(BY_START);
        for (Span span : unvisited) {
            walk(span, 0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, total, visited, order, depths, offsets,
                    widths);
        }

        return new Layout(List.copyOf(order), Map.copyOf(depths), Map.copyOf(offsets), Map.copyOf(widths));
    }

    private void walk(Span span, int depth, double lowerBound, double upperBound, double total, Set<String> visited,
            List<Span> order, Map<String, Integer> depths, Map<String, Double> offsets, Map<String, Double> widths) {
        if (!visited.add(span.spanId())) {
            // already walked: a parent cycle led back here
            return;
        }
        double clampedStart = clamp(span.timestamp(), lowerBound, upperBound);
        double clampedEnd = clamp(span.end(), clampedStart, upperBound);

        order.add(span);
        depths.put(span.spanId(), depth);
        offsets.put(span.spanId(), (clampedStart - start) / total);
        widths.put(span.spanId(), (clampedEnd - clampedStart) / total);

        for (Span child : children(span)) {
            walk(child, depth + 1, clampedStart, clampedEnd, total, visited, order, depths, offsets, widths);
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

    /** First-span-wins de-duplication by span ID, plus the natural top-level/children classification. */
    private record Classification(List<Span> dedupedSpans, List<Span> naturalTop, Map<String, List<Span>> children,
            boolean hasError, long start, double latestEnd) {}

    private record Layout(List<Span> order, Map<String, Integer> depths, Map<String, Double> offsets,
            Map<String, Double> widths) {}
}
