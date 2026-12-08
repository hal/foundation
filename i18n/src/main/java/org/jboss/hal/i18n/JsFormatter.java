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

import java.util.HashMap;
import java.util.Map;

import jsinterop.base.JsPropertyMap;

/**
 * Browser {@link Formatter} backed by the intl-messageformat JavaScript library. {@link IntlMessageFormat} instances are
 * cached by {@code locale + pattern} since constructing them is comparatively expensive. The cache is an unbounded
 * {@link HashMap}: it is naturally bounded by the number of distinct (message, locale) pairs ever formatted.
 */
final class JsFormatter implements Formatter {

    private static final char CACHE_KEY_SEPARATOR = '\u0000';

    private final Map<String, IntlMessageFormat> cache = new HashMap<>();

    @Override
    public String format(String pattern, String locale, Map<String, Object> args) {
        String cacheKey = locale + CACHE_KEY_SEPARATOR + pattern;
        try {
            IntlMessageFormat intlMessageFormat = cache.computeIfAbsent(cacheKey,
                    key -> new IntlMessageFormat(pattern, locale, null, JsPropertyMap.of("ignoreTag", true)));
            Object formatted = intlMessageFormat.format(toJsPropertyMap(args));
            return String.valueOf(formatted);
        } catch (RuntimeException e) {
            // Construction or formatting failed (e.g. invalid pattern). Do not cache a broken formatter.
            cache.remove(cacheKey);
            throw new IllegalArgumentException(e.getMessage(), e);
        }
    }

    private static JsPropertyMap<Object> toJsPropertyMap(Map<String, Object> args) {
        JsPropertyMap<Object> map = JsPropertyMap.of();
        if (args != null) {
            args.forEach(map::set);
        }
        return map;
    }
}
