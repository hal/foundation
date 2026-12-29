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
package org.jboss.hal.ui.navigation.spi;

import java.util.HashSet;
import java.util.Set;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.jboss.hal.dmr.ModelNode;
import org.jboss.hal.dmr.Operation;
import org.jboss.hal.dmr.Property;
import org.jboss.hal.dmr.ResourceAddress;
import org.jboss.hal.dmr.dispatch.Dispatcher;
import org.jboss.hal.env.Environment;

import elemental2.promise.Promise;

import static org.jboss.hal.dmr.ModelDescriptionConstants.CHILD_TYPE;
import static org.jboss.hal.dmr.ModelDescriptionConstants.PROFILE;
import static org.jboss.hal.dmr.ModelDescriptionConstants.READ_CHILDREN_NAMES_OPERATION;
import static org.jboss.hal.dmr.ModelDescriptionConstants.READ_CHILDREN_RESOURCES_OPERATION;
import static org.jboss.hal.dmr.ModelDescriptionConstants.SUBSYSTEM;

/**
 * Common conditions for {@link NavigationItemProvider#available()}. Providers combine conditions themselves, e.g.
 * {@code environment.standalone() ? conditions.subsystem("foo") : Promise.resolve(false)}.
 */
@ApplicationScoped
public class NavigationConditions {

    private final Dispatcher dispatcher;
    private final Environment environment;
    private Promise<Set<String>> subsystems;

    @Inject
    public NavigationConditions(Dispatcher dispatcher, Environment environment) {
        this.dispatcher = dispatcher;
        this.environment = environment;
    }

    /**
     * Resolves to whether the given subsystem exists: in standalone mode at the root, in domain mode in at least one profile.
     * Users without read access to a subsystem don't see it, so the condition is {@code false} for them. Concurrent calls share
     * one in-flight request; results are not cached beyond that.
     */
    public Promise<Boolean> subsystem(String name) {
        return subsystems().then(names -> Promise.resolve(names.contains(name)));
    }

    private Promise<Set<String>> subsystems() {
        if (subsystems == null) {
            Promise<Set<String>> request = environment.domain() ? domainSubsystems() : standaloneSubsystems();
            subsystems = request.then(names -> {
                subsystems = null;
                return Promise.resolve(names);
            }, error -> {
                subsystems = null;
                return Promise.reject(error);
            });
        }
        return subsystems;
    }

    private Promise<Set<String>> standaloneSubsystems() {
        Operation operation = new Operation.Builder(ResourceAddress.root(), READ_CHILDREN_NAMES_OPERATION)
                .param(CHILD_TYPE, SUBSYSTEM)
                .build();
        return dispatcher.execute(operation, false).then(result -> {
            Set<String> names = new HashSet<>();
            for (ModelNode node : result.asList()) {
                names.add(node.asString());
            }
            return Promise.resolve(names);
        });
    }

    private Promise<Set<String>> domainSubsystems() {
        // a non-recursive read returns the names of the subsystems of each profile (with undefined values)
        Operation operation = new Operation.Builder(ResourceAddress.root(), READ_CHILDREN_RESOURCES_OPERATION)
                .param(CHILD_TYPE, PROFILE)
                .build();
        return dispatcher.execute(operation, false).then(result -> {
            Set<String> names = new HashSet<>();
            for (Property profile : result.asPropertyList()) {
                if (profile.getValue().hasDefined(SUBSYSTEM)) {
                    names.addAll(profile.getValue().get(SUBSYSTEM).keys());
                }
            }
            return Promise.resolve(names);
        });
    }
}
