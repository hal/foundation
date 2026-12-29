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

/**
 * A meter: all series of one instrument, identified by name, source, meter type and temporality. Immutable.
 */
public final class Meter {

    private final String name;
    private final MetricSource source;
    private final MeterType type;
    private final Temporality temporality;
    private final MetricUnit unit;
    private final List<Series> series;
    private final String key;

    Meter(String name, MetricSource source, MeterType type, Temporality temporality, MetricUnit unit,
            List<Series> series) {
        this.name = name;
        this.source = source;
        this.type = type;
        this.temporality = temporality;
        this.unit = unit;
        this.series = List.copyOf(series);
        this.key = name + "|" + source.id() + "|" + type.name() + "|" + temporality.name();
    }

    /** A stable identifier: {@code name|source|type|temporality}. */
    public String key() {
        return key;
    }

    public String name() {
        return name;
    }

    public MetricSource source() {
        return source;
    }

    public MeterType type() {
        return type;
    }

    public Temporality temporality() {
        return temporality;
    }

    /** The unit of the measured amount (statistic {@code value}, {@code sum}, {@code total} or {@code max}). */
    public MetricUnit unit() {
        return unit;
    }

    /** The series sorted by {@link Series#label()}. */
    public List<Series> series() {
        return series;
    }

    @Override
    public String toString() {
        return "Meter(" + key + ", " + series.size() + " series)";
    }
}
