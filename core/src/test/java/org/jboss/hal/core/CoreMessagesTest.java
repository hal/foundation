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
package org.jboss.hal.core;

import org.junit.jupiter.api.Test;

import static org.jboss.hal.core.CoreMessages.coreMsg;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CoreMessagesTest {

    private static final String RESOURCE = "Data Source ExampleDS";

    @Test
    void resourceAdded() {
        assertEquals("Data Source ExampleDS has been successfully added.", coreMsg().resourceAdded(RESOURCE));
    }

    @Test
    void addFailed() {
        assertEquals("An error occurred while adding Data Source ExampleDS.", coreMsg().addFailed(RESOURCE));
    }

    @Test
    void resourceUpdated() {
        assertEquals("Data Source ExampleDS has been successfully updated.", coreMsg().resourceUpdated(RESOURCE));
    }

    @Test
    void updateFailed() {
        assertEquals("An error occurred while updating Data Source ExampleDS.", coreMsg().updateFailed(RESOURCE));
    }

    @Test
    void notModified() {
        assertEquals("Data Source ExampleDS has not been modified.", coreMsg().notModified(RESOURCE));
    }

    @Test
    void readFailed() {
        assertEquals("An error occurred while reading Data Source ExampleDS.", coreMsg().readFailed(RESOURCE));
    }

    @Test
    void resourceDeleted() {
        assertEquals("Data Source ExampleDS has been successfully deleted.", coreMsg().resourceDeleted(RESOURCE));
    }

    @Test
    void deleteFailed() {
        assertEquals("An error occurred while deleting Data Source ExampleDS.", coreMsg().deleteFailed(RESOURCE));
    }

    @Test
    void notYetImplemented() {
        assertEquals("Not yet implemented", coreMsg().notYetImplementedTitle());
        assertEquals("This feature is not yet implemented", coreMsg().notYetImplemented());
    }
}
