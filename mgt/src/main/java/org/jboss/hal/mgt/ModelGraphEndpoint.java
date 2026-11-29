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

import org.jboss.hal.env.Environment;
import org.jboss.hal.env.Settings;

import static org.jboss.hal.resources.Urls.MODEL_GRAPH_API;
import static org.jboss.hal.resources.Urls.replaceVersion;

/**
 * Computes the base URL for the MGT REST API and holds the port of the MGT container currently in use. Shared by all
 * ModelGraph service classes.
 *
 * <p>The port is determined by {@link ModelGraphConnection#ping()}, which probes the {@linkplain #candidates() candidate
 * ports} and {@linkplain #use(int) uses} the first one that responds with a matching identity. Until then, the port derived
 * from the connected WildFly version is used (see {@link ModelGraphPorts}).
 */
@ApplicationScoped
public class ModelGraphEndpoint {

    private static final int NO_PORT = 0;

    private final Environment environment;
    private final Settings settings;
    private int port;

    @Inject
    public ModelGraphEndpoint(Environment environment, Settings settings) {
        this.environment = environment;
        this.settings = settings;
        this.port = NO_PORT;
    }

    /** Returns a new {@code StringBuilder} pre-filled with the MGT API base URL of the container in use. */
    public StringBuilder api() {
        return api(connected() ? port : ModelGraphPorts.port(environment.productVersion()));
    }

    /** Returns a new {@code StringBuilder} pre-filled with the MGT API base URL for the given port. */
    StringBuilder api(int port) {
        return new StringBuilder(replaceVersion(MODEL_GRAPH_API, String.valueOf(port)));
    }

    /**
     * Returns the ports to probe in order of preference, taking the {@link Settings.Key#MODEL_GRAPH_PORT} override into
     * account.
     */
    List<Integer> candidates() {
        return ModelGraphPorts.candidates(environment.productVersion(), overridePort());
    }

    /** Returns whether the {@link Settings.Key#MODEL_GRAPH_PORT} override is set to a valid port. */
    boolean overridden() {
        return ModelGraphPorts.validPort(overridePort());
    }

    /** Returns whether an MGT container is in use. */
    boolean connected() {
        return port != NO_PORT;
    }

    /** Returns the port of the MGT container in use, or {@code 0} if no container is in use. */
    int port() {
        return port;
    }

    /** Uses the MGT container at the given port. */
    void use(int port) {
        this.port = port;
    }

    /** Stops using any MGT container. */
    void reset() {
        this.port = NO_PORT;
    }

    private int overridePort() {
        return settings.get(Settings.Key.MODEL_GRAPH_PORT).asInt(NO_PORT);
    }
}
