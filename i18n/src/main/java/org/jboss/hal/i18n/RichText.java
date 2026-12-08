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

import java.util.function.Function;

import org.gwtproject.safehtml.shared.SafeHtml;
import org.gwtproject.safehtml.shared.SafeHtmlUtils;
import org.jboss.hal.safehtml.DOMPurifyConfig;
import org.jboss.hal.safehtml.GwtIncompatible;
import org.jboss.hal.safehtml.Sanitizer;

import elemental2.core.JsRegExp;
import jsinterop.base.Js;

/**
 * Sanitizes rich text contained in translated messages (e.g. produced by ICU message format {@code <a>...</a>} style
 * tags) with a small, fixed allow-list of tags and attributes suitable for inline text formatting.
 * <p>
 * Allowed tags are {@code b}, {@code strong}, {@code em}, {@code code}, {@code br} and {@code a}; allowed attributes are
 * {@code href} and {@code target}. Data and ARIA attributes are removed, and {@code href} values must be {@code http:},
 * {@code https:} or relative URLs; links with any other scheme (e.g. {@code mailto:} or {@code javascript:}) lose their
 * {@code href}.
 * <p>
 * In the browser (J2CL), sanitization is delegated to DOMPurify via {@link Sanitizer#sanitize(String, DOMPurifyConfig)}.
 * On the JVM, the input is returned unchanged, following the same JVM/J2CL split used by {@link Sanitizer} itself. This
 * JVM implementation is for tests only; never render {@link SafeHtml} produced on the JVM. The DOMPurify configuration is built lazily inside the JS path, so no native
 * {@link DOMPurifyConfig} is ever created on the JVM.
 */
public final class RichText {

    private static final String[] ALLOWED_TAGS = { "b", "strong", "em", "code", "br", "a" };
    private static final String[] ALLOWED_ATTR = { "href", "target" };
    /**
     * Allows {@code http:} and {@code https:} URLs and relative URLs: values starting with a character other than a letter
     * (e.g. {@code /}, {@code #}, {@code ?}), or with letters not followed by a scheme colon. Derived from DOMPurify's
     * default {@code IS_ALLOWED_URI} with all other schemes removed.
     */
    static final String ALLOWED_URI_PATTERN = "^(?:https?:|[^a-z]|[a-z+.\\-]+(?:[^a-z+.\\-:]|$))";

    private static Function<String, SafeHtml> sanitizer = html -> Sanitizer.sanitize(html, richTextConfig());

    @GwtIncompatible
    private static final boolean JVM_INSTALLED = installJvm();

    @GwtIncompatible
    private static boolean installJvm() {
        sanitizer = SafeHtmlUtils::fromTrustedString;
        return true;
    }

    private RichText() {
    }

    /**
     * Sanitizes the given HTML string using the {@code i18n} allow-list.
     *
     * @param html the (potentially unsafe) HTML string
     * @return the sanitized HTML, wrapped as {@link SafeHtml}
     */
    public static SafeHtml sanitize(String html) {
        return sanitizer.apply(html);
    }

    private static DOMPurifyConfig richTextConfig() {
        return DOMPurifyConfig.domPurifyConfig()
                .allowedTags(Js.uncheckedCast(ALLOWED_TAGS))
                .allowedAttr(Js.uncheckedCast(ALLOWED_ATTR))
                .allowDataAttr(false)
                .allowAriaAttr(false)
                .allowedUriRegexp(new JsRegExp(ALLOWED_URI_PATTERN, "i"));
    }
}
