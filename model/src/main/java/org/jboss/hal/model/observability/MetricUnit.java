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

import java.util.Map;
import java.util.Set;

/**
 * A normalised unit. The server reports units in mixed notations ({@code bytes}/{@code By}, {@code seconds}/{@code s},
 * {@code threads}/{@code {thread}}, {@code 1}, ...). This record maps them onto a few categories. Turning a value into
 * display text is up to the UI.
 *
 * @param category the category of the unit
 * @param label    the count noun for {@link Category#COUNT} (see {@link #label(double)}), the verbatim unit for
 *                 {@link Category#OTHER}, {@value #DIMENSIONLESS} for the dimensionless unit, empty otherwise
 * @param factor   the factor to convert a value into the base unit of its category (bytes, seconds), 1 otherwise
 */
public record MetricUnit(Category category, String label, double factor) {

    /** Categories of units. */
    public enum Category {
        BYTES, DURATION, RATIO, COUNT, UNITLESS, OTHER
    }

    /** The dimensionless unit of OpenTelemetry, used for ratios like {@code jvm.cpu.recent_utilization}. */
    public static final String DIMENSIONLESS = "1";
    private static final Set<String> BYTES_UNITS = Set.of("bytes", "By");
    private static final Map<String, Double> DURATION_FACTORS = Map.ofEntries(
            Map.entry("s", 1.0), Map.entry("seconds", 1.0),
            Map.entry("ms", 0.001), Map.entry("milliseconds", 0.001),
            Map.entry("us", 0.000001), Map.entry("µs", 0.000001), Map.entry("microseconds", 0.000001),
            Map.entry("ns", 1e-9), Map.entry("nanoseconds", 1e-9));
    /** Micrometer count nouns, plural already. */
    private static final Set<String> COUNT_NOUNS = Set.of("threads", "classes", "buffers");
    private static final String VOWELS = "aeiou";
    private static final MetricUnit RATIO_UNIT = new MetricUnit(Category.RATIO, "", 1);

    /**
     * Normalises a unit as reported by the server. {@code null}, empty and dimensionless ({@value #DIMENSIONLESS}) units
     * are {@link Category#UNITLESS}; whether a dimensionless value is a ratio is up to the UI.
     */
    public static MetricUnit of(String raw) {
        if (raw == null || raw.isEmpty()) {
            return new MetricUnit(Category.UNITLESS, "", 1);
        }
        if (DIMENSIONLESS.equals(raw)) {
            return new MetricUnit(Category.UNITLESS, DIMENSIONLESS, 1);
        }
        if (BYTES_UNITS.contains(raw)) {
            return new MetricUnit(Category.BYTES, "", 1);
        }
        Double factor = DURATION_FACTORS.get(raw);
        if (factor != null) {
            return new MetricUnit(Category.DURATION, "", factor);
        }
        if (raw.length() > 2 && raw.startsWith("{") && raw.endsWith("}")) {
            return new MetricUnit(Category.COUNT, raw.substring(1, raw.length() - 1), 1);
        }
        if (COUNT_NOUNS.contains(raw)) {
            return new MetricUnit(Category.COUNT, raw, 1);
        }
        return new MetricUnit(Category.OTHER, raw, 1);
    }

    /** A ratio between 0 and 1, displayed as percentage. */
    public static MetricUnit ratio() {
        return RATIO_UNIT;
    }

    /**
     * The label for a value. OpenTelemetry count nouns ({@code {thread}}) are singular and get an English plural for
     * values other than 1 ("73 threads", "1 thread"); model terms are not translated. All other labels are returned as
     * is, including the Micrometer count nouns, which are plural already.
     */
    public String label(double value) {
        if (category != Category.COUNT || COUNT_NOUNS.contains(label) || value == 1) {
            return label;
        }
        return plural(label);
    }

    /**
     * A simple English plural: "class" → "classes", "entry" → "entries", "thread" → "threads". Other nouns ending in
     * "s" are taken as plural already: not every instrumentation follows the convention of singular nouns.
     */
    private static String plural(String noun) {
        if (noun.endsWith("s") && !noun.endsWith("ss")) {
            return noun;
        }
        if (noun.endsWith("ss") || noun.endsWith("x") || noun.endsWith("z") || noun.endsWith("ch") || noun.endsWith("sh")) {
            return noun + "es";
        }
        if (noun.length() > 1 && noun.endsWith("y") && VOWELS.indexOf(noun.charAt(noun.length() - 2)) < 0) {
            return noun.substring(0, noun.length() - 1) + "ies";
        }
        return noun + "s";
    }
}
