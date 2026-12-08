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
package org.jboss.hal.op.bootstrap;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.jboss.elemento.flow.FlowContext;
import org.jboss.elemento.flow.Subscription;
import org.jboss.hal.dmr.dispatch.Dispatcher;
import org.jboss.hal.env.Endpoints;
import org.jboss.hal.env.Environment;
import org.jboss.hal.env.Settings;
import org.jboss.hal.meta.StatementContext;
import org.jboss.hal.model.user.Current;
import org.jboss.hal.model.user.User;
import org.jboss.hal.op.endpoint.EndpointStorage;

import static java.util.Arrays.asList;
import static org.jboss.elemento.flow.Flow.sequential;

/**
 * Orchestrates the sequential bootstrap process for the halOP console. The bootstrap runs a series of tasks in order:
 * SetLogLevel, LoadSettings, LoadMessages, SelectEndpoint, SingleSignOnSupport, ReadEnvironment, ReadHostNames,
 * FindDomainController, ReadStability, LoadRunAs, and SetTitle. Fails fast on the first error.
 * <p>
 * {@link LoadSettings} runs first, so that {@link LoadMessages} can use the locale setting. The run-as role is loaded later by
 * {@link LoadRunAs}, so that the DMR bootstrap steps run without it.
 */
@ApplicationScoped
@SuppressWarnings("CdiUnproxyableBeanTypesInspection")
public class Bootstrap {

    @Inject Endpoints endpoints;
    @Inject EndpointStorage endpointStorage;
    @Inject Dispatcher dispatcher;
    @Inject Environment environment;
    @Inject StatementContext statementContext;
    @Inject @Current User user;
    @Inject Settings settings;

    /** Starts the bootstrap flow and returns a subscription to observe the result. */
    public Subscription<FlowContext> run() {
        return sequential(new FlowContext(), asList(
                new SetLogLevel(),
                new LoadSettings(settings),
                new LoadMessages(settings),
                new SelectEndpoint(endpoints, endpointStorage),
                new SingleSignOnSupport(),
                new ReadEnvironment(dispatcher, environment, user),
                new ReadHostNames(dispatcher, environment),
                new FindDomainController(dispatcher, environment, statementContext),
                new ReadStability(dispatcher, environment, statementContext),
                new LoadRunAs(settings),
                new SetTitle(settings, environment)
        )).failFast(true);
    }
}
