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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jboss.hal.model.observability.Meter;
import org.jboss.hal.model.observability.MetricSource;
import org.jboss.hal.model.observability.Trace;

/**
 * The filters of the observability page, persisted as URL query parameters.
 *
 * @param deployment the deployment scope, empty for the server
 * @param source     the metric source, {@link MetricSource#UNDEFINED} for all sources
 * @param text       the case-insensitive name filter, empty for all meters/traces
 * @param view       the visible tab, {@link ObservabilityView#METRICS} by default
 * @param showAll    whether to show all meters, including duplicates and SDK internals, as cards
 */
record ObservabilityFilter(String deployment, MetricSource source, String text, ObservabilityView view,
        boolean showAll) {

    static final ObservabilityFilter DEFAULT = new ObservabilityFilter("", MetricSource.UNDEFINED, "",
            ObservabilityView.METRICS, false);

    private static final String ALL = "all";
    private static final String DEPLOYMENT = "deployment";
    private static final String FILTER = "filter";
    private static final String SOURCE = "source";
    private static final String VIEW = "view";

    /** The names of all query parameters used by the filter. */
    static final List<String> PARAMETERS = List.of(DEPLOYMENT, SOURCE, FILTER, VIEW, ALL);

    /** Reads the filter from query parameters; missing or unknown values fall back to the defaults. */
    static ObservabilityFilter of(Map<String, String> query) {
        return new ObservabilityFilter(query.getOrDefault(DEPLOYMENT, ""), MetricSource.of(query.get(SOURCE)),
                query.getOrDefault(FILTER, ""), ObservabilityView.of(query.get(VIEW)),
                Boolean.parseBoolean(query.get(ALL)));
    }

    ObservabilityFilter {
        deployment = deployment == null ? "" : deployment;
        source = source == null ? MetricSource.UNDEFINED : source;
        text = text == null ? "" : text;
        view = view == null ? ObservabilityView.METRICS : view;
    }

    /** The query parameters without the defaults. */
    Map<String, String> toQuery() {
        Map<String, String> query = new LinkedHashMap<>();
        if (!deployment.isEmpty()) {
            query.put(DEPLOYMENT, deployment);
        }
        if (source != MetricSource.UNDEFINED) {
            query.put(SOURCE, source.id());
        }
        if (!text.isEmpty()) {
            query.put(FILTER, text);
        }
        if (view != ObservabilityView.METRICS) {
            query.put(VIEW, view.id());
        }
        if (showAll) {
            query.put(ALL, String.valueOf(true));
        }
        return query;
    }

    boolean matches(Meter meter) {
        return text.isEmpty() || meter.name().toLowerCase().contains(text.toLowerCase());
    }

    boolean matches(Trace trace) {
        return text.isEmpty() || trace.name().toLowerCase().contains(text.toLowerCase());
    }

    ObservabilityFilter withDeployment(String deployment) {
        return new ObservabilityFilter(deployment, source, text, view, showAll);
    }

    ObservabilityFilter withSource(MetricSource source) {
        return new ObservabilityFilter(deployment, source, text, view, showAll);
    }

    ObservabilityFilter withText(String text) {
        return new ObservabilityFilter(deployment, source, text, view, showAll);
    }

    /** Switches the tab; clears {@link #text()} since metrics and traces have different name spaces. */
    ObservabilityFilter withView(ObservabilityView view) {
        return new ObservabilityFilter(deployment, source, "", view, showAll);
    }

    ObservabilityFilter withShowAll(boolean showAll) {
        return new ObservabilityFilter(deployment, source, text, view, showAll);
    }
}
