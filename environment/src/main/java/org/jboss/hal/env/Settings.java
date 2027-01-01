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
package org.jboss.hal.env;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.enterprise.context.ApplicationScoped;

import org.jboss.elemento.Id;
import org.jboss.elemento.intl.Locale;
import org.jboss.elemento.logger.Logger;
import org.jboss.hal.resources.Ids;

import static elemental2.dom.DomGlobal.navigator;
import static java.util.Arrays.asList;
import static java.util.stream.Collectors.joining;

/**
 * Cookie-backed user preferences for the management console. Each setting is identified by a {@link Key} and stored as a
 * browser cookie. Settings can be persistent (surviving browser restarts) or session-scoped.
 */
@ApplicationScoped
public class Settings {

    /** The default locale used when no locale preference is stored. */
    public static final String DEFAULT_LOCALE = "en";
    private static final int EXPIRES = 365; // days
    private static final Logger logger = Logger.getLogger(Settings.class.getName());

    private final Map<Key, Value> values;

    public Settings() {
        values = new EnumMap<>(Key.class);
    }

    /**
     * Loads a setting from its cookie, falling back to the given default value if the cookie is absent.
     */
    public <T> void load(Key key, T defaultValue) {
        String value = Cookies.get(cookieName(key));
        if (value == null) {
            if (defaultValue != null) {
                value = String.valueOf(defaultValue);
            }
        }
        if (value != null) {
            values.put(key, new Value(value));
        }
    }

    /**
     * Returns the value for the given key, or {@link Value#EMPTY} if not set.
     */
    public Value get(Key key) {
        return values.getOrDefault(key, Value.EMPTY);
    }

    /**
     * Sets a setting value and persists it to a cookie. Persistent keys survive browser restarts; session keys are cleared
     * when the browser closes.
     */
    public <T> void set(Key key, T value) {
        values.put(key, new Value(value != null ? String.valueOf(value) : null));
        if (value == null) {
            Cookies.remove(cookieName(key));
        } else {
            if (key.persistent) {
                Cookies.set(cookieName(key), String.valueOf(value), EXPIRES);
            } else {
                Cookies.set(cookieName(key), String.valueOf(value));
            }
        }
    }

    /**
     * Returns the raw locale preference: the {@link Key#LOCALE} setting if defined, otherwise the browser language. The
     * value is not validated and may be malformed (e.g. {@code "de_AT"}, {@code ""} or garbage from a hand-edited cookie).
     */
    public String requestedLocale() {
        Value value = get(Key.LOCALE);
        return value.defined() && value.value != null ? value.value : navigator.language;
    }

    /**
     * Returns the locale from the {@link Key#LOCALE} setting, falling back to the browser language and then to
     * {@link #DEFAULT_LOCALE} if a value is missing or malformed. Never throws.
     * <p>
     * This is the locale the user requested, regardless of which message catalogs are available. To format values, use the
     * effective locale {@code I18n.locale()} instead, so that formatted values match the language of the messages.
     */
    public Locale locale() {
        for (String tag : localeCandidates(requestedLocale(), navigator.language)) {
            try {
                return new Locale(tag);
            } catch (RuntimeException e) {
                logger.debug("Ignore malformed locale '%s': %s", tag, e.getMessage());
            }
        }
        return new Locale(DEFAULT_LOCALE);
    }

    /**
     * Returns the locale tags to try, in order: the requested locale, the browser language, and {@link #DEFAULT_LOCALE}.
     * Blank values are skipped, {@code _} is normalized to {@code -}, and duplicates are removed. Malformed tags are kept;
     * the caller has to reject them.
     */
    static List<String> localeCandidates(String requested, String browser) {
        Set<String> candidates = new LinkedHashSet<>();
        for (String value : asList(requested, browser, DEFAULT_LOCALE)) {
            if (value != null && !value.isBlank()) {
                candidates.add(value.trim().replace('_', '-'));
            }
        }
        return List.copyOf(candidates);
    }

    @Override
    public String toString() {
        return values.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .collect(joining(", "));
    }

    private String cookieName(Key key) {
        return Id.build(Ids.COOKIE, key.key);
    }

    /**
     * Setting keys with their cookie identifier and persistence flag.
     */
    public enum Key {
        /** The browser tab title pattern. */
        TITLE("title", true),

        /** The user's preferred locale. */
        LOCALE("locale", true),

        /** Whether to show global operations in the model browser. */
        SHOW_GLOBAL_OPERATIONS("show-global-operations", true),

        /**
         * Port of the MGT container to use instead of the one derived from the WildFly version. Useful if no MGT container
         * matches the connected WildFly version.
         */
        MODEL_GRAPH_PORT("model-graph-port", true),

        /** Roles to impersonate (session-scoped); multiple roles are separated by commas. */
        RUN_AS("run-as", false),

        /** Fallback key for unrecognized setting names. */
        UNDEFINED("undefined", false);

        /** Looks up a {@link Key} by its cookie identifier string, returning {@link #UNDEFINED} if not found. */
        public static Key from(String key) {
            return switch (key) {
                case "title" -> TITLE;
                case "locale" -> LOCALE;
                case "show-global-operations" -> SHOW_GLOBAL_OPERATIONS;
                case "model-graph-port" -> MODEL_GRAPH_PORT;
                case "run-as" -> RUN_AS;
                default -> UNDEFINED;
            };
        }

        private final String key;
        private final boolean persistent;

        Key(String key, boolean persistent) {
            this.key = key;
            this.persistent = persistent;
        }

        /** Returns the cookie identifier for this key. */
        public String key() {
            return key;
        }
    }

    /**
     * A typed wrapper around a setting's string value, providing conversion to boolean, int, and set types.
     */
    public static class Value {

        private static final Value EMPTY = new Value("undefined");
        private static final String SEPARATOR_REGEX = "\\|";

        private final String value;

        private Value(String value) {
            this.value = value;
        }

        /** Returns the value as a boolean. */
        public boolean asBoolean() {
            return Boolean.parseBoolean(value);
        }

        /** Returns the value as an integer, falling back to the given default on parse errors. */
        public int asInt(int defaultValue) {
            if (value != null && defined()) {
                try {
                    return Integer.parseInt(value);
                } catch (NumberFormatException e) {
                    return defaultValue;
                }
            }
            return defaultValue;
        }

        /**
         * Splits the value on the pipe character ({@code |}) and returns the parts as a set. Returns an empty set if the
         * value is {@code null} or not {@linkplain #defined() defined}.
         */
        public Set<String> asSet() {
            if (value != null && defined()) {
                String[] values = value.split(SEPARATOR_REGEX);
                return new HashSet<>(asList(values));
            }
            return Collections.emptySet();
        }

        /** Returns the raw string value. */
        public String value() {
            return value;
        }

        /** Returns {@code true} if the value is not the {@code "undefined"} sentinel. */
        public boolean defined() {
            return !"undefined".equals(value);
        }

        @Override
        public String toString() {
            return value;
        }
    }
}
