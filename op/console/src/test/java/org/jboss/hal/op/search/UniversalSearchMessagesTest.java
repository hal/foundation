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
package org.jboss.hal.op.search;

import org.junit.jupiter.api.Test;

import static org.jboss.hal.op.search.UniversalSearchMessages.searchMsg;
import static org.junit.jupiter.api.Assertions.assertEquals;

class UniversalSearchMessagesTest {

    @Test
    void placeholder() {
        assertEquals("Search or filter by a: r: o: c: — start with / for addresses…",
                searchMsg().placeholder("a:", "r:", "o:", "c:", "/"));
    }

    @Test
    void invalidAddress() {
        assertEquals("\"foo\" is not a valid resource address", searchMsg().invalidAddress("foo"));
    }

    @Test
    void pickList() {
        assertEquals("The resource \"/subsystem=*\" can be resolved to 3 resources. Please select one.",
                searchMsg().pickResource("/subsystem=*", 3));
        assertEquals("The attribute \"enabled\" is defined in 4 resources. Please select one.",
                searchMsg().pickAttribute("enabled", 4));
        assertEquals("The operation \"reload\" is defined in 2 resources. Please select one.",
                searchMsg().pickOperation("reload", 2));
        assertEquals("The capability \"org.wildfly.data-source\" is declared in 2 resources. Please select one.",
                searchMsg().pickCapability("org.wildfly.data-source", 2));
        assertEquals("Found 5 matching resources. Please select one.", searchMsg().pickMatching(5));
    }

    @Test
    void errors() {
        assertEquals("No resources found for enabled.", searchMsg().noResourcesFoundFor("enabled"));
        assertEquals("The resource /foo=bar does not exist.", searchMsg().resourceNotFound("/foo=bar"));
    }
}
