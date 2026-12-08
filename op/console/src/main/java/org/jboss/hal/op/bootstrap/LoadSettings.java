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
import org.jboss.hal.resources.Names;

import elemental2.promise.Promise;

import static org.jboss.hal.env.Settings.Key.LOCALE;
import static org.jboss.hal.env.Settings.Key.MODEL_GRAPH_PORT;
import static org.jboss.hal.env.Settings.Key.SHOW_GLOBAL_OPERATIONS;
import static org.jboss.hal.env.Settings.Key.TITLE;

/**
 * Loads the settings (except the run-as role) from their cookies. Runs at the very beginning of the bootstrap, so that later
 * steps like {@link LoadMessages} can use them.
 * <p>
 * The run-as role is deliberately not loaded here: the dispatcher applies it to every operation once the access control
 * provider is known, but the DMR bootstrap steps must run without it. {@link LoadRunAs} loads it after these steps.
 */
class LoadSettings implements Task<FlowContext> {

    private static final Logger logger = Logger.getLogger(LoadSettings.class.getName());
    private final Settings settings;

    LoadSettings(Settings settings) {
        this.settings = settings;
    }

    @Override
    public Promise<FlowContext> apply(FlowContext context) {
        settings.load(TITLE, Names.BROWSER_DEFAULT_TITLE);
        settings.load(LOCALE, null);
        settings.load(SHOW_GLOBAL_OPERATIONS, false);
        settings.load(MODEL_GRAPH_PORT, null);
        logger.info("Settings: %s", settings);
        return Promise.resolve(context);
    }
}
