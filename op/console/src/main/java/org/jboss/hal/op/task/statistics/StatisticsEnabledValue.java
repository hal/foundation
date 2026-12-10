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
package org.jboss.hal.op.task.statistics;

import static org.jboss.hal.op.task.statistics.StatisticsMessages.statisticsMsg;

/** Possible filter values for the {@code statistics-enabled} attribute in the statistics task UI. */
enum StatisticsEnabledValue {

    /** The attribute value is {@code true}. */
    true_("true"),

    /** The attribute value is {@code false}. */
    false_("false"),

    /** The attribute value is a DMR expression. */
    expression("expression"),

    /** The attribute value is not a DMR expression. */
    noExpression("no-expression");

    /** Unique identifier used for menu item registration and filter matching. */
    final String identifier;

    /** Internal filter value string. */
    final String value;

    StatisticsEnabledValue(String value) {
        this.identifier = StatisticsEnabledAttribute.NAME + "-" + value;
        this.value = value;
    }

    /** Display text shown in the multi-select dropdown. Resolved on each call, so that it uses the loaded messages. */
    String text() {
        return switch (this) {
            case true_ -> statisticsMsg().filterTrue();
            case false_ -> statisticsMsg().filterFalse();
            case expression -> statisticsMsg().filterExpression();
            case noExpression -> statisticsMsg().filterNoExpression();
        };
    }
}
