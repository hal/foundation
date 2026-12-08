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

import org.jboss.elemento.flow.FlowContext;
import org.jboss.elemento.flow.Task;
import org.jboss.elemento.logger.Logger;
import org.jboss.hal.env.Settings;

import elemental2.promise.Promise;

import static org.jboss.hal.env.Settings.Key.RUN_AS;

/**
 * Loads the run-as role from its cookie. The dispatcher applies this role to every operation once the access control provider
 * is known. Please make sure this runs after all bootstrap functions that execute DMR operations: they must not have a
 * run-as role in the dispatcher.
 */
class LoadRunAs implements Task<FlowContext> {

    private static final Logger logger = Logger.getLogger(LoadRunAs.class.getName());
    private final Settings settings;

    LoadRunAs(Settings settings) {
        this.settings = settings;
    }

    @Override
    public Promise<FlowContext> apply(FlowContext context) {
        settings.load(RUN_AS, null);
        logger.info("Run-as: %s", settings.get(RUN_AS));
        return Promise.resolve(context);
    }
}
