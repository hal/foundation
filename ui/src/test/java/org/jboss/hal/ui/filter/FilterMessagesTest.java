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
package org.jboss.hal.ui.filter;

import org.junit.jupiter.api.Test;

import static org.jboss.hal.ui.filter.FilterMessages.filterMsg;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FilterMessagesTest {

    @Test
    void filterNames() {
        assertEquals("Status", filterMsg().status());
        assertEquals("Mode", filterMsg().mode());
        assertEquals("Type", filterMsg().type());
        assertEquals("Signature", filterMsg().signature());
    }

    @Test
    void booleanValues() {
        assertEquals("Expressions allowed", filterMsg().expressionsAllowed());
        assertEquals("No expressions allowed", filterMsg().noExpressionsAllowed());
        assertEquals("Not deprecated", filterMsg().notDeprecated());
    }

    @Test
    void shortcutPlaceholder() {
        assertEquals("Filter by name (press /)", filterMsg().shortcutPlaceholder(filterMsg().filterByName()));
    }

    @Test
    void noFilterResults() {
        assertEquals("No results match the filter criteria. Clear all filters and try again.", filterMsg().noFilterResults());
    }
}
