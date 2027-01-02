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

    /** Shown below the number of series on a card whose meter has several series, e.g. "3" "series". */
    @Message("{count, plural, one {series} other {series}}")
    String seriesLabel(int count);

    /** The unit of a rate per second, shown after the formatted number, e.g. "events/s". */
    @Message("{unit}/s")
    String perSecondUnit(String unit);

    /** Scope select item: the metrics of the whole server, not of a single deployment. */
    @Message("Server")
    String server();

    /** Source select item: metrics from all sources (OpenTelemetry and Micrometer). */
    @Message("All sources")
    String allSources();

    /** Label of the switch that turns automatic metric updates on and off. */
    @Message("Live")
    String live();

    /**
     * Label of the switch that shows all meters as cards, including the duplicates of legacy WildFly metrics, the SDK
     * internals and the meters with fixed values.
     */
    @Message("All metrics")
    String allMetrics();

    /** Title of the card that lists the meters whose values are fixed while the server runs (CPUs, memory limits, ...). */
    @Message("Static values")
    String staticValues();

    /** Value of a limit that is not defined, e.g. the maximum non-heap memory. */
    @Message("Unlimited")
    String unlimited();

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

    /** Shown above the samples table if it shows only the newest readings, e.g. "Showing the newest 500 of 3,120 readings". */
    @Message("Showing the newest {shown} of {total} readings")
    String newestReadings(String shown, String total);

    /** Column header in the samples table: the attributes (tags) of the sample. */
    @Message("Labels")
    String labelsColumn();

    /**
     * Tooltip title of a stacked chart: the time of the data points and the total of all series, e.g.
     * "12:00:05 · total 80 threads".
     */
    @Message("{time} · total {total}")
    String timeWithTotal(String time, String total);

    /** Legend entry and tooltip name of the limit line of a meter, e.g. the maximum heap size. */
    @Message("Limit")
    String limit();

    /** Tooltip value of a series with a limit, e.g. "45 MB of 512 MB". */
    @Message("{value} of {limit}")
    String valueOfLimit(String value, String limit);

    /** Caption of histogram bars: the recordings within the window. */
    @Message("Recordings between {from} and {to}")
    String recordingsBetween(String from, String to);

    /** Caption of histogram bars without recordings within the window. */
    @Message("No recordings between {from} and {to}")
    String noRecordingsBetween(String from, String to);

    /** Caption of histogram bars after the first poll, when there is no window yet. */
    @Message("Recordings after {time} appear with the next poll")
    String recordingsAfter(String time);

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

    // Traces messages

    /** Title of the metrics tab of the observability page. */
    @Message("Metrics")
    String metrics();

    /** Section title for the traces page. */
    @Message("Traces")
    String traces();

    /** Column header in the traces list and ARIA label of the waterfall table: the name of a trace. */
    @Message("Trace")
    String trace();

    /** Shown instead of the name of a trace that has none. */
    @Message("Unnamed trace")
    String unnamedTrace();

    /** Column header in traces list: when the trace started. */
    @Message("Started")
    String started();

    /** Column header in traces list: how long the trace took. */
    @Message("Duration")
    String duration();

    /** Label and column header: the number of spans in a trace. */
    @Message("Spans")
    String spans();

    /** Column header in traces list and span list: the status of a span. */
    @Message("Status")
    String status();

    /** Status badge: span completed successfully. */
    @Message("OK")
    String statusOk();

    /** Status badge: span encountered an error. */
    @Message("Error")
    String statusError();

    /** Status shown in the span details: the instrumentation did not set a status (OTel {@code UNSET}/{@code UNDEFINED}). */
    @Message("Unset")
    String statusUnset();

    /** Label for incomplete traces that are missing some spans. */
    @Message("Incomplete")
    String incomplete();

    /** Description of incomplete traces: some spans were cut off by the limit or the 15-minute window. */
    @Message("Some spans of this trace are missing, e.g. cut off by the limit or the 15-minute window.")
    String incompleteDescription();

    /** Detail view title for a single span within a trace. */
    @Message("Span")
    String span();

    /** Column header or detail field: the unique ID of a span. */
    @Message("Span ID")
    String spanId();

    /** Column header or detail field: the parent span ID, if the span is a child. */
    @Message("Parent span ID")
    String parentSpanId();

    /** Shown in the span detail drawer header, next to the deployment, start time and duration. */
    @Message("{count, plural, one {# span} other {# spans}}")
    String spanCount(int count);

    /** Label of a span nested deeper than the trace waterfall indents, with its level in the span tree. */
    @Message("Level {level}")
    String spanLevel(int level);

    /** Placeholder in traces filter input. */
    @Message("Filter by trace name")
    String filterTraces();

    /** Title of the empty state if traces are not yet available, e.g. the deployment hasn't received requests. */
    @Message("Traces come from deployments")
    String tracesNeedDeployment();

    /** Body of the empty state if the user needs to select a deployment to see its traces. */
    @Message("Select a deployment in the scope selector to see its recent traces.")
    String tracesNeedDeploymentBody();

    /** Title of the empty state if no traces are available. */
    @Message("No traces")
    String noTraces();

    /** Body of the empty state if no traces have been captured. */
    @Message("The deployment has no traces from the last 15 minutes. "
            + "It needs OpenTelemetry enabled and has to receive requests.")
    String noTracesBody();

    /** Inline alert if a traces refresh failed. */
    @Message("Reading traces failed. The last traces are shown.")
    String tracesPollFailed();
}
