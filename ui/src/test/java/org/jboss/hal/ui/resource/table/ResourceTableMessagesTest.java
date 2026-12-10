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
package org.jboss.hal.ui.resource.table;

import org.junit.jupiter.api.Test;

import static org.jboss.hal.ui.resource.table.ResourceTableMessages.resourceTableMsg;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ResourceTableMessagesTest {

    @Test
    void columns() {
        assertEquals("Name", resourceTableMsg().nameColumn());
        assertEquals("Dynamic elements", resourceTableMsg().dynamicElementsColumn());
        assertEquals("Execute operation", resourceTableMsg().executeColumn());
    }

    @Test
    void capabilities() {
        assertEquals("This resource provides no capabilities.", resourceTableMsg().noCapabilities());
        assertEquals("This capability can be referenced by the following attributes and resources.",
                resourceTableMsg().referencesCaption());
    }
}
