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

import java.util.Map;

/**
 * A single locale's set of translated messages, keyed by message key ({@code <Bundle>.<method>}, e.g.
 * {@code ResourceMessages.save}).
 *
 * @param locale   the locale this instance holds translations for, e.g. {@code "de"} or {@code "de-AT"}
 * @param messages the translated messages, keyed by message key
 */
public record Translations(String locale, Map<String, String> messages) {

    public Translations {
        if (locale == null || locale.isBlank()) {
            throw new IllegalArgumentException("locale must not be null or blank");
        }
        messages = messages == null ? Map.of() : Map.copyOf(messages);
    }
}
