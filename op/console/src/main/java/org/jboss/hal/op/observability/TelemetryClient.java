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

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.jboss.hal.dmr.ModelNode;
import org.jboss.hal.dmr.Operation;
import org.jboss.hal.dmr.ResourceAddress;
import org.jboss.hal.dmr.dispatch.Dispatcher;
import org.jboss.hal.meta.AddressTemplate;
import org.jboss.hal.meta.MetadataRepository;
import org.jboss.hal.model.observability.Meter;
import org.jboss.hal.model.observability.MeterCatalog;
import org.jboss.hal.model.observability.Meters;
import org.jboss.hal.model.observability.MetricSample;
import org.jboss.hal.model.observability.MetricSource;
import org.jboss.hal.model.observability.Span;
import org.jboss.hal.model.observability.Trace;
import org.jboss.hal.model.observability.Traces;

import elemental2.promise.Promise;

import static java.util.stream.Collectors.toList;
import static org.jboss.hal.dmr.ModelDescriptionConstants.CHILD_TYPE;
import static org.jboss.hal.dmr.ModelDescriptionConstants.DEPLOYMENT;
import static org.jboss.hal.dmr.ModelDescriptionConstants.READ_CHILDREN_NAMES_OPERATION;

/** Reads telemetry from the {@code local-observability} subsystem. The only class that knows the request parameters. */
@ApplicationScoped
public class TelemetryClient {

    static final String SUBSYSTEM = "local-observability";
    private static final AddressTemplate TEMPLATE = AddressTemplate.ofTrusted("/subsystem=" + SUBSYSTEM);
    private static final String READ_TELEMETRY = "read-telemetry";
    private static final String LIMIT = "limit";
    private static final String METRICS = "metrics";
    private static final String SAMPLES = "samples";
    private static final String SIGNAL = "signal";
    private static final String SOURCE = "source";
    private static final String TRACES = "traces";
    private static final int MAX_SAMPLES = 8192;
    private static final int MAX_SPANS = 1000;

    private final Dispatcher dispatcher;
    private final MetadataRepository metadataRepository;

    @Inject
    public TelemetryClient(Dispatcher dispatcher, MetadataRepository metadataRepository) {
        this.dispatcher = dispatcher;
        this.metadataRepository = metadataRepository;
    }

    /** Whether the current user may execute {@code read-telemetry} (RBAC). Failed lookups count as not permitted. */
    Promise<Boolean> permitted() {
        return metadataRepository.lookup(TEMPLATE)
                .then(metadata -> Promise.resolve(metadata.securityContext().executable(READ_TELEMETRY)))
                .catch_(error -> Promise.resolve(false));
    }

    /** The names of all deployments, sorted. */
    Promise<List<String>> deployments() {
        Operation operation = new Operation.Builder(ResourceAddress.root(), READ_CHILDREN_NAMES_OPERATION)
                .param(CHILD_TYPE, DEPLOYMENT)
                .build();
        return dispatcher.execute(operation, false)
                .then(result -> Promise.resolve(result.asList().stream().map(ModelNode::asString).sorted().collect(toList())));
    }

    /**
     * Reads the recent metrics for the scope and source of the filter and groups them into meters; counters of time spent
     * become timers of the mean time per event ({@link MeterCatalog#withMeans(List)}).
     */
    Promise<List<Meter>> metrics(ObservabilityFilter filter) {
        Operation.Builder builder = new Operation.Builder(TEMPLATE.resolve(), READ_TELEMETRY)
                .param(SIGNAL, METRICS)
                .param(LIMIT, MAX_SAMPLES);
        if (!filter.deployment().isEmpty()) {
            builder.param(DEPLOYMENT, filter.deployment());
        }
        if (filter.source() != MetricSource.UNDEFINED) {
            builder.param(SOURCE, filter.source().id());
        }
        return dispatcher.execute(builder.build(), false).then(result -> {
            List<MetricSample> samples = result.get(SAMPLES).asList().stream().map(MetricSample::new).collect(toList());
            return Promise.resolve(MeterCatalog.withMeans(Meters.of(samples)));
        });
    }

    /**
     * Reads the recent trace spans for the deployment of the filter and groups them into traces. The caller guarantees a
     * non-empty {@link ObservabilityFilter#deployment()}.
     */
    Promise<List<Trace>> traces(ObservabilityFilter filter) {
        Operation operation = new Operation.Builder(TEMPLATE.resolve(), READ_TELEMETRY)
                .param(SIGNAL, TRACES)
                .param(DEPLOYMENT, filter.deployment())
                .param(LIMIT, MAX_SPANS)
                .build();
        return dispatcher.execute(operation, false).then(result -> {
            List<Span> spans = result.get(SAMPLES).asList().stream().map(Span::new).collect(toList());
            return Promise.resolve(Traces.of(spans));
        });
    }
}
