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
 * Formats an ICU message format pattern for a given locale. Implementations are expected to support, at a minimum, plural
 * and select ICU message format rules.
 */
public interface Formatter {

    /**
     * Formats the given pattern for the given locale.
     *
     * @param pattern the ICU message format pattern
     * @param locale  the locale used to resolve locale specific rules such as plurals
     * @param args    the named arguments referenced by the pattern
     * @return the formatted message
     * @throws IllegalArgumentException if the pattern is invalid or cannot be formatted with the given arguments
     */
    String format(String pattern, String locale, Map<String, Object> args);
}
