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
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Groups the samples of a {@code read-telemetry} reply into {@link Meter}s. */
public final class Meters {

    private static final Set<String> AMOUNT_STATISTICS = Set.of("value", "sum", "total", "max");
    private static final Comparator<Meter> ORDER = Comparator.comparing(Meter::name, String.CASE_INSENSITIVE_ORDER)
            .thenComparing(Meter::source)
            .thenComparing(Meter::name)
            .thenComparing(Meter::key);

    /**
     * Groups the samples into meters sorted by name (case-insensitive), then source. Samples without a finite value are
     * skipped; meters without any remaining sample are omitted.
     */
    public static List<Meter> of(List<MetricSample> samples) {
        Map<Identity, Group> groups = new HashMap<>();
        for (MetricSample sample : samples) {
            if (sample.hasValue()) {
                Identity identity = new Identity(sample.name(), sample.source(), sample.meterType(),
                        sample.temporality());
                groups.computeIfAbsent(identity, __ -> new Group()).add(sample);
            }
        }
        List<Meter> meters = new ArrayList<>(groups.size());
        groups.forEach((identity, group) -> meters.add(group.build(identity)));
        meters.sort(ORDER);
        return List.copyOf(meters);
    }

    private Meters() {
    }

    private record Identity(String name, MetricSource source, MeterType type, Temporality temporality) {}

    private static final class Group {

        private final Map<Map<String, String>, Series.Builder> series = new LinkedHashMap<>();
        private String unit;

        void add(MetricSample sample) {
            series.computeIfAbsent(sample.attributes(), Series.Builder::new).add(sample);
            if (unit == null && AMOUNT_STATISTICS.contains(sample.statistic()) && !sample.unit().isEmpty()) {
                unit = sample.unit();
            }
        }

        Meter build(Identity identity) {
            List<Series> built = new ArrayList<>(series.size());
            series.values().forEach(builder -> built.add(builder.build()));
            built.sort(Comparator.comparing(Series::label));
            return new Meter(identity.name(), identity.source(), identity.type(), identity.temporality(),
                    MetricUnit.of(unit), built);
        }
    }
}
