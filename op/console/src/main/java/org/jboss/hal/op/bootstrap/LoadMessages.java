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
import org.jboss.elemento.i18n.I18n;
import org.jboss.hal.env.Settings;

import elemental2.promise.Promise;

/**
 * Loads the message catalogs for the user's preferred locale using {@link I18n#load(String, String[], java.util.function.Function)}.
 * <p>
 * The requested locale comes from {@link Settings#requestedLocale()} and is resolved against the locales available in
 * {@link I18nHost#locales}. {@code I18n} validates the requested locale, loads the catalogs (most specific first), and sets
 * the effective locale for messages, {@code elemento-intl} and {@code <html lang>}.
 * <p>
 * If loading fails, {@code I18n} logs the failure and keeps English. This task then sets {@link #FAILED_LOCALE} on the flow
 * context so that the caller can notify the user. Bootstrap never fails because of translations.
 */
public class LoadMessages implements Task<FlowContext> {

    /** Flow context key holding the requested locale if catalog loading failed. */
    public static final String FAILED_LOCALE = "i18n.failedLocale";

    private final Settings settings;

    LoadMessages(Settings settings) {
        this.settings = settings;
    }

    @Override
    public Promise<FlowContext> apply(FlowContext context) {
        return I18n.load(settings.requestedLocale(), I18nHost.locales, I18nHost::load)
                .then(result -> {
                    if (result.isFailed()) {
                        context.set(FAILED_LOCALE, result.requestedLocale());
                    }
                    return context.resolve();
                });
    }
}
