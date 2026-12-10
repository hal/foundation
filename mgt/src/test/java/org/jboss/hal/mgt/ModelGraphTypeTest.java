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
package org.jboss.hal.mgt;

import java.util.List;

import org.junit.jupiter.api.Test;

import static java.util.stream.Collectors.toList;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ModelGraphTypeTest {

    @Test
    void labels() {
        assertEquals(List.of("All", "Resources", "Attributes", "Operations", "Capabilities"),
                List.of(ModelGraphType.values()).stream().map(ModelGraphType::label).collect(toList()));
    }

    @Test
    void singularLabels() {
        assertEquals(List.of("All", "Resource", "Attribute", "Operation", "Capability"),
                List.of(ModelGraphType.values()).stream().map(ModelGraphType::singularLabel).collect(toList()));
    }
}
