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
package org.jboss.hal.model.filter;

import java.util.List;

import org.junit.jupiter.api.Test;

import static java.util.stream.Collectors.toList;
import static org.jboss.hal.model.filter.AccessTypeValue.accessTypeValues;
import static org.jboss.hal.model.filter.StorageValue.storageValues;
import static org.jboss.hal.model.filter.TypeValues.typeValues;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FilterValuesTest {

    @Test
    void accessTypeTexts() {
        assertEquals(List.of("Read-write", "Read-only", "Metric"),
                accessTypeValues().stream().map(value -> value.text).collect(toList()));
    }

    @Test
    void storageTexts() {
        assertEquals(List.of("Configuration", "Runtime"),
                storageValues().stream().map(value -> value.text).collect(toList()));
    }

    @Test
    void typeNames() {
        assertEquals(List.of("Boolean", "Bytes", "Numeric", "List", "Object", "Property", "String"),
                typeValues().stream().map(value -> value.name).collect(toList()));
    }
}
