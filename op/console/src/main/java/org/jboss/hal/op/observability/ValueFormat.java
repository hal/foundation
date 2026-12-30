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

import org.jboss.elemento.intl.Format;
import org.jboss.hal.model.observability.MetricUnit;

import static org.jboss.elemento.intl.NumberFormat.numberFormat;
import static org.jboss.elemento.intl.NumberFormatOptions.numberFormatOptions;
import static org.jboss.hal.op.observability.ObservabilityMessages.observabilityMsg;
import static org.jboss.hal.ui.Format.duration;
import static org.jboss.hal.ui.Format.humanReadableBytes;

/** Formats metric values for display (browser only: uses the Internationalization API). */
final class ValueFormat {

    private static final String NO_VALUE = "–";
    private static final int MAX_FRACTION_DIGITS = 2;
    private static final int MAX_PERCENT_FRACTION_DIGITS = 1;
    private static final int SMALL_SIGNIFICANT_DIGITS = 3;
    private static final double MINUTE = 60;
    private static final double MILLI = 0.001;
    private static final double MILLIS_PER_SECOND = 1000;
    private static final double MICROS_PER_SECOND = 1_000_000;

    /** Formats a value in its unit, e.g. "78 MB", "12.5 ms", "10%", "17 threads". */
    static String format(double value, MetricUnit unit) {
        if (!Double.isFinite(value)) {
            return NO_VALUE;
        }
        double base = value * unit.factor();
        return switch (unit.category()) {
            case BYTES -> humanReadableBytes(Math.round(base));
            case DURATION -> seconds(base);
            case RATIO -> numberFormat(numberFormatOptions().style(Format.percent)
                    .maximumFractionDigits(MAX_PERCENT_FRACTION_DIGITS)).format(value);
            case COUNT, OTHER -> number(base) + " " + unit.label();
            default -> number(base);
        };
    }

    /** Formats a rate per second, e.g. "12 MB/s", "3 threads/s", or "0.59/s" if the unit is unknown. */
    static String rate(double perSecond, MetricUnit unit) {
        if (!Double.isFinite(perSecond)) {
            return NO_VALUE;
        }
        return switch (unit.category()) {
            case BYTES, DURATION -> format(perSecond, unit) + "/s";
            case COUNT, OTHER -> observabilityMsg().perSecond(number(perSecond * unit.factor()), unit.label());
            // the server sends no unit for Micrometer counts: don't claim "events", they might be bytes
            default -> number(perSecond) + "/s";
        };
    }

    /** Formats a duration in milliseconds, e.g. "850 µs", "12.5 ms", "1.2 s". */
    static String millis(double millis) {
        if (!Double.isFinite(millis)) {
            return NO_VALUE;
        }
        return seconds(millis / MILLIS_PER_SECOND);
    }

    /** Up to two fraction digits; values below one keep three significant digits instead of rounding to 0. */
    static String number(double value) {
        if (value != 0 && Math.abs(value) < 1) {
            return numberFormat(numberFormatOptions().maximumSignificantDigits(SMALL_SIGNIFICANT_DIGITS)).format(value);
        }
        return numberFormat(numberFormatOptions().maximumFractionDigits(MAX_FRACTION_DIGITS)).format(value);
    }

    private static String seconds(double seconds) {
        double abs = Math.abs(seconds);
        if (abs >= MINUTE) {
            return duration(Math.round(seconds * MILLIS_PER_SECOND));
        } else if (abs >= 1 || abs == 0) {
            return number(seconds) + " s";
        } else if (abs >= MILLI) {
            return number(seconds * MILLIS_PER_SECOND) + " ms";
        }
        return number(seconds * MICROS_PER_SECOND) + " µs";
    }

    private ValueFormat() {
    }
}
