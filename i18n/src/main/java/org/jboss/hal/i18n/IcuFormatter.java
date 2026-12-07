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

import org.jboss.hal.safehtml.GwtIncompatible;

import com.ibm.icu.text.MessageFormat;
import com.ibm.icu.util.ULocale;

/**
 * JVM {@link Formatter} backed by ICU4J. Used for server-side rendering and tests, where no JavaScript runtime is
 * available.
 * <p>
 * Annotated with {@link GwtIncompatible} at the class level so J2CL strips this class from the transpiled JavaScript
 * output. Every reference to this class in {@link Catalog} lives in a {@link GwtIncompatible}-annotated member, so J2CL
 * never sees it.
 */
@GwtIncompatible
final class IcuFormatter implements Formatter {

    @Override
    public String format(String pattern, String locale, Map<String, Object> args) {
        try {
            MessageFormat messageFormat = new MessageFormat(pattern, ULocale.forLanguageTag(locale));
            return messageFormat.format(args);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (RuntimeException e) {
            // ICU4J may throw other runtime exceptions for broken patterns or format-time errors; normalize them.
            throw new IllegalArgumentException(e.getMessage(), e);
        }
    }
}
