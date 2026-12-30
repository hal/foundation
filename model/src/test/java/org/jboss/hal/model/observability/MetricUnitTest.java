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
package org.jboss.hal.model.observability;

import org.junit.jupiter.api.Test;

import static org.jboss.hal.model.observability.MetricUnit.Category.BYTES;
import static org.jboss.hal.model.observability.MetricUnit.Category.COUNT;
import static org.jboss.hal.model.observability.MetricUnit.Category.DURATION;
import static org.jboss.hal.model.observability.MetricUnit.Category.OTHER;
import static org.jboss.hal.model.observability.MetricUnit.Category.RATIO;
import static org.jboss.hal.model.observability.MetricUnit.Category.UNITLESS;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MetricUnitTest {

    @Test
    void normalisesNotations() {
        assertEquals(BYTES, MetricUnit.of("bytes").category());
        assertEquals(BYTES, MetricUnit.of("By").category());
        assertEquals(DURATION, MetricUnit.of("seconds").category());
        assertEquals(DURATION, MetricUnit.of("s").category());
        assertEquals(1.0, MetricUnit.of("s").factor());
        assertEquals(0.001, MetricUnit.of("ms").factor());
        assertEquals(0.000001, MetricUnit.of("us").factor());
        assertEquals(1e-9, MetricUnit.of("nanoseconds").factor());
        assertEquals(new MetricUnit(COUNT, "thread", 1), MetricUnit.of("{thread}"));
        assertEquals(new MetricUnit(COUNT, "threads", 1), MetricUnit.of("threads"));
        assertEquals(new MetricUnit(UNITLESS, "1", 1), MetricUnit.of("1"));
        assertEquals(new MetricUnit(UNITLESS, "", 1), MetricUnit.of(""));
        assertEquals(UNITLESS, MetricUnit.of(null).category());
        assertEquals(new MetricUnit(OTHER, "requests/min", 1), MetricUnit.of("requests/min"));
    }

    @Test
    void ratio() {
        assertEquals(RATIO, MetricUnit.ratio().category());
    }
}
