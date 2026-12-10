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

import elemental2.promise.Promise;
import jsinterop.annotations.JsType;
import jsinterop.base.JsPropertyMap;

import static jsinterop.annotations.JsPackage.GLOBAL;

/**
 * JsInterop binding for the {@code halI18n} global set up by {@code main.js} before the compiled console is loaded. Exposes
 * the locales for which a message catalog file exists (derived from the {@code src/i18n/*.json} files found via
 * {@code import.meta.glob}) and a loader that dynamically imports a catalog by locale.
 */
@JsType(isNative = true, namespace = GLOBAL, name = "halI18n")
class I18nHost {

    /** The locales for which a catalog file exists, e.g. {@code ["de", "fr"]}. Never contains {@code "en"}. */
    static String[] locales;

    /** Loads the catalog for the given locale, resolving to its messages keyed by message key. */
    static native Promise<JsPropertyMap<Object>> load(String locale);
}
