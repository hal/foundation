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

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.jboss.hal.env.Environment;
import org.jboss.hal.resources.Identifiers;
import org.jboss.hal.resources.OuiaIds;
import org.jboss.hal.ui.navigation.spi.NavigationConditions;
import org.jboss.hal.ui.navigation.spi.NavigationItemProvider;
import org.jboss.hal.ui.navigation.spi.NavigationOrder;

import elemental2.promise.Promise;

import static org.jboss.hal.op.ConsoleMessages.consoleMsg;

/** Navigation item for the observability page. Shown on standalone servers with the local-observability subsystem. */
@ApplicationScoped
public class ObservabilityNavigationItem implements NavigationItemProvider {

    private final Environment environment;
    private final NavigationConditions conditions;

    @Inject
    public ObservabilityNavigationItem(Environment environment, NavigationConditions conditions) {
        this.environment = environment;
        this.conditions = conditions;
    }

    @Override
    public String path() {
        return Identifiers.NAV_OBSERVABILITY;
    }

    @Override
    public String label() {
        return consoleMsg().navObservability();
    }

    @Override
    public int order() {
        return NavigationOrder.RUNTIME + 50;
    }

    @Override
    public String ouiaId() {
        return OuiaIds.NAV_OBSERVABILITY;
    }

    @Override
    public Promise<Boolean> available() {
        return environment.standalone()
                ? conditions.subsystem(TelemetryClient.SUBSYSTEM)
                : Promise.resolve(false);
    }
}
