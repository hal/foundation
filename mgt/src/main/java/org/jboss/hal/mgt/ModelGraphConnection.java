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
package org.jboss.hal.mgt;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.jboss.elemento.logger.Logger;
import org.jboss.hal.env.Environment;
import org.jboss.hal.env.Settings;
import org.jboss.hal.event.UIEvent;

import elemental2.promise.Promise;

import static elemental2.dom.DomGlobal.document;

/**
 * Manages connectivity to the MGT sidecar container and is the single owner of the MGT availability state. Use
 * {@link #ping()} to check availability and {@link #available()} to read the result of the last check.
 *
 * <p>Whenever a ping changes the availability, a {@link ModelGraphAvailabilityEvent} is dispatched on {@code document.body}
 * (the first ping always dispatches an event). This is the only place where this event is dispatched. Components that depend on
 * MGT availability should {@linkplain ModelGraphAvailabilityEvent#listen(java.util.function.Consumer) listen} to this event
 * instead of caching {@link #available()}.
 *
 * <p>The MGT container port is derived from the WildFly product version: {@code 7000 + major * 10 + minor}. For example,
 * WildFly 41.0 maps to port 7410, and the REST API is reachable at {@code http://localhost:7410/api/}. For snapshot versions,
 * which usually have no matching MGT container yet, the previous major version is probed as a fallback. The
 * {@link Settings.Key#MODEL_GRAPH_PORT} setting overrides the derived port. See {@link ModelGraphPorts} for
 * details.
 *
 * <p>A port only counts as available if it responds with a valid MGT identity ({@code /api/identity}) whose version maps
 * to the probed port. If the port is overridden, any valid identity is accepted.
 */
@ApplicationScoped
public class ModelGraphConnection {

    private static final Logger logger = Logger.getLogger(ModelGraphConnection.class.getName());
    private static final String IDENTITY = "identity";

    private final Environment environment;
    private final ModelGraphEndpoint endpoint;
    private boolean notified;
    private boolean notifiedAvailability;

    @Inject
    public ModelGraphConnection(Environment environment, ModelGraphEndpoint endpoint) {
        this.environment = environment;
        this.endpoint = endpoint;
    }

    /** Returns whether an MGT container was found during the last {@link #ping()} check. */
    public boolean available() {
        return endpoint.connected();
    }

    /**
     * Checks whether an MGT container is running. Since MGT containers can be started and stopped at any time, the candidate
     * ports are probed on every call, one after another in order of preference, and the first port with a valid identity is
     * used by the {@link ModelGraphEndpoint}. Dispatches a {@link ModelGraphAvailabilityEvent} if the availability changed.
     * Returns a promise that resolves to {@code true} if a container was found, or {@code false} otherwise. The promise never
     * rejects.
     */
    public Promise<Boolean> ping() {
        return probe(endpoint.candidates(), 0).then(available -> {
            dispatchIfChanged(available);
            return Promise.resolve(available);
        });
    }

    private void dispatchIfChanged(boolean available) {
        if (!notified || available != notifiedAvailability) {
            notified = true;
            notifiedAvailability = available;
            ModelGraphAvailabilityEvent.Details details = new ModelGraphAvailabilityEvent.Details();
            details.available = available;
            logger.debug("Dispatch model graph availability event: %s", available);
            document.body.dispatchEvent(UIEvent.create(ModelGraphAvailabilityEvent.TYPE, details));
        }
    }

    private Promise<Boolean> probe(List<Integer> candidates, int index) {
        if (index >= candidates.size()) {
            return Promise.resolve(disconnected(candidates));
        }
        int port = candidates.get(index);
        return identity(port).then(valid -> valid
                ? Promise.resolve(connected(port))
                : probe(candidates, index + 1));
    }

    private Promise<Boolean> identity(int port) {
        boolean overridden = endpoint.overridden();
        String url = endpoint.api(port).append(IDENTITY).toString();
        return ModelGraphHttp.probe(url, "Model graph identity at port " + port,
                json -> valid(port, (ModelGraphIdentity) json, overridden), false);
    }

    private boolean valid(int port, ModelGraphIdentity identity, boolean overridden) {
        if (identity == null || identity.type == null || identity.type.isEmpty()
                || identity.version == null || identity.version.isEmpty()) {
            logger.warn("Service at port %d is not a model graph container: %o", port, identity);
            return false;
        }
        if (!overridden && !ModelGraphPorts.serves(port, identity.version)) {
            logger.warn("Model graph at port %d serves unexpected version %s", port, identity.version);
            return false;
        }
        logger.debug("Model graph at port %d serves %s", port, identity.identifier);
        return true;
    }

    private boolean connected(int port) {
        if (port != endpoint.port()) {
            logger.info("Use model graph at port %d for WildFly %s", port, environment.productVersion());
        }
        endpoint.use(port);
        return true;
    }

    private boolean disconnected(List<Integer> candidates) {
        if (endpoint.connected()) {
            logger.info("Model graph at port %d no longer available", endpoint.port());
        }
        if (endpoint.overridden()) {
            logger.info("No model graph available at overridden port %s (setting %s)", candidates,
                    Settings.Key.MODEL_GRAPH_PORT.key());
        } else {
            logger.info("No model graph available for WildFly %s. Probed ports: %s", environment.productVersion(),
                    candidates);
        }
        endpoint.reset();
        return false;
    }
}
