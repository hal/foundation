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

import java.util.ArrayList;
import java.util.List;

/** The ticks of the time scale in the trace waterfall: steps of 1, 2 or 5 × 10ⁿ ms from 0 up to the trace duration. */
final class TimeScale {

    /** The same minimum width as the layout in {@code Trace}, so that the ticks line up with the bars. */
    static final double MIN_TOTAL_MS = 1.0;

    private static final int TARGET_INTERVALS = 5;
    private static final double TWO = 2;
    private static final double FIVE = 5;
    private static final double TEN = 10;
    private static final double EPSILON = 1e-9;

    /** A tick value in ms and its position as a fraction of the trace's layout width, in {@code [0, 1]}. */
    record Tick(double millis, double position) {}

    static List<Tick> ticks(double duration) {
        double total = Double.isFinite(duration) ? Math.max(duration, MIN_TOTAL_MS) : MIN_TOTAL_MS;
        double step = niceStep(total / TARGET_INTERVALS);
        List<Tick> ticks = new ArrayList<>();
        for (int i = 0; i * step <= total * (1 + EPSILON); i++) {
            double millis = i * step;
            ticks.add(new Tick(millis, Math.min(1, millis / total)));
        }
        return List.copyOf(ticks);
    }

    private static double niceStep(double raw) {
        double magnitude = Math.pow(TEN, Math.floor(Math.log10(raw)));
        double fraction = raw / magnitude;
        double nice;
        if (fraction <= 1 + EPSILON) {
            nice = 1;
        } else if (fraction <= TWO + EPSILON) {
            nice = TWO;
        } else if (fraction <= FIVE + EPSILON) {
            nice = FIVE;
        } else {
            nice = TEN;
        }
        return nice * magnitude;
    }

    private TimeScale() {
    }
}
