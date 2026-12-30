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

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TimeScaleTest {

    private static final double DELTA = 1e-9;

    @Test
    void ticksAtNiceStepsUpToTheDuration() {
        List<TimeScale.Tick> ticks = TimeScale.ticks(100);

        assertArrayEquals(new double[]{0, 20, 40, 60, 80, 100}, millis(ticks), DELTA);
        assertArrayEquals(new double[]{0, 0.2, 0.4, 0.6, 0.8, 1}, positions(ticks), DELTA);
    }

    @Test
    void lastTickMayEndBeforeTheDuration() {
        List<TimeScale.Tick> ticks = TimeScale.ticks(37);

        assertArrayEquals(new double[]{0, 10, 20, 30}, millis(ticks), DELTA);
        assertEquals(30.0 / 37.0, ticks.get(ticks.size() - 1).position(), DELTA);
    }

    @Test
    void usesTheLayoutMinimumForSubMillisecondTraces() {
        List<TimeScale.Tick> ticks = TimeScale.ticks(0.3);

        assertArrayEquals(new double[]{0, 0.2, 0.4, 0.6, 0.8, 1}, millis(ticks), DELTA);
        assertArrayEquals(new double[]{0, 0.2, 0.4, 0.6, 0.8, 1}, positions(ticks), DELTA);
    }

    @Test
    void largeDurations() {
        List<TimeScale.Tick> ticks = TimeScale.ticks(2_500);

        assertArrayEquals(new double[]{0, 500, 1000, 1500, 2000, 2500}, millis(ticks), DELTA);
    }

    @Test
    void invalidDurationFallsBackToTheMinimum() {
        assertEquals(TimeScale.ticks(TimeScale.MIN_TOTAL_MS), TimeScale.ticks(Double.NaN));
        assertEquals(TimeScale.ticks(TimeScale.MIN_TOTAL_MS), TimeScale.ticks(-5));
    }

    private static double[] millis(List<TimeScale.Tick> ticks) {
        return ticks.stream().mapToDouble(TimeScale.Tick::millis).toArray();
    }

    private static double[] positions(List<TimeScale.Tick> ticks) {
        return ticks.stream().mapToDouble(TimeScale.Tick::position).toArray();
    }
}
