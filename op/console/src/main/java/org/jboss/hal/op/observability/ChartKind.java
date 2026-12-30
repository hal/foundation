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
import org.jboss.hal.model.observability.Series;

/** How a meter is charted. */
enum ChartKind {

    /** Current values as lines. */
    GAUGE,
    /** Rate per second. */
    COUNTER,
    /** Mean, maximum and percentiles of a timer or distribution summary. */
    DISTRIBUTION,
    /** Bars of the latest bucket counts. */
    HISTOGRAM;

    static ChartKind of(Meter meter) {
        if (hasBoundedBuckets(meter)) {
            return HISTOGRAM;
        }
        return switch (meter.type()) {
            case COUNTER -> COUNTER;
            case TIMER, DISTRIBUTION_SUMMARY -> DISTRIBUTION;
            default -> GAUGE;
        };
    }

    private static boolean hasBoundedBuckets(Meter meter) {
        for (Series series : meter.series()) {
            if (series.latestBuckets().stream().anyMatch(bucket -> bucket.lower() != null || bucket.upper() != null)) {
                return true;
            }
        }
        return false;
    }
}
