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
package org.jboss.hal.ui.resource.dialog;

import org.junit.jupiter.api.Test;

import static org.jboss.hal.ui.resource.dialog.ResourceDialogMessages.resourceDialogMsg;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ResourceDialogMessagesTest {

    @Test
    void deleteResourceQuestion() {
        assertEquals("Do you really want to delete <strong>ExampleDS</strong>?",
                resourceDialogMsg().deleteResourceQuestion("ExampleDS").asString());
    }

    @Test
    void addTitles() {
        assertEquals("Add <code>ExampleDS</code>", resourceDialogMsg().addNamedResourceTitle("ExampleDS").asString());
        assertEquals("Add Data source", resourceDialogMsg().addTypeTitle("Data source"));
        assertEquals("Add Data source <code>ExampleDS</code>",
                resourceDialogMsg().addTypedResourceTitle("Data source", "ExampleDS").asString());
    }

    @Test
    void wizard() {
        assertEquals("Choose where to add <code>ExampleDS</code> and fill in the required fields.",
                resourceDialogMsg().addResourceWizardDescription("ExampleDS").asString());
        assertEquals("Please select the location where you want to add <code>ExampleDS</code>.",
                resourceDialogMsg().selectLocation("ExampleDS").asString());
    }

    @Test
    void noAddOperationKeepsApostrophe() {
        assertEquals("There's no add operation defined for <code>/foo=bar</code>. Please select another template.",
                resourceDialogMsg().noAddOperation("/foo=bar").asString());
    }

    @Test
    void noOperationDefinition() {
        assertEquals("No operation definition found for reload", resourceDialogMsg().noOperationDefinition("reload"));
    }
}
