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
package org.jboss.hal.op.configuration;

import org.junit.jupiter.api.Test;

import static org.jboss.hal.op.configuration.ConfigurationMessages.configurationMsg;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigurationMessagesTest {

    @Test
    void pathDescriptionKeepsApostrophe() {
        assertTrue(configurationMsg().pathDescription2("jboss.server.log.dir", "log").asString()
                .contains("server's <code>log</code> directory"));
    }

    @Test
    void interfaceDescriptionKeepsCode() {
        assertTrue(configurationMsg().interfaceDescription1("domain.xml", "host.xml", "standalone.xml").asString()
                .contains("<code>domain.xml</code>, <code>host.xml</code> and <code>standalone.xml</code>"));
    }

    @Test
    void aliases() {
        assertEquals("1 alias", configurationMsg().aliases(1));
        assertEquals("2 aliases", configurationMsg().aliases(2));
        assertEquals("1 / 3 aliases", configurationMsg().aliasesFiltered(1, 3));
    }

    @Test
    void noAliasesKeepsApostrophe() {
        assertEquals("This credential store doesn't contain aliases.", configurationMsg().noAliases());
    }

    @Test
    void deleteAliasQuestionEscapesAlias() {
        assertEquals("Do you really want to delete <b>secret</b>?",
                configurationMsg().deleteAliasQuestion("secret").asString());
        assertFalse(configurationMsg().deleteAliasQuestion("<img>").asString().contains("<img>"));
    }

    @Test
    void aliasNotifications() {
        assertEquals("Alias db has been successfully added.", configurationMsg().aliasAdded("db"));
        assertEquals("Secret for db has been successfully set.", configurationMsg().secretSet("db"));
        assertEquals("Alias db has been successfully removed.", configurationMsg().aliasRemoved("db"));
        assertEquals("Alias db could not be removed.", configurationMsg().aliasNotRemoved("db"));
        assertEquals("No operation definition found for add-alias", configurationMsg().noOperationDefinition("add-alias"));
    }
}
