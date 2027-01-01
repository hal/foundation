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
package org.jboss.hal.ui;

import java.util.List;

import org.jboss.elemento.intl.Duration;
import org.jboss.elemento.intl.Grouping;
import org.jboss.elemento.intl.NumberFormat;
import org.jboss.elemento.intl.Unit;

import elemental2.core.JsArray;

import static org.jboss.elemento.intl.DurationFormat.durationFormat;
import static org.jboss.elemento.intl.DurationFormatOptions.durationFormatOptions;
import static org.jboss.elemento.intl.Format.long_;
import static org.jboss.elemento.intl.Format.percent;
import static org.jboss.elemento.intl.Format.unit;
import static org.jboss.elemento.intl.ListFormat.listFormat;
import static org.jboss.elemento.intl.ListFormatOptions.listFormatOptions;
import static org.jboss.elemento.intl.NumberFormat.numberFormat;
import static org.jboss.elemento.intl.NumberFormatOptions.numberFormatOptions;
import static org.jboss.elemento.intl.Unit.byte_;
import static org.jboss.elemento.intl.Unit.gigabyte;
import static org.jboss.elemento.intl.Unit.kilobyte;
import static org.jboss.elemento.intl.Unit.megabyte;
import static org.jboss.elemento.intl.Unit.terabyte;

/**
 * Locale-aware formatters for file sizes, durations, percentages, numbers and lists using the Internationalization API.
 * <p>
 * All methods in this class use the effective locale computed by {@code I18n.load(...)} (the {@code DefaultLocale} of
 * {@code elemento-intl}), so that formatted values match the language of the messages. The methods are browser only.
 */
public class Format {

    /**
     * Converts a file size in bytes into a human-readable string format using appropriate units such as bytes, kilobytes,
     * megabytes, gigabytes, or terabytes.
     *
     * @param size the file size in bytes
     * @return a formatted string representing the file size in a human-readable format with units
     */
    public static String humanReadableBytes(long size) {
        if (size <= 0) {
            return numberFormat(numberFormatOptions().style(unit).unit(byte_)).format(0);
        }
        Unit[] units = new Unit[]{byte_, kilobyte, megabyte, gigabyte, terabyte};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        NumberFormat numberFormat = numberFormat(numberFormatOptions()
                .style(unit)
                .unit(units[digitGroups])
                .maximumFractionDigits(0));
        return numberFormat.format(size / Math.pow(1024, digitGroups));
    }

    /**
     * Formats the elapsed time in milliseconds to a human-readable format, for example, "1 minute, 16 seconds".
     *
     * @param duration in milliseconds
     * @return The string representation of the human-readable format.
     */
    public static String duration(long duration) {
        if (duration < 1000) {
            Duration d = Duration.duration().milliSeconds((int) duration);
            return durationFormat(durationFormatOptions().style(long_)).format(d);
        }

        duration /= 1000;
        int sec = (int) duration % 60;
        duration /= 60;
        int min = (int) duration % 60;
        duration /= 60;
        int hour = (int) duration % 24;
        duration /= 24;
        int day = (int) duration;
        Duration d = Duration.duration().days(day).hours(hour).minutes(min).seconds(sec);
        return durationFormat(durationFormatOptions().style(long_))
                .format(d);
    }

    /**
     * Formats a decimal value as a locale-aware percentage string. Values greater than 1 are treated as whole percentages
     * (e.g., 75 becomes "75%"), while values between 0 and 1 are treated as fractions (e.g., 0.75 becomes "75%").
     *
     * @param value the value to format as a percentage
     * @return the formatted percentage string
     */
    public static String percent(double value) {
        NumberFormat numberFormat = numberFormat(numberFormatOptions()
                .style(percent));
        double failSafeValue = (value > 1) ? value / 100 : value;
        return numberFormat.format(failSafeValue);
    }

    /**
     * Formats an integer using the user's locale-specific number formatting rules.
     *
     * @param number the integer value to format
     * @return the locale-aware formatted number string
     */
    public static String number(int number) {
        return numberFormat().format(number);
    }

    /**
     * Joins the given items to a locale-aware list, for example "a, b, and c" ({@link Grouping#conjunction}) or "a, b, or c"
     * ({@link Grouping#disjunction}).
     *
     * @param items the items to join, already in their display form
     * @param type  whether to join the items with "and" or "or"
     * @return the formatted list, or an empty string if there are no items
     */
    public static String list(List<String> items, Grouping type) {
        JsArray<String> array = new JsArray<>();
        items.forEach(array::push);
        return listFormat(listFormatOptions().type(type)).format(array);
    }
}
