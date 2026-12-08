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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jboss.elemento.flow.FlowContext;
import org.jboss.elemento.flow.Task;
import org.jboss.elemento.logger.Logger;
import org.jboss.hal.env.Settings;
import org.jboss.hal.i18n.Catalog;
import org.jboss.hal.i18n.Locales;
import org.jboss.hal.i18n.Translations;

import elemental2.promise.IThenable;
import elemental2.promise.Promise;
import jsinterop.annotations.JsType;
import jsinterop.base.JsPropertyMap;

import static elemental2.dom.DomGlobal.document;
import static jsinterop.annotations.JsPackage.GLOBAL;

/**
 * Loads translated message catalogs for the user's preferred locale and installs them in the {@link Catalog}.
 * <p>
 * Resolves the raw requested locale (from {@link Settings#requestedLocale()}) against the locales available in
 * {@link I18nHost#locales}, sets {@code <html lang>} to the most specific resolved locale (or {@code "en"} if none resolve),
 * and loads every resolved catalog before installing them in resolution order. The requested locale is passed to
 * {@link Locales#resolve(String, java.util.Collection)} unparsed, so a malformed value (e.g. {@code "de_AT"}, {@code ""} or
 * garbage) never throws: it either resolves after normalization or falls back to English.
 * <p>
 * If loading fails, a warning is logged, {@code <html lang>} is reset to {@code "en"}, {@link #FAILED_LOCALE} is set on the
 * flow context so that the caller can notify the user, and the console continues in English. Bootstrap never fails because
 * of translations.
 */
public class LoadMessages implements Task<FlowContext> {

    /** Flow context key holding the requested locale if catalog loading failed. */
    public static final String FAILED_LOCALE = "i18n.failedLocale";
    private static final String ENGLISH = "en";
    private static final Logger logger = Logger.getLogger(LoadMessages.class.getName());

    private final Settings settings;

    LoadMessages(Settings settings) {
        this.settings = settings;
    }

    @Override
    public Promise<FlowContext> apply(FlowContext context) {
        String requested = null;
        try {
            requested = settings.requestedLocale();
            return load(context, requested);
        } catch (RuntimeException e) {
            return failed(context, requested, e);
        }
    }

    private Promise<FlowContext> load(FlowContext context, String requested) {
        List<String> resolved = Locales.resolve(requested, Arrays.asList(I18nHost.locales));
        document.documentElement.lang = resolved.isEmpty() ? ENGLISH : resolved.get(0);
        if (resolved.isEmpty()) {
            return context.resolve();
        }

        @SuppressWarnings("unchecked")
        IThenable<Translations>[] promises = resolved.stream()
                .map(locale -> I18nHost.load(locale).then(messages -> Promise.resolve(toTranslations(locale, messages))))
                .toArray(IThenable[]::new);
        return UntypedPromise.all(promises)
                .then(results -> {
                    List<Translations> translations = new ArrayList<>();
                    for (Object result : results) {
                        translations.add((Translations) result);
                    }
                    Catalog.install(translations);
                    return context.resolve();
                })
                .catch_(error -> failed(context, requested, error));
    }

    private static Promise<FlowContext> failed(FlowContext context, String requested, Object error) {
        logger.warn("Failed to load translations for locale '%s': %o", requested, error);
        document.documentElement.lang = ENGLISH;
        context.set(FAILED_LOCALE, requested);
        return context.resolve();
    }

    private static Translations toTranslations(String locale, JsPropertyMap<String> messages) {
        Map<String, String> copy = new HashMap<>();
        messages.forEach(key -> copy.put(key, messages.get(key)));
        return new Translations(locale, copy);
    }

    /**
     * Narrow {@code Promise.all} binding that resolves to {@code Object[]} instead of a generically typed array.
     * {@code elemental2}'s {@code Promise.all} resolves to {@code V[]}, and J2CL inserts a checked array cast wherever that
     * value is consumed as a Java array; the cast fails at runtime because the array produced by native {@code Promise.all}
     * has no Java component type. Mirrors the same workaround used by {@code elemento-flow}'s internal {@code FlowPromise}.
     */
    @JsType(isNative = true, name = "Promise", namespace = GLOBAL)
    private static class UntypedPromise {

        static native Promise<Object[]> all(IThenable<?>[] promises);
    }
}
