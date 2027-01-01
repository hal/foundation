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
import java.util.Comparator;
import java.util.List;

import org.jboss.hal.model.observability.Meter;
import org.jboss.hal.model.observability.MetricSample;
import org.jboss.hal.model.observability.Series;

/**
 * The readings of a meter for the data tab of the detail modal: newest first, at most {@value #MAX_ROWS}, so that meters
 * with many series and statistics don't render thousands of rows.
 *
 * @param rows  the rows to show
 * @param total the number of readings of the meter
 */
record DataRows(List<Row> rows, int total) {

    static final int MAX_ROWS = 500;

    /** A reading and the label of its series. */
    record Row(MetricSample sample, String labels) {}

    static DataRows of(Meter meter) {
        return of(meter, MAX_ROWS);
    }

    static DataRows of(Meter meter, int limit) {
        List<Row> all = new ArrayList<>();
        for (Series series : meter.series()) {
            series.samples().forEach(sample -> all.add(new Row(sample, series.label())));
        }
        all.sort(Comparator.comparingLong((Row row) -> row.sample().timestamp()).reversed());
        return new DataRows(List.copyOf(all.subList(0, Math.min(limit, all.size()))), all.size());
    }

    /** Whether some readings are not shown. */
    boolean capped() {
        return rows.size() < total;
    }
}
