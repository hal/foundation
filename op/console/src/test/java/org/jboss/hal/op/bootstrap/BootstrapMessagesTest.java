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
package org.jboss.hal.op.bootstrap;

import org.junit.jupiter.api.Test;

import static org.jboss.hal.op.bootstrap.BootstrapMessages.bootstrapMsg;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BootstrapMessagesTest {

    @Test
    void notAnEndpointEscapesUrl() {
        String html = bootstrapMsg().notAnEndpoint("http://x\"><script>").asString();
        assertTrue(html.contains("&quot;&gt;&lt;script&gt;"));
        assertFalse(html.contains("<script>"));
    }

    @Test
    void noEndpointFoundWrapsName() {
        assertEquals("The management interface <code>prod</code> was not found.",
                bootstrapMsg().noEndpointFound("prod").asString());
    }


    @Test
    void browserTitleContainsInstanceName() {
        assertEquals("prod | Management Console", bootstrapMsg().browserTitle("prod"));
    }

    @Test
    void standaloneModeDescriptionMarksAllowedOrigin() {
        String html = bootstrapMsg().standaloneModeDescription("http://localhost:9090").asString();
        assertTrue(html.contains("must have an <em>allowed origin</em> for http://localhost:9090."));
    }

    @Test
    void standaloneModeDescriptionEscapesOrigin() {
        assertFalse(bootstrapMsg().standaloneModeDescription("<script>").asString().contains("<script>"));
    }

    @Test
    void allowedOriginCliDescription() {
        assertEquals("Use the following CLI commands to add an allowed origin for http://localhost:9090.<br>"
                        + "For domain mode prepend the first command with <code>/host=primary</code> and use "
                        + "<code>reload --host=primary</code> to reload the domain.",
                bootstrapMsg().allowedOriginCliDescription("http://localhost:9090", "/host=primary",
                        "reload --host=primary").asString());
    }

    @Test
    void browserFallbackTitle() {
        assertEquals("HAL Management Console", bootstrapMsg().browserFallbackTitle());
    }
}
