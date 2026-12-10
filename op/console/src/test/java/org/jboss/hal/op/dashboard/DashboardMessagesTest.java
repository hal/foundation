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
package org.jboss.hal.op.dashboard;

import org.junit.jupiter.api.Test;

import static org.jboss.hal.op.dashboard.DashboardMessages.dashboardMsg;
import static org.junit.jupiter.api.Assertions.assertEquals;

class DashboardMessagesTest {

    @Test
    void deployments() {
        assertEquals("1 Deployment", dashboardMsg().deployments(1));
        assertEquals("3 Deployments", dashboardMsg().deployments(3));
    }

    @Test
    void errorsAndWarnings() {
        assertEquals("1 error", dashboardMsg().errors(1));
        assertEquals("2 errors", dashboardMsg().errors(2));
        assertEquals("1 warning", dashboardMsg().warnings(1));
        assertEquals("5 warnings", dashboardMsg().warnings(5));
    }

    @Test
    void thresholds() {
        assertEquals("Warning at 75%", dashboardMsg().warningThreshold(0.75));
        assertEquals("Danger at 90%", dashboardMsg().dangerThreshold(0.9));
    }

    @Test
    void consoleVersionDescriptionKeepsApostrophes() {
        assertEquals("The version of the console you're currently using. If not available, the version defaults to '0.0.0'.",
                dashboardMsg().consoleVersionDescription());
    }

    @Test
    void chartLabels() {
        assertEquals("Memory usage: 42%", dashboardMsg().chartLabel("Memory usage", "42%"));
        assertEquals("Threads: 34", dashboardMsg().chartNumber("Threads", 34));
    }

    @Test
    void memory() {
        assertEquals("Heap memory: 0", dashboardMsg().heapMemory("0"));
        assertEquals("Memory: 120 MB", dashboardMsg().memory("120 MB"));
        assertEquals("of 4 GB", dashboardMsg().ofMax("4 GB"));
    }

    @Test
    void logFileNotFound() {
        assertEquals("The log file <code>server.log</code> was not found!",
                dashboardMsg().logFileNotFound("server.log").asString());
    }
}
