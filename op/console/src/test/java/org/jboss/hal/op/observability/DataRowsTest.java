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

import org.jboss.hal.model.observability.Meter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DataRowsTest {

    @Test
    void newestReadingsFirst() {
        // 3 series with 2 readings each
        DataRows rows = DataRows.of(TelemetryFixtures.jvmThreadsStates());

        assertEquals(6, rows.rows().size());
        assertEquals(6, rows.total());
        assertFalse(rows.capped());
        assertTrue(rows.rows().get(0).sample().timestamp() >= rows.rows().get(5).sample().timestamp());
    }

    @Test
    void capKeepsTheNewestReadings() {
        Meter meter = TelemetryFixtures.jvmThreadsStates();
        long newest = meter.series().get(0).samples().stream().mapToLong(sample -> sample.timestamp()).max().orElseThrow();

        DataRows rows = DataRows.of(meter, 3);

        assertEquals(3, rows.rows().size());
        assertEquals(6, rows.total());
        assertTrue(rows.capped());
        assertTrue(rows.rows().stream().allMatch(row -> row.sample().timestamp() == newest));
    }
}
