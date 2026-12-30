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
package org.jboss.hal.op.observability;

import org.junit.jupiter.api.Test;

import static org.jboss.hal.op.observability.ObservabilityMessages.observabilityMsg;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ObservabilityMessagesTest {

    @Test
    void series() {
        assertEquals("1 series", observabilityMsg().series(1));
        assertEquals("6 series", observabilityMsg().series(6));
    }

    @Test
    void ratePerSecond() {
        assertEquals("0.59 threads/s", observabilityMsg().perSecond("0.59", "threads"));
        assertEquals("12 MiB/s", observabilityMsg().perSecond("12", "MiB"));
    }

    @Test
    void pollFailed() {
        assertEquals("Reading metrics failed. The last values are shown.", observabilityMsg().pollFailed());
    }

    @Test
    void spanCount() {
        assertEquals("1 span", observabilityMsg().spanCount(1));
        assertEquals("14 spans", observabilityMsg().spanCount(14));
    }

    @Test
    void tracesPollFailed() {
        assertEquals("Reading traces failed. The last traces are shown.", observabilityMsg().tracesPollFailed());
    }
}
