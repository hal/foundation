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
package org.jboss.hal.i18n;

import jsinterop.annotations.JsType;
import jsinterop.base.JsPropertyMap;

import static jsinterop.annotations.JsPackage.GLOBAL;

/**
 * J2CL mapping for the <a href="https://formatjs.io/docs/intl-messageformat/">intl-messageformat</a> JavaScript library,
 * used to format ICU message format patterns in the browser.
 */
@JsType(isNative = true, namespace = GLOBAL)
class IntlMessageFormat {

    IntlMessageFormat(String message, String locales, JsPropertyMap<Object> formats, JsPropertyMap<Object> options) {
    }

    native Object format(JsPropertyMap<Object> values);
}
