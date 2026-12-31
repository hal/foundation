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
import static org.jboss.hal.ui.Format.humanReadableBytes;

/** Formats metric values for display (browser only: uses the Internationalization API). */
final class ValueFormat {

    private static final String NO_VALUE = "–";
    private static final String SPACE = " ";
    private static final String PER_SECOND = "/s";
    private static final String SPACES = " \u00A0\u202F";
    private static final int MAX_FRACTION_DIGITS = 2;
    private static final int MAX_COMPACT_FRACTION_DIGITS = 1;
    private static final int MAX_PERCENT_FRACTION_DIGITS = 1;
    private static final int SMALL_SIGNIFICANT_DIGITS = 3;
    private static final double MINUTE = 60;
    private static final double HOUR = 3600;
    private static final double DAY = 86_400;
    private static final double MILLI = 0.001;
    private static final double MILLIS_PER_SECOND = 1000;
    private static final double MICROS_PER_SECOND = 1_000_000;
    private static final Primitives INTL = new IntlPrimitives();

    /**
     * A formatted value split into the number and its unit, e.g. "78" and "MB", so that both can be shown separately.
     *
     * @param number    the formatted number (or the no-value text), never empty
     * @param separator the text between number and unit in the combined form
     * @param unit      the unit or empty; a rate of a value without unit has just "/s", joined without separator
     */
    record Parts(String number, String separator, String unit) {

        static Parts of(String number) {
            return new Parts(number, "", "");
        }

        static Parts of(String number, String unit) {
            return new Parts(number, SPACE, unit);
        }

        /** The number and unit as one text, e.g. "78 MB", "0.59/s", "–". */
        String joined() {
            if (unit.isEmpty()) {
                return number;
            }
            return unit.startsWith(PER_SECOND) ? number + unit : number + separator + unit;
        }

        private Parts perSecond() {
            return new Parts(number, separator, unit + PER_SECOND);
        }
    }

    /** The formatting primitives backed by the Internationalization API (an interface to test without a browser). */
    interface Primitives {

        /** Up to two fraction digits; values below one keep three significant digits instead of rounding to 0. */
        String number(double value);

        /** Up to one fraction digit, used for the compact minute/hour/day form of a duration, e.g. "12.9". */
        String compactNumber(double value);

        /** Bytes in a human-readable unit, e.g. "78 MB". */
        String bytes(long bytes);

        /** A ratio between 0 and 1 as percentage, e.g. "10%". */
        String percent(double ratio);

        /** A duration of one minute or longer, e.g. "1 minute, 16 seconds". */
        String duration(long millis);
    }

    // ------------------------------------------------------ joined

    /** Formats a value in its unit, e.g. "78 MB", "12.5 ms", "10%", "17 threads". */
    static String format(double value, MetricUnit unit) {
        return parts(value, unit, INTL, false).joined();
    }

    /** Formats a rate per second, e.g. "12 MB/s", "3 threads/s", or "0.59/s" if the unit is unknown. */
    static String rate(double perSecond, MetricUnit unit) {
        return rateParts(perSecond, unit, INTL, false).joined();
    }

    /** Formats a duration in milliseconds, e.g. "850 µs", "12.5 ms", "1.2 s". */
    static String millis(double millis) {
        if (!Double.isFinite(millis)) {
            return NO_VALUE;
        }
        return seconds(millis / MILLIS_PER_SECOND, INTL, false).joined();
    }

    /** Up to two fraction digits; values below one keep three significant digits instead of rounding to 0. */
    static String number(double value) {
        return INTL.number(value);
    }

    // ------------------------------------------------------ parts

    /**
     * Like {@link #format(double, MetricUnit)}, but number and unit separately. Durations of one minute or longer are
     * compact, e.g. "12.9" and "min" instead of "12 minutes, 55 seconds".
     */
    static Parts parts(double value, MetricUnit unit) {
        return parts(value, unit, INTL);
    }

    /** Like {@link #rate(double, MetricUnit)}, but number and unit separately, with compact durations. */
    static Parts rateParts(double perSecond, MetricUnit unit) {
        return rateParts(perSecond, unit, INTL);
    }

    static Parts parts(double value, MetricUnit unit, Primitives primitives) {
        return parts(value, unit, primitives, true);
    }

    static Parts rateParts(double perSecond, MetricUnit unit, Primitives primitives) {
        return rateParts(perSecond, unit, primitives, true);
    }

    static Parts parts(double value, MetricUnit unit, Primitives primitives, boolean compact) {
        if (!Double.isFinite(value)) {
            return Parts.of(NO_VALUE);
        }
        double base = value * unit.factor();
        return switch (unit.category()) {
            case BYTES -> split(primitives.bytes(Math.round(base)));
            case DURATION -> seconds(base, primitives, compact);
            case RATIO -> Parts.of(primitives.percent(value));
            case COUNT, OTHER -> Parts.of(primitives.number(base), unit.label(base));
            default -> Parts.of(primitives.number(base));
        };
    }

    static Parts rateParts(double perSecond, MetricUnit unit, Primitives primitives, boolean compact) {
        if (!Double.isFinite(perSecond)) {
            return Parts.of(NO_VALUE);
        }
        return switch (unit.category()) {
            case BYTES, DURATION -> parts(perSecond, unit, primitives, compact).perSecond();
            case COUNT, OTHER -> Parts.of(primitives.number(perSecond * unit.factor()),
                    observabilityMsg().perSecondUnit(unit.label(perSecond * unit.factor())));
            // the server sends no unit for Micrometer counts: don't claim "events", they might be bytes
            default -> Parts.of(primitives.number(perSecond)).perSecond();
        };
    }

    // ------------------------------------------------------ internal

    private static Parts seconds(double seconds, Primitives primitives, boolean compact) {
        double abs = Math.abs(seconds);
        if (abs >= MINUTE) {
            return compact
                    ? largestUnit(seconds, primitives)
                    : Parts.of(primitives.duration(Math.round(seconds * MILLIS_PER_SECOND)));
        } else if (abs >= 1 || abs == 0) {
            return Parts.of(primitives.number(seconds), "s");
        } else if (abs >= MILLI) {
            return Parts.of(primitives.number(seconds * MILLIS_PER_SECOND), "ms");
        }
        return Parts.of(primitives.number(seconds * MICROS_PER_SECOND), "µs");
    }

    /** A duration of one minute or longer in its largest unit (min, h, d), e.g. "12.9 min". */
    private static Parts largestUnit(double seconds, Primitives primitives) {
        double abs = Math.abs(seconds);
        if (abs >= DAY) {
            return Parts.of(primitives.compactNumber(seconds / DAY), "d");
        } else if (abs >= HOUR) {
            return Parts.of(primitives.compactNumber(seconds / HOUR), "h");
        }
        return Parts.of(primitives.compactNumber(seconds / MINUTE), "min");
    }

    /** Splits a localized "<number> <unit>" text at its last (non-breaking) space. */
    private static Parts split(String formatted) {
        for (int i = formatted.length() - 1; i > 0; i--) {
            char c = formatted.charAt(i);
            if (SPACES.indexOf(c) >= 0) {
                return new Parts(formatted.substring(0, i), String.valueOf(c), formatted.substring(i + 1));
            }
        }
        return Parts.of(formatted);
    }

    private ValueFormat() {
    }

    private static final class IntlPrimitives implements Primitives {

        @Override
        public String number(double value) {
            if (value != 0 && Math.abs(value) < 1) {
                return numberFormat(numberFormatOptions().maximumSignificantDigits(SMALL_SIGNIFICANT_DIGITS))
                        .format(value);
            }
            return numberFormat(numberFormatOptions().maximumFractionDigits(MAX_FRACTION_DIGITS)).format(value);
        }

        @Override
        public String compactNumber(double value) {
            return numberFormat(numberFormatOptions().maximumFractionDigits(MAX_COMPACT_FRACTION_DIGITS)).format(value);
        }

        @Override
        public String bytes(long bytes) {
            return humanReadableBytes(bytes);
        }

        @Override
        public String percent(double ratio) {
            return numberFormat(numberFormatOptions().style(Format.percent)
                    .maximumFractionDigits(MAX_PERCENT_FRACTION_DIGITS)).format(ratio);
        }

        @Override
        public String duration(long millis) {
            return org.jboss.hal.ui.Format.duration(millis);
        }
    }
}
