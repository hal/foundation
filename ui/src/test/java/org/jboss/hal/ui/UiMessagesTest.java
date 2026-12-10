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
package org.jboss.hal.ui;

import org.junit.jupiter.api.Test;

import static org.jboss.hal.ui.UiMessages.uiMsg;
import static org.junit.jupiter.api.Assertions.assertEquals;

class UiMessagesTest {

    @Test
    void deprecation() {
        assertEquals("Deprecated since 24.0.0", uiMsg().deprecatedSince("24.0.0"));
        assertEquals("Reason: Use foo instead", uiMsg().deprecationReason("Use foo instead"));
    }

    @Test
    void capabilityReference() {
        assertEquals("References the capability <code>org.wildfly.data-source</code>.",
                uiMsg().attributeCapabilityReference("org.wildfly.data-source").asString());
    }

    @Test
    void unitAndDefault() {
        assertEquals("Uses <em>SECONDS</em> as unit.", uiMsg().attributeUnit("SECONDS").asString());
        assertEquals("Defaults to <em>42</em> when undefined.", uiMsg().attributeDefault("42").asString());
    }

    @Test
    void requiresAndAlternatives() {
        assertEquals("Requires <code>path, relative-to</code>", uiMsg().attributeRequires("path, relative-to").asString());
        assertEquals("Mutually exclusive to <code>path</code>", uiMsg().attributeAlternatives("path").asString());
    }

    @Test
    void richTextArgumentsAreEscaped() {
        assertEquals("Defaults to <em>&lt;b&gt;x&lt;/b&gt;</em> when undefined.",
                uiMsg().attributeDefault("<b>x</b>").asString());
    }

    @Test
    void restartModesKeepApostrophes() {
        assertEquals("A modification doesn't require a restart.", uiMsg().restartNoServices());
        assertEquals("A modification requires a restart of services, associated with the attribute's resource, "
                + "but does not require a restart of all services or a full JVM restart.", uiMsg().restartResourceServices());
    }

    @Test
    void attributeDescriptionLabel() {
        assertEquals("Relative to description", uiMsg().attributeDescriptionLabel("Relative to"));
    }
}
