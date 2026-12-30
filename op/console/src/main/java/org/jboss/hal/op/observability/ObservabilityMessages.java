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

import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/** Messages of the observability page. Meter names, attributes and server units are data and never translated. */
@MessageBundle(namespace = "hal")
public interface ObservabilityMessages {

    /** @return the singleton instance of this bundle. */
    static ObservabilityMessages observabilityMsg() {
        return ObservabilityMessagesImpl.INSTANCE;
    }

    /** Title of the observability page. */
    @Message("Observability")
    String observability();

    /** Shown instead of a value on a card whose meter has several series. */
    @Message("{count, plural, one {# series} other {# series}}")
    String series(int count);

    /** A rate per second. {value} is the formatted number, {unit} the unit, e.g. "0.59 events/s". */
    @Message("{value} {unit}/s")
    String perSecond(String value, String unit);

    /** Scope select item: the metrics of the whole server, not of a single deployment. */
    @Message("Server")
    String server();

    /** Source select item: metrics from all sources (OpenTelemetry and Micrometer). */
    @Message("All sources")
    String allSources();

    /** Label of the switch that turns automatic metric updates on and off. */
    @Message("Live")
    String live();

    /** Title of the detail modal tab that shows the chart of a meter. */
    @Message("Chart")
    String chart();

    /** Title of the detail modal tab that shows the raw samples of a meter. */
    @Message("Data")
    String data();

    /** Column header in the samples table: the time of the sample. */
    @Message("Time")
    String timeColumn();

    /** Column header in the samples table: the statistic of the sample, e.g. count or max. */
    @Message("Statistic")
    String statisticColumn();

    /** Column header in the samples table: the value of the sample. */
    @Message("Value")
    String valueColumn();

    /** Column header in the samples table: the attributes (tags) of the sample. */
    @Message("Labels")
    String labelsColumn();

    /** Shown while the first metrics are loaded. */
    @Message("Loading metrics")
    String loading();

    /** Title of the error state if the first metrics or the access check could not be read. */
    @Message("Reading metrics failed")
    String loadFailedTitle();

    /** Body of the error state if the first metrics could not be read. The page keeps trying. */
    @Message("The metrics could not be read. The page tries again every few seconds.")
    String loadFailedBody();

    /** Title of the empty state if the page is not available. */
    @Message("Observability not available")
    String unavailableTitle();

    /** Body of the empty state if the page is not available. */
    @Message("The observability page requires a standalone server with the local-observability subsystem.")
    String unavailableBody();

    /** Title of the empty state if the user may not read telemetry. */
    @Message("No permission")
    String noPermissionTitle();

    /** Body of the empty state if the user may not read telemetry. */
    @Message("You are not allowed to read the telemetry of this server.")
    String noPermissionBody();

    /** Inline alert if a refresh failed. */
    @Message("Reading metrics failed. The last values are shown.")
    String pollFailed();

    /** Title of the empty state if the server returned no metrics. */
    @Message("No metrics")
    String noMetricsTitle();

    /** Body of the empty state if the server returned no metrics. */
    @Message("No metrics have been captured for this scope yet.")
    String noMetricsBody();
}
