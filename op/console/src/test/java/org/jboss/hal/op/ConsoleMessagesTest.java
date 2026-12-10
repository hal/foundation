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
package org.jboss.hal.op;

import org.junit.jupiter.api.Test;

import static org.jboss.hal.op.ConsoleMessages.consoleMsg;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ConsoleMessagesTest {

    @Test
    void pageTitle() {
        assertEquals("HAL • Dashboard", consoleMsg().pageTitle("Dashboard"));
    }

    @Test
    void placeholderPage() {
        assertEquals("Home", consoleMsg().home());
    }

    @Test
    void notFound() {
        assertEquals("Page /foo not found", consoleMsg().notFound("/foo"));
    }

    @Test
    void noData() {
        assertEquals("The data for the page /foo could not be loaded.", consoleMsg().noData("/foo"));
    }

    @Test
    void stabilityLevelEscapesLevel() {
        assertEquals("The server has been started with stability level <strong>Preview</strong>",
                consoleMsg().stabilityLevel("Preview").asString());
        assertFalse(consoleMsg().stabilityLevel("<i>x</i>").asString().contains("<i>"));
    }

    @Test
    void stabilityLevelScreenReader() {
        assertEquals("The server has been started with stability level Preview",
                consoleMsg().stabilityLevelScreenReader("Preview"));
    }

    @Test
    void unread() {
        assertEquals("3 unread", consoleMsg().unread(3));
    }

    @Test
    void notificationItemActions() {
        assertEquals("notification item action for Resource added", consoleMsg().notificationItemActions("Resource added"));
    }
}
