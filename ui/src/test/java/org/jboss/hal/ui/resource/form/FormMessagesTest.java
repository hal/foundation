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
package org.jboss.hal.ui.resource.form;

import org.junit.jupiter.api.Test;

import static org.jboss.hal.ui.resource.form.FormMessages.formMsg;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FormMessagesTest {

    @Test
    void exactlyOneAlternative() {
        assertEquals("One of 'Path' or 'Relative to' must be defined.",
                formMsg().exactlyOneAlternative("'Path' or 'Relative to'"));
    }

    @Test
    void requiredBy() {
        assertEquals("Path is required when 'Relative to' is set.", formMsg().requiredBy("Path", "'Relative to'"));
    }

    @Test
    void requiredBecause() {
        assertEquals("Required because 'Relative to' is set.", formMsg().requiredBecause("'Relative to'"));
    }

    @Test
    void notMoreThanOneAlternative() {
        assertEquals("Only one of 'Path' or 'Relative to' may be set at the same time.",
                formMsg().notMoreThanOneAlternative("'Path' or 'Relative to'"));
    }

    @Test
    void mutuallyExclusive() {
        assertEquals("Mutually exclusive with 'Path' and 'Relative to'.",
                formMsg().mutuallyExclusive("'Path' and 'Relative to'"));
    }

    @Test
    void quotedLabel() {
        assertEquals("'Relative to'", formMsg().quotedLabel("Relative to"));
    }

    @Test
    void requiredAttribute() {
        assertEquals("Path is a required attribute.", formMsg().requiredAttribute("Path"));
    }

    @Test
    void numberValidation() {
        assertEquals("The value is not a number. Only values of type INT are allowed.", formMsg().notANumber("INT"));
        assertEquals("The value is out of range. The value must be >= 1 and <= 2147483647.",
                formMsg().outOfRange("1", "2147483647"));
    }

    @Test
    void addNewItem() {
        assertEquals("Add \"foo\"...", formMsg().addNewItem("foo"));
    }

    @Test
    void keyValueHelp() {
        assertEquals("Use <key>=<value> to add new entries.", formMsg().keyValueHelp());
    }

    @Test
    void entryTitles() {
        assertEquals("Add Mapping", formMsg().addEntryTitle("Mapping"));
        assertEquals("Edit Mapping", formMsg().editEntryTitle("Mapping"));
    }

    @Test
    void noProviderPoints() {
        assertEquals("No provider points found for org.wildfly.data-source.",
                formMsg().noProviderPoints("org.wildfly.data-source"));
    }
}
