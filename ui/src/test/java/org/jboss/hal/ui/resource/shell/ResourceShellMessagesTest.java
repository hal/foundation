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
package org.jboss.hal.ui.resource.shell;

import org.junit.jupiter.api.Test;

import static org.jboss.hal.ui.resource.shell.ResourceShellMessages.resourceShellMsg;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ResourceShellMessagesTest {

    @Test
    void operationFailed() {
        assertEquals("Unable to view resource. Operation <code>read-resource</code> failed:",
                resourceShellMsg().operationFailed("read-resource").asString());
    }

    @Test
    void providedBy() {
        assertEquals("provided by 1 resource", resourceShellMsg().providedBy(1));
        assertEquals("provided by 3 resources", resourceShellMsg().providedBy(3));
    }

    @Test
    void capabilityProviders() {
        assertEquals("Attribute <strong>ds</strong> references the capability<br><strong><code>org.wildfly.data-source"
                        + "</code></strong><br>provided by <strong>2</strong> resources:",
                resourceShellMsg().capabilityProviders("ds", "org.wildfly.data-source", 2).asString());
    }

    @Test
    void resetTooltip() {
        assertEquals("Reset attributes to their initial or default value. Applied only to nillable attributes without "
                + "relationships to other attributes.", resourceShellMsg().resetTooltip());
    }
}
