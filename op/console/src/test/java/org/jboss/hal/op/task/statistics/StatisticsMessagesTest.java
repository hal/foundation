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
package org.jboss.hal.op.task.statistics;

import org.junit.jupiter.api.Test;

import static org.jboss.hal.op.task.statistics.StatisticsMessages.statisticsMsg;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatisticsMessagesTest {

    @Test
    void expressionsDescription() {
        assertTrue(statisticsMsg().expressionsDescription("statistics-enabled").asString()
                .startsWith("Expressions found in the <code>statistics-enabled</code> attributes."));
    }

    @Test
    void resourcesDescriptionUsesAttributeTwice() {
        String html = statisticsMsg().resourcesDescription("statistics-enabled").asString();
        assertTrue(html.indexOf("<code>statistics-enabled</code>") != html.lastIndexOf("<code>statistics-enabled</code>"));
    }

    @Test
    void selection() {
        assertEquals("Select filtered (3)", statisticsMsg().selectFiltered(3));
        assertEquals("Select all (10)", statisticsMsg().selectAll(10));
        assertEquals("2 selected", statisticsMsg().selected(2));
    }

    @Test
    void resourcesUpdated() {
        assertEquals("5 resources updated", statisticsMsg().resourcesUpdatedTitle(5));
        assertEquals("5 resources have been successfully updated.", statisticsMsg().resourcesUpdated(5));
        assertEquals("3 / 5 resources updated", statisticsMsg().resourcesPartiallyUpdatedTitle(3, 5));
        assertEquals("3 resources have been updated. "
                        + "2 resources have not been updated because they do not support expressions.",
                statisticsMsg().resourcesPartiallyUpdated(3, 2));
        assertEquals("An error occurred while updating 4 resources.", statisticsMsg().updateFailed(4));
    }

    @Test
    void enterValidExpression() {
        assertEquals("Please enter a valid expression as <code>${expression:default}</code>.",
                statisticsMsg().enterValidExpression("${expression:default}").asString());
    }
}
