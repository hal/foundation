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
package org.jboss.hal.op.task;

import org.gwtproject.safehtml.shared.SafeHtml;
import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/** Messages of the tasks page and the titles and summaries of the tasks. */
@MessageBundle(namespace = "hal")
public interface TaskMessages {

    /** @return the singleton instance of this bundle. */
    static TaskMessages taskMsg() {
        return TaskMessagesImpl.INSTANCE;
    }

    // ------------------------------------------------------ tasks page

    /** Title of the tasks page. */
    @Message("Tasks")
    String tasksTitle();

    /** Introduction on the tasks page. */
    @Message("Tasks enable you to complete complex tasks quickly and easily. They combine multiple steps that involve "
            + "configuring different subsystems and resources.")
    String tasksDescription();

    /** Label of the button on a task card that starts the task. */
    @Message("Launch")
    String launch();

    /** Breadcrumb item that leads back to the list of all tasks. */
    @Message("All tasks")
    String allTasks();

    // ------------------------------------------------------ data source

    /** Title of the task that creates data sources. */
    @Message("Data source")
    String dataSourceTitle();

    /** Summary of the task that creates data sources. XA is a technical term. */
    @Message("Create and configure XA and non-XA data sources.")
    String dataSourceSummary();

    // ------------------------------------------------------ logging

    /** Title of the task that configures logging. */
    @Message("Logging")
    String loggingTitle();

    /**
     * Summary of the task that configures logging. {category} is the name of a log category, {handler} the name of a log
     * handler.
     */
    @Message("Configure the logging subsystem, change the log level of the <code>{category}</code> and other categories and "
            + "apply the changes to the <code>{handler}</code> and other handlers.")
    SafeHtml loggingSummary(String category, String handler);

    // ------------------------------------------------------ management SSL

    /** Title of the task that enables SSL for a management interface. */
    @Message("Management SSL")
    String managementSslTitle();

    /** Summary of the task that enables SSL for a management interface. {name} is the name of a management interface. */
    @Message("Enable / disable SSL for a given management interface. By default the <code>{name}</code> is "
            + "used, but other management interface can be targeted as well.")
    SafeHtml managementSslSummary(String name);

    // ------------------------------------------------------ reverse proxy

    /** Title of the task that creates a reverse proxy. */
    @Message("Reverse proxy")
    String reverseProxyTitle();

    /** Summary of the task that creates a reverse proxy. Undertow is a product name. */
    @Message("Create and configure a reverse proxy in the Undertow subsystem.")
    String reverseProxySummary();

    // ------------------------------------------------------ SSL

    /** Title of the task that enables HTTPS for an Undertow HTTP server. */
    @Message("SSL")
    String sslTitle();

    /** Summary of the task that enables HTTPS for an Undertow HTTP server. {name} is the name of an Undertow server. */
    @Message("Enable / disable HTTPS for an Undertow HTTP server. By default the <code>{name}</code> is used, "
            + "but other server names can be specified as well.")
    SafeHtml sslSummary(String name);

    // ------------------------------------------------------ statistics

    /** Title of the task that enables or disables statistics. */
    @Message("Statistics")
    String statisticsTitle();

    /** Summary of the task that enables or disables statistics. */
    @Message("Enable / disable statistics for all or a selection of subsystems.")
    String statisticsSummary();
}
