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

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.logging.Level;

import org.jboss.elemento.logger.Logger;
import org.jboss.hal.safehtml.GwtIncompatible;

/**
 * The runtime message catalog. Holds an ordered chain of {@link Translations}, most specific locale first, and formats
 * messages by trying each translation in the chain before falling back to the English text.
 * <p>
 * In the browser (J2CL), messages are formatted with the intl-messageformat JavaScript library ({@link JsFormatter}). On
 * the JVM (tests only), formatting is delegated to ICU4J ({@link IcuFormatter}), installed via a
 * {@link GwtIncompatible}-annotated static initializer following the same JVM/J2CL split used by
 * {@code org.jboss.hal.safehtml.Sanitizer}.
 * <p>
 * Logging follows the same split: {@link org.jboss.elemento.logger.Logger} is JavaScript-only (it formats timestamps using
 * a native {@code Date}), so warnings and errors are routed through {@code java.util.logging} on the JVM instead of being
 * silently dropped.
 */
public final class Catalog {

    private static final String ENGLISH = "en";
    private static final Logger logger = Logger.getLogger(Catalog.class.getName());

    private static List<Translations> chain = List.of();
    private static Formatter formatter = new JsFormatter();
    private static BiConsumer<String, Object[]> warn = (message, args) -> logger.warn(message, args);
    private static BiConsumer<String, Object[]> error = (message, args) -> logger.error(message, args);

    @GwtIncompatible
    private static final boolean JVM_INSTALLED = installJvm();

    @GwtIncompatible
    private static boolean installJvm() {
        formatter = new IcuFormatter();
        warn = (message, args) -> jvmLog(Level.WARNING, message, args);
        error = (message, args) -> jvmLog(Level.SEVERE, message, args);
        return true;
    }

    @GwtIncompatible
    private static void jvmLog(Level level, String message, Object[] args) {
        java.util.logging.Logger.getLogger(Catalog.class.getName()).log(level, String.format(message, args));
    }

    private Catalog() {
    }

    /**
     * Installs the given chain of translations, replacing any previously installed chain.
     *
     * @param translations the translations to install, most specific locale first
     */
    public static void install(List<Translations> translations) {
        chain = translations == null ? List.of() : List.copyOf(translations);
    }

    /** Resets the catalog to no translations, i.e. English only. */
    public static void reset() {
        chain = List.of();
    }

    /**
     * @return the locale of the first (most specific) translation in the chain, or {@code "en"} if the chain is empty
     */
    public static String locale() {
        return chain.isEmpty() ? ENGLISH : chain.get(0).locale();
    }

    /**
     * Formats the message identified by {@code key}. Tries each installed translation in chain order, falling back to
     * {@code english} (formatted for locale {@code "en"}) if no translation applies, and finally to {@code key} itself if
     * even the English text is broken.
     *
     * @param key     the message key, {@code <Bundle>.<method>}, e.g. {@code ResourceMessages.save}
     * @param english the English ICU message format pattern, used as fallback text
     * @param args    the named arguments referenced by the pattern
     * @return the formatted message, the English fallback, or {@code key} if nothing could be formatted
     */
    public static String format(String key, String english, Map<String, Object> args) {
        for (Translations translations : chain) {
            String pattern = translations.messages().get(key);
            if (pattern != null) {
                try {
                    return formatter.format(pattern, translations.locale(), args);
                } catch (IllegalArgumentException e) {
                    warn.accept("Invalid translation for key '%s' in locale '%s': %s",
                            new Object[] { key, translations.locale(), e.getMessage() });
                }
            }
        }
        try {
            return formatter.format(english, ENGLISH, args);
        } catch (IllegalArgumentException e) {
            error.accept("Invalid English message for key '%s': %s", new Object[] { key, e.getMessage() });
            return key;
        }
    }
}
