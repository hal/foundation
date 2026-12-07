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

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

/** Resolves which translation files to load for a requested locale. */
public final class Locales {

    private static final String ENGLISH_PREFIX = "en-";
    private static final String ENGLISH = "en";

    private Locales() {
    }

    /**
     * Resolves the available locales to load for the given requested locale, most specific first.
     * <p>
     * The requested locale is normalized ({@code _} is treated like {@code -}, comparisons are case-insensitive). For a
     * {@code language-REGION} tag, the full tag is tried first, then the bare language. {@code "en"} and any locale
     * starting with {@code "en-"} always resolve to an empty list, since English needs no translation file.
     *
     * @param requested the requested locale, e.g. {@code "de-AT"}, may be {@code null} or blank
     * @param available the available locales, e.g. as found on disk
     * @return the available locales to load, most specific first, never containing {@code "en"}
     */
    public static List<String> resolve(String requested, Collection<String> available) {
        if (requested == null || requested.isBlank() || available == null || available.isEmpty()) {
            return List.of();
        }

        String normalized = requested.replace('_', '-');
        String lower = normalized.toLowerCase(Locale.ROOT);
        if (lower.equals(ENGLISH) || lower.startsWith(ENGLISH_PREFIX)) {
            return List.of();
        }

        int dash = normalized.indexOf('-');
        String fullTag = normalized;
        String language = dash < 0 ? normalized : normalized.substring(0, dash);

        List<String> resolved = new ArrayList<>();
        String fullMatch = findIgnoreCase(available, fullTag);
        if (fullMatch != null) {
            resolved.add(fullMatch);
        }
        if (dash >= 0) {
            String languageMatch = findIgnoreCase(available, language);
            if (languageMatch != null && !languageMatch.equalsIgnoreCase(fullMatch)) {
                resolved.add(languageMatch);
            }
        }
        return List.copyOf(resolved);
    }

    private static String findIgnoreCase(Collection<String> available, String target) {
        for (String candidate : available) {
            if (candidate.replace('_', '-').equalsIgnoreCase(target)) {
                return candidate;
            }
        }
        return null;
    }
}
