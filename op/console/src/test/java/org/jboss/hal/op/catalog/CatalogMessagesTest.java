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
package org.jboss.hal.op.catalog;

import org.junit.jupiter.api.Test;

import static org.jboss.hal.op.catalog.CatalogMessages.catalogMsg;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatalogMessagesTest {

    @Test
    void typeCount() {
        assertEquals("Resources (1,234)", catalogMsg().typeCount("Resources", 1234));
    }

    @Test
    void facetCount() {
        assertEquals("(42)", catalogMsg().facetCount(42));
    }

    @Test
    void typeResources() {
        assertTrue(catalogMsg().typeResources("/subsystem=datasources/data-source=ExampleDS").asString()
                .startsWith("<strong>Resources</strong> — addressable nodes"));
    }

    @Test
    void typeAttributes() {
        assertTrue(catalogMsg().typeAttributes("string", "int", "boolean", "read-write", "read-only", "metric",
                "configuration", "runtime").asString()
                .contains("(string, int, boolean, etc.), an access type (read-write, read-only, or metric)"));
    }

    @Test
    void pickResourceEscapesAddress() {
        assertEquals("The address <strong>/subsystem=*</strong> resolves to multiple resources. "
                + "Please pick a resource from the list.", catalogMsg().pickResource("/subsystem=*").asString());
        assertFalse(catalogMsg().pickResource("<script>").asString().contains("<script>"));
    }

    @Test
    void notifications() {
        assertEquals("The address /foo=* does not resolve to any resources.", catalogMsg().noMatchingResources("/foo=*"));
        assertEquals("The address foo is invalid.", catalogMsg().invalidAddress("foo"));
        assertEquals("1 result verified.", catalogMsg().verificationComplete(1));
        assertEquals("7 results verified.", catalogMsg().verificationComplete(7));
    }

    @Test
    void verifyOnServerIntroQuotesButton() {
        assertTrue(catalogMsg().verifyOnServerIntro().contains("Click \"Verify on server\" in the toolbar"));
    }
}
