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

import org.jboss.hal.model.observability.MetricUnit;
import org.jboss.hal.op.observability.ValueFormat.Parts;
import org.jboss.hal.op.observability.ValueFormat.Primitives;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ValueFormatTest {

    private static final String NBSP = "\u00A0";

    /** Stands in for the Intl API, which is not available on the JVM. */
    private static final Primitives FAKE = new Primitives() {
        @Override
        public String number(double value) {
            return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
        }

        @Override
        public String compactNumber(double value) {
            double rounded = Math.round(value * 10) / 10.0;
            return rounded == Math.rint(rounded) ? String.valueOf((long) rounded) : String.valueOf(rounded);
        }

        @Override
        public String bytes(long bytes) {
            return bytes <= 0 ? "0" : Math.round(bytes / 1024.0) + NBSP + "kB";
        }

        @Override
        public String percent(double ratio) {
            return Math.round(ratio * 100) + "%";
        }

        @Override
        public String duration(long millis) {
            return "1 minute, 16 seconds";
        }
    };

    @Test
    void bytesSplitAtTheSpace() {
        assertParts("2", "kB", "2" + NBSP + "kB", ValueFormat.parts(1536, MetricUnit.of("bytes"), FAKE));
    }

    @Test
    void zeroBytesHaveNoUnit() {
        assertParts("0", "", "0", ValueFormat.parts(0, MetricUnit.of("By"), FAKE));
    }

    @Test
    void durations() {
        assertParts("12.5", "ms", "12.5 ms", ValueFormat.parts(12.5, MetricUnit.of("ms"), FAKE));
        assertParts("850", "µs", "850 µs", ValueFormat.parts(0.85, MetricUnit.of("ms"), FAKE));
        assertParts("2", "s", "2 s", ValueFormat.parts(2, MetricUnit.of("seconds"), FAKE));
        assertParts("0", "s", "0 s", ValueFormat.parts(0, MetricUnit.of("s"), FAKE));
    }

    @Test
    void openTelemetryCountNounsArePlural() {
        assertParts("73", "threads", "73 threads", ValueFormat.parts(73, MetricUnit.of("{thread}"), FAKE));
        assertParts("1", "thread", "1 thread", ValueFormat.parts(1, MetricUnit.of("{thread}"), FAKE));
        assertParts("3", "threads", "3 threads", ValueFormat.parts(3, MetricUnit.of("threads"), FAKE));
        assertParts("0.59", "threads/s", "0.59 threads/s", ValueFormat.rateParts(0.59, MetricUnit.of("{thread}"), FAKE));
    }

    @Test
    void longDurationsAreCompactInParts() {
        assertParts("12.5", "min", "12.5 min", ValueFormat.parts(750, MetricUnit.of("s"), FAKE));
        assertParts("2", "h", "2 h", ValueFormat.parts(7200, MetricUnit.of("seconds"), FAKE));
        assertParts("1.5", "d", "1.5 d", ValueFormat.parts(129_600_000, MetricUnit.of("ms"), FAKE));
    }

    @Test
    void longDurationsRoundToOneFractionDigit() {
        // 775 / 60 = 12.91666...: the compact form keeps at most one fraction digit, not two
        assertParts("12.9", "min", "12.9 min", ValueFormat.parts(775, MetricUnit.of("s"), FAKE));
    }

    @Test
    void longDurationsAreWordsWhenJoined() {
        assertParts("1 minute, 16 seconds", "", "1 minute, 16 seconds",
                ValueFormat.parts(76, MetricUnit.of("s"), FAKE, false));
    }

    @Test
    void ratioIsOnePart() {
        assertParts("10%", "", "10%", ValueFormat.parts(0.1, MetricUnit.ratio(), FAKE));
    }

    @Test
    void unitless() {
        assertParts("-1", "", "-1", ValueFormat.parts(-1, MetricUnit.of(null), FAKE));
        assertParts("0", "", "0", ValueFormat.parts(0, MetricUnit.of("1"), FAKE));
    }

    @Test
    void countWithLabel() {
        assertParts("0", "requests", "0 requests", ValueFormat.parts(0, MetricUnit.of("{requests}"), FAKE));
        assertParts("17", "threads", "17 threads", ValueFormat.parts(17, MetricUnit.of("threads"), FAKE));
        assertParts("3", "%", "3 %", ValueFormat.parts(3, MetricUnit.of("%"), FAKE));
    }

    @Test
    void noValue() {
        assertParts("–", "", "–", ValueFormat.parts(Double.NaN, MetricUnit.of("bytes"), FAKE));
        assertParts("–", "", "–", ValueFormat.rateParts(Double.NaN, MetricUnit.of("threads"), FAKE));
    }

    @Test
    void rates() {
        assertParts("2", "kB/s", "2" + NBSP + "kB/s", ValueFormat.rateParts(1536, MetricUnit.of("bytes"), FAKE));
        assertParts("0", "/s", "0/s", ValueFormat.rateParts(0, MetricUnit.of("bytes"), FAKE));
        assertParts("12.5", "ms/s", "12.5 ms/s", ValueFormat.rateParts(12.5, MetricUnit.of("ms"), FAKE));
        assertParts("0.59", "threads/s", "0.59 threads/s", ValueFormat.rateParts(0.59, MetricUnit.of("threads"), FAKE));
        assertParts("0.59", "/s", "0.59/s", ValueFormat.rateParts(0.59, MetricUnit.of(null), FAKE));
        assertParts("1.5", "min/s", "1.5 min/s", ValueFormat.rateParts(90, MetricUnit.of("s"), FAKE));
        assertParts("1 minute, 16 seconds", "/s", "1 minute, 16 seconds/s",
                ValueFormat.rateParts(76, MetricUnit.of("s"), FAKE, false));
    }

    private static void assertParts(String number, String unit, String joined, Parts parts) {
        assertEquals(number, parts.number());
        assertEquals(unit, parts.unit());
        assertEquals(joined, parts.joined());
    }
}
