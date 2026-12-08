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

import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks {@link RichText#ALLOWED_URI_PATTERN} with {@code java.util.regex}. The pattern only uses syntax with identical
 * semantics in JavaScript, where DOMPurify tests it (case-insensitively) against attribute values with whitespace removed.
 */
class RichTextTest {

    private static final Pattern ALLOWED = Pattern.compile(RichText.ALLOWED_URI_PATTERN, Pattern.CASE_INSENSITIVE);

    private static boolean allowed(String uri) {
        return ALLOWED.matcher(uri).lookingAt();
    }

    @Test
    void allowsHttpAndHttps() {
        assertTrue(allowed("http://example.com"));
        assertTrue(allowed("https://example.com/path?q=1"));
        assertTrue(allowed("HTTPS://example.com"));
    }

    @Test
    void allowsRelativeUrls() {
        assertTrue(allowed("/rel"));
        assertTrue(allowed("#anchor"));
        assertTrue(allowed("?q=1"));
        assertTrue(allowed("page.html"));
        assertTrue(allowed("docs/page"));
    }

    @Test
    void rejectsOtherSchemes() {
        assertFalse(allowed("mailto:x@y"));
        assertFalse(allowed("tel:123"));
        assertFalse(allowed("sms:123"));
        assertFalse(allowed("ftp://example.com"));
        assertFalse(allowed("ftps://example.com"));
        assertFalse(allowed("xmpp:x@y"));
        assertFalse(allowed("javascript:alert(1)"));
        assertFalse(allowed("data:text/html,x"));
    }
}
