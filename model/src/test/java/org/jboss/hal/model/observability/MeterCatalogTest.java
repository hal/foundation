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

import java.util.List;
import java.util.OptionalDouble;

import org.junit.jupiter.api.Test;

import static org.jboss.hal.model.observability.Samples.sample;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MeterCatalogTest {

    @Test
    void liveMetersBecomeCards() {
        MeterCatalog.Curated curated = MeterCatalog.curate(meters(
                gauge("jvm.threads.live", 79),
                gauge("undertow.request.count", 0)));

        assertEquals(List.of("jvm.threads.live", "undertow.request.count"), names(curated.cards()));
        assertEquals(List.of(), curated.statics());
    }

    @Test
    void hidesLegacyNameWhenStandardNameIsPresent() {
        MeterCatalog.Curated curated = MeterCatalog.curate(meters(
                gauge("thread_count", 79),
                gauge("jvm.threads.live", 79)));

        assertEquals(List.of("jvm.threads.live"), names(curated.cards()));
    }

    @Test
    void keepsLegacyNameWhenStandardNameIsMissing() {
        MeterCatalog.Curated curated = MeterCatalog.curate(meters(gauge("thread_count", 79)));

        assertEquals(List.of("thread_count"), names(curated.cards()));
    }

    @Test
    void standardNameOfAnotherSourceDoesNotHideLegacyName() {
        MeterCatalog.Curated curated = MeterCatalog.curate(Meters.of(List.of(
                sample("thread_count", "micrometer", "GAUGE", "value", 1000, 79),
                sample("jvm.threads.live", "opentelemetry", "GAUGE", "value", 1000, 79))));

        assertEquals(List.of("jvm.threads.live", "thread_count"), names(curated.cards()));
    }

    @Test
    void hidesSdkInternalMeters() {
        MeterCatalog.Curated curated = MeterCatalog.curate(meters(
                gauge("otel.sdk.metric_reader.collection.duration", 1),
                gauge("jvm.threads.live", 79)));

        assertEquals(List.of("jvm.threads.live"), names(curated.cards()));
    }

    @Test
    void fixedMetersBecomeStaticValues() {
        MeterCatalog.Curated curated = MeterCatalog.curate(meters(
                gauge("system.cpu.count", 10),
                gauge("memory_max_heap", 536_870_912),
                gauge("jvm.threads.live", 79)));

        assertEquals(List.of("jvm.threads.live"), names(curated.cards()));
        assertEquals(List.of("memory_max_heap", "system.cpu.count"), names(curated.statics()));
    }

    @Test
    void sessionLimitIsAStaticValue() {
        MeterCatalog.Curated curated = MeterCatalog.curate(meters(gauge("undertow.max.active.sessions", -1)));

        assertEquals(List.of(), curated.cards());
        assertEquals(List.of("undertow.max.active.sessions"), names(curated.statics()));
        assertTrue(MeterCatalog.isStatic("undertow.max.active.sessions"));
    }

    @Test
    void duplicateStaticMeterIsHidden() {
        MeterCatalog.Curated curated = MeterCatalog.curate(meters(
                gauge("cpu_available_processors", 10),
                gauge("system.cpu.count", 10)));

        assertEquals(List.of(), curated.cards());
        assertEquals(List.of("system.cpu.count"), names(curated.statics()));
    }

    @Test
    void totalIsTheLatestValue() {
        Meter meter = Meters.of(List.of(
                sample("system.cpu.count", "micrometer", "GAUGE", "value", 1000, 8),
                sample("system.cpu.count", "micrometer", "GAUGE", "value", 2000, 10))).get(0);

        assertEquals(OptionalDouble.of(10), MeterCatalog.total(meter));
    }

    @Test
    void totalSumsTheLatestValuesOfAllSeries() {
        Meter meter = Meters.of(List.of(
                sample("jvm.memory.limit", "opentelemetry", "GAUGE", "value", 1000, 100, "pool", "a"),
                sample("jvm.memory.limit", "opentelemetry", "GAUGE", "value", 1000, 50, "pool", "b"))).get(0);

        assertEquals(OptionalDouble.of(150), MeterCatalog.total(meter));
    }

    @Test
    void negativeValueMeansUnlimited() {
        Meter single = Meters.of(List.of(
                sample("memory_max_nonheap", "micrometer", "GAUGE", "value", 1000, -1))).get(0);
        Meter multi = Meters.of(List.of(
                sample("jvm.memory.max", "micrometer", "GAUGE", "value", 1000, 512, "id", "Old Gen"),
                sample("jvm.memory.max", "micrometer", "GAUGE", "value", 1000, -1, "id", "Metaspace"))).get(0);

        assertEquals(OptionalDouble.of(Double.POSITIVE_INFINITY), MeterCatalog.total(single));
        assertEquals(OptionalDouble.of(Double.POSITIVE_INFINITY), MeterCatalog.total(multi));
    }

    @Test
    void totalIsEmptyWithoutValueReadings() {
        Meter meter = Meters.of(List.of(sample("c", "micrometer", "COUNTER", "count", 1000, 3))).get(0);

        assertTrue(MeterCatalog.total(meter).isEmpty());
    }

    // ------------------------------------------------------ helper

    private static Samples.TestSample gauge(String name, double value) {
        return sample(name, "micrometer", "GAUGE", "value", 1000, value);
    }

    private static List<Meter> meters(Samples.TestSample... samples) {
        return Meters.of(List.of(samples));
    }

    private static List<String> names(List<Meter> meters) {
        return meters.stream().map(Meter::name).toList();
    }
}
