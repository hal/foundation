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

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

import org.junit.jupiter.api.Test;

import static org.jboss.hal.model.observability.MetricMath.MAX_BARS;
import static org.jboss.hal.model.observability.MetricMath.fit;
import static org.jboss.hal.model.observability.MetricMath.latest;
import static org.jboss.hal.model.observability.MetricMath.means;
import static org.jboss.hal.model.observability.MetricMath.merge;
import static org.jboss.hal.model.observability.MetricMath.rates;
import static org.jboss.hal.model.observability.Temporality.CUMULATIVE;
import static org.jboss.hal.model.observability.Temporality.DELTA;
import static org.jboss.hal.model.observability.Temporality.UNDEFINED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MetricMathTest {

    @Test
    void cumulativeRate() {
        assertEquals(List.of(new Reading(3000, 5.0, 0)),
                rates(List.of(new Reading(1000, 10, 0), new Reading(3000, 20, 0)), CUMULATIVE));
    }

    @Test
    void micrometerCountersAreCumulative() {
        assertEquals(List.of(new Reading(2000, 4.0, -1)),
                rates(List.of(new Reading(1000, 10, -1), new Reading(2000, 14, -1)), UNDEFINED));
    }

    @Test
    void cumulativeRateSkipsResets() {
        List<Reading> r = rates(List.of(
                new Reading(1000, 10, 0),
                new Reading(2000, 2, 1500),
                new Reading(3000, 4, 1500),
                new Reading(4000, 1, 1500)), CUMULATIVE);

        assertEquals(List.of(new Reading(3000, 2.0, 1500)), r);
    }

    @Test
    void deltaRateUsesStartTime() {
        assertEquals(List.of(new Reading(4000, 2.0, 1000)), rates(List.of(new Reading(4000, 6, 1000)), DELTA));
    }

    @Test
    void deltaRateWithoutStartTimeIsSkipped() {
        assertEquals(List.of(), rates(List.of(new Reading(4000, 6, -1), new Reading(5000, 6, 5000)), DELTA));
    }

    @Test
    void singleReadingHasNoRate() {
        assertEquals(List.of(), rates(List.of(new Reading(1000, 10, 0)), CUMULATIVE));
        assertEquals(List.of(), rates(List.of(), CUMULATIVE));
    }

    @Test
    void cumulativeMean() {
        assertEquals(List.of(new Reading(2000, 1.5, 0)), means(
                List.of(new Reading(1000, 4, 0), new Reading(2000, 6, 0)),
                List.of(new Reading(1000, 10, 0), new Reading(2000, 13, 0)), CUMULATIVE));
    }

    @Test
    void deltaMean() {
        assertEquals(List.of(new Reading(2000, 2.5, 1000)), means(
                List.of(new Reading(2000, 2, 1000)),
                List.of(new Reading(2000, 5, 1000)), DELTA));
    }

    @Test
    void meanSkipsIntervalsWithoutEvents() {
        assertEquals(List.of(), means(
                List.of(new Reading(1000, 4, 0), new Reading(2000, 4, 0)),
                List.of(new Reading(1000, 10, 0), new Reading(2000, 10, 0)), CUMULATIVE));
    }

    @Test
    void meanSkipsUnmatchedTimes() {
        assertEquals(List.of(), means(
                List.of(new Reading(1000, 4, 0), new Reading(2000, 6, 0)),
                List.of(new Reading(1000, 10, 0), new Reading(2500, 13, 0)), CUMULATIVE));
    }

    @Test
    void mergeSumsCompatibleAndIgnoresIncompatibleLayouts() {
        List<Bucket> a = List.of(new Bucket(null, 0.1, 1), new Bucket(0.1, null, 2));
        List<Bucket> b = List.of(new Bucket(null, 0.1, 3), new Bucket(0.1, null, 4));
        List<Bucket> c = List.of(new Bucket(null, 0.5, 9), new Bucket(0.5, null, 9));

        assertEquals(List.of(new Bucket(null, 0.1, 4), new Bucket(0.1, null, 6)), merge(List.of(a, b, c)));
        assertEquals(List.of(), merge(List.of()));
    }

    @Test
    void fitTrimsAndGroups() {
        List<Bucket> buckets = new ArrayList<>();
        buckets.add(new Bucket(null, 0.0, 0));
        for (int i = 0; i < 28; i++) {
            buckets.add(new Bucket((double) i, (double) i + 1, 1));
        }
        buckets.add(new Bucket(28.0, null, 0));

        List<Bucket> fitted = fit(buckets, MAX_BARS);

        assertTrue(fitted.size() <= MAX_BARS);
        assertEquals(0.0, fitted.get(0).lower());
        assertEquals(28.0, fitted.get(fitted.size() - 1).upper());
        assertEquals(28, fitted.stream().mapToLong(Bucket::count).sum());
    }

    @Test
    void fitKeepsSmallLayouts() {
        List<Bucket> buckets = List.of(new Bucket(null, 0.1, 1), new Bucket(0.1, null, 2));
        assertEquals(buckets, fit(buckets, MAX_BARS));
        assertEquals(List.of(), fit(List.of(new Bucket(null, null, 0)), MAX_BARS));
    }

    @Test
    void latestValue() {
        assertEquals(OptionalDouble.of(2), latest(List.of(new Reading(1, 1, 0), new Reading(2, 2, 0))));
        assertEquals(OptionalDouble.empty(), latest(List.of()));
    }
}
