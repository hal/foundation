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
package org.jboss.hal.ui.modelbrowser;

import org.junit.jupiter.api.Test;

import static org.jboss.hal.ui.modelbrowser.ModelBrowserMessages.modelBrowserMsg;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ModelBrowserMessagesTest {

    private static final String ADDRESS = "/subsystem=datasources/data-source=ExampleDS";

    @Test
    void goBackAndForward() {
        assertEquals("Go back to " + ADDRESS, modelBrowserMsg().goBackTo(ADDRESS));
        assertEquals("Go forward to " + ADDRESS, modelBrowserMsg().goForwardTo(ADDRESS));
    }

    @Test
    void helpIntroKeepsApostrophes() {
        assertEquals("Given comparison is 'contains':", modelBrowserMsg().scopeHelpIntro());
        assertEquals("Given scope is 'Name':", modelBrowserMsg().comparisonHelpIntro());
    }

    @Test
    void processing() {
        assertEquals("Process " + ADDRESS, modelBrowserMsg().processing(ADDRESS));
    }

    @Test
    void searchError() {
        assertEquals("Error while searching: timeout", modelBrowserMsg().searchError("timeout"));
    }

    @Test
    void searchResultPlural() {
        assertEquals("Found <strong>3</strong> matches in <strong>42</strong> resources.",
                modelBrowserMsg().searchResult(3, 42).asString());
    }

    @Test
    void searchResultSingular() {
        assertEquals("Found <strong>1</strong> match in <strong>1</strong> resource.",
                modelBrowserMsg().searchResult(1, 1).asString());
    }

    @Test
    void childResourcesOf() {
        assertEquals("Child resources of <code>data-source</code>",
                modelBrowserMsg().childResourcesOf("data-source").asString());
        assertEquals("Singleton child resources of <code>service</code>",
                modelBrowserMsg().singletonChildResourcesOf("service").asString());
    }
}
