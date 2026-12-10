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
package org.jboss.hal.op.dashboard;

import org.gwtproject.safehtml.shared.SafeHtml;
import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/** Messages of the dashboard and its cards. */
@MessageBundle(namespace = "hal")
public interface DashboardMessages {

    /** @return the singleton instance of this bundle. */
    static DashboardMessages dashboardMsg() {
        return DashboardMessagesImpl.INSTANCE;
    }

    // ------------------------------------------------------ shared

    /** Title of the empty state shown in a dashboard card when reading runtime data failed. */
    @Message("Runtime error")
    String runtimeError();

    /** Label of the item in a description list for the name of the host operating system or the JVM. */
    @Message("Name")
    String name();

    // ------------------------------------------------------ deployment card

    /** Title of the empty state in the deployment card if the server has no deployments. */
    @Message("No deployments")
    String noDeploymentsTitle();

    /** Body of the empty state in the deployment card if the server has no deployments. */
    @Message("This server contains no deployments.")
    String noDeployments();

    /** Title of the deployment card. {count} is the number of deployments. */
    @Message("{count, plural, one {# Deployment} other {# Deployments}}")
    String deployments(int count);

    /** Title of the empty state in the deployment card if the server runs in domain mode. */
    @Message("Domain mode")
    String domainModeTitle();

    /** Body of the empty state in the deployment card if the server runs in domain mode. */
    @Message("Domain mode is not supported yet.")
    String domainModeNotSupported();

    // ------------------------------------------------------ documentation card

    /** Title of the list of links to general WildFly resources. */
    @Message("General Resources")
    String generalResources();

    /** Link to the WildFly homepage. */
    @Message("WildFly homepage")
    String wildFlyHomepage();

    /** Link to the WildFly documentation. */
    @Message("WildFly documentation")
    String wildFlyDocumentation();

    /** Link to the WildFly catalog of feature packs. */
    @Message("WildFly catalog")
    String wildFlyCatalog();

    /** Link to the latest WildFly news. */
    @Message("Latest news")
    String latestNews();

    /** Link to the WildFly issue tracker. */
    @Message("Browse issues")
    String browseIssues();

    /** Title of the list of links to get help. */
    @Message("Get Help")
    String getHelp();

    /** Link to the WildFly getting started guide. */
    @Message("Getting started")
    String gettingStarted();

    /** Link to the WildFly guides. */
    @Message("WildFly guides")
    String wildFlyGuides();

    /** Link to the WildFly forum. */
    @Message("Join the forum")
    String joinForum();

    /** Link to the WildFly Zulip chat. Zulip is a product name. */
    @Message("Join Zulip chat")
    String joinZulipChat();

    /** Link to the WildFly developer mailing list. */
    @Message("Developer mailing list")
    String developerMailingList();

    // ------------------------------------------------------ health card

    /** Title of the health card. */
    @Message("Health")
    String healthTitle();

    /** Title of the empty state in the health card if no health checks were found. */
    @Message("No checks found")
    String noChecks();

    /** Title of the empty state in the health card if reading the health checks failed. MicroProfile is a product name. */
    @Message("MicroProfile Health error")
    String healthError();

    // ------------------------------------------------------ log card

    /** Number of errors in the log file, shown in the log card. */
    @Message("{count, plural, one {# error} other {# errors}}")
    String errors(long count);

    /** Number of warnings in the log file, shown in the log card. */
    @Message("{count, plural, one {# warning} other {# warnings}}")
    String warnings(long count);

    /** Shown in the log card if the log file contains neither errors nor warnings. */
    @Message("No errors or warnings")
    String noErrorsOrWarnings();

    /** Label of the link in the log card that shows the log file. */
    @Message("Show log file")
    String showLogFile();

    /** Title of the empty state in the log card if the log file was not found. */
    @Message("Log file not found")
    String logFileNotFoundTitle();

    /** Body of the empty state in the log card if the log file was not found. {file} is the name of the log file. */
    @Message("The log file <code>{file}</code> was not found!")
    SafeHtml logFileNotFound(String file);

    /** Label of the button in the log card that lets the user choose another log file. */
    @Message("Choose log file")
    String chooseLogFile();

    // ------------------------------------------------------ overview card

    /** Title of the overview card. */
    @Message("Overview")
    String overviewTitle();

    /** Label of the operation mode (standalone or domain) in the overview card. */
    @Message("Operation mode")
    String operationMode();

    /** Label of the console version in the overview card. */
    @Message("Console version")
    String consoleVersion();

    /** Description of the console version in the overview card. */
    @Message("The version of the console you''re currently using. If not available, the version defaults to ''0.0.0''.")
    String consoleVersionDescription();

    // ------------------------------------------------------ runtime card

    /** Title of the card with information about the host. */
    @Message("Host")
    String hostTitle();

    /** Label of the item for the CPU architecture of the host. */
    @Message("Architecture")
    String architecture();

    /** Label of the item for the number of CPU cores of the host. */
    @Message("Cores")
    String cores();

    /** Title of the card with information about the JVM. JVM is a technical term. */
    @Message("JVM")
    String jvmTitle();

    /** Label of the item for the version of the JVM. */
    @Message("Version")
    String version();

    /** Label of the item for the vendor of the JVM. */
    @Message("Vendor")
    String vendor();

    /** Title of the card with the memory and thread charts. */
    @Message("Memory & Threads")
    String memoryAndThreadsTitle();

    /** Accessible title of the heap memory chart. */
    @Message("Heap memory utilization")
    String heapMemoryAriaTitle();

    /** Accessible description of the heap memory chart. */
    @Message("Utilization chart showing the heap memory usage in megabytes (MB).")
    String heapMemoryAriaDescription();

    /** Label of the warning threshold in the heap memory chart. {threshold} is a fraction (e.g. 0.75). */
    @Message("Warning at {threshold, number, percent}")
    String warningThreshold(double threshold);

    /** Label of the danger threshold in the heap memory chart. {threshold} is a fraction (e.g. 0.9). */
    @Message("Danger at {threshold, number, percent}")
    String dangerThreshold(double threshold);

    /** Legend of the heap memory chart. {memory} is the used heap memory (e.g. 120 MB, or 0 before data is loaded). */
    @Message("Heap memory: {memory}")
    String heapMemory(String memory);

    /** Legend of the heap memory chart after data has been loaded. {memory} is the used heap memory (e.g. 120 MB). */
    @Message("Memory: {memory}")
    String memory(String memory);

    /** Subtitle of the heap memory chart. {max} is the maximum heap memory (e.g. 4 GB). */
    @Message("of {max}")
    String ofMax(String max);

    /** Data label of the used heap memory in the heap memory chart. */
    @Message("Memory usage")
    String memoryUsage();

    /** Label of a chart value. {label} is the label of the value, {value} the formatted value. */
    @Message("{label}: {value}")
    String chartLabel(String label, String value);

    /** Label of a numeric chart value. {label} is the label of the value, {value} the number. */
    @Message("{label}: {value, number}")
    String chartNumber(String label, double value);

    /** Accessible title of the thread chart. */
    @Message("Threads")
    String threadsAriaTitle();

    /** Accessible description of the thread chart. */
    @Message("Bullet chart showing the number of daemon and non-daemon threads and the peak number of threads.")
    String threadsAriaDescription();

    /** Data label of the peak number of threads in the thread chart, before data is loaded. */
    @Message("Thread Peak")
    String threadPeak();

    /** Data label of the peak number of threads in the thread chart. */
    @Message("Thread peak count")
    String threadPeakCount();

    /** Data label of the number of daemon threads in the thread chart. */
    @Message("Daemon threads")
    String daemonThreads();

    /** Data label of the number of threads in the thread chart. */
    @Message("Threads")
    String threads();

    /** Data label of the low range in the thread chart. */
    @Message("Low")
    String low();

    /** Data label of the medium range in the thread chart. */
    @Message("Medium")
    String medium();

    /** Data label of the high range in the thread chart. */
    @Message("High")
    String high();

    // ------------------------------------------------------ status card

    /** Label of the item for the runtime configuration state in the status card. */
    @Message("Configuration state")
    String configurationState();
}
