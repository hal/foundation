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
package org.jboss.hal.safehtml;

import java.util.function.BiFunction;
import java.util.function.Function;

import org.gwtproject.safehtml.shared.SafeHtml;
import org.gwtproject.safehtml.shared.SafeHtmlUtils;

/**
 * Sanitizes untrusted HTML strings and returns a {@link SafeHtml} instance.
 * <p>
 * In the browser (J2CL), sanitization is delegated to the <a href="https://github.com/cure53/DOMPurify">DOMPurify</a>
 * JavaScript library. On the JVM, DOMPurify is not available, so the HTML is returned unchanged, wrapped as
 * {@link SafeHtml}. This JVM implementation is for tests only; never render {@link SafeHtml} produced on the JVM.
 * <p>
 * The JVM fallback is installed via a {@link GwtIncompatible}-annotated static initializer. J2CL strips any member
 * annotated with an annotation named {@code GwtIncompatible}, so in the transpiled JavaScript output only the
 * DOMPurify-backed {@code purifier}/{@code purifierWithConfig} functions declared above the initializer remain.
 */
public final class Sanitizer {

    private static Function<String, String> purifier = DOMPurify::sanitize;
    private static BiFunction<String, DOMPurifyConfig, String> purifierWithConfig = DOMPurify::sanitize;

    @GwtIncompatible
    private static final boolean JVM_INSTALLED = installJvm();

    @GwtIncompatible
    private static boolean installJvm() {
        purifier = html -> html;
        purifierWithConfig = (html, config) -> html;
        return true;
    }

    private Sanitizer() {
    }

    /**
     * Sanitizes the given HTML string.
     *
     * @param html the (potentially unsafe) HTML string
     * @return the sanitized HTML, wrapped as {@link SafeHtml}
     */
    public static SafeHtml sanitize(String html) {
        return SafeHtmlUtils.fromTrustedString(purifier.apply(html));
    }

    /**
     * Sanitizes the given HTML string using the given DOMPurify configuration.
     *
     * @param html   the (potentially unsafe) HTML string
     * @param config the DOMPurify configuration, may be {@code null}
     * @return the sanitized HTML, wrapped as {@link SafeHtml}
     */
    public static SafeHtml sanitize(String html, DOMPurifyConfig config) {
        return SafeHtmlUtils.fromTrustedString(purifierWithConfig.apply(html, config));
    }
}
