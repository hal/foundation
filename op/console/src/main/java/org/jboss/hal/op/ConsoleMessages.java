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
package org.jboss.hal.op;

import org.gwtproject.safehtml.shared.SafeHtml;
import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/**
 * App-wide messages of the halOP console: masthead, primary navigation, stability banner, notification drawer, the pages
 * shown for unknown routes or missing data and the placeholder pages of features that are not implemented yet.
 */
@MessageBundle(namespace = "hal")
public interface ConsoleMessages {

    /** @return the singleton instance of this bundle. */
    static ConsoleMessages consoleMsg() {
        return ConsoleMessagesImpl.INSTANCE;
    }

    // ------------------------------------------------------ navigation

    /** Item in the primary navigation that opens the dashboard. */
    @Message("Dashboard")
    String navDashboard();

    /** Item in the primary navigation that opens the deployments. */
    @Message("Deployments")
    String navDeployments();

    /** Item in the primary navigation that opens the configuration. */
    @Message("Configuration")
    String navConfiguration();

    /** Item in the primary navigation that opens the runtime view. */
    @Message("Runtime")
    String navRuntime();

    /** Item in the primary navigation that opens the tasks. */
    @Message("Tasks")
    String navTasks();

    /** Item in the primary navigation that opens the model browser. */
    @Message("Model browser")
    String navModelBrowser();

    /** Item in the primary navigation that opens the model catalog. Only shown if the model graph is available. */
    @Message("Model catalog")
    String navModelCatalog();

    /** Item in the primary navigation that opens the observability page. Only shown on standalone servers with the
     * local-observability subsystem. */
    @Message("Observability")
    String navObservability();

    /** Browser tab title of a page. {title} is the title of the current page. HAL is the product name. */
    @Message("HAL • {title}")
    String pageTitle(String title);

    /** Title of the page shown for unknown routes. */
    @Message("Not found")
    String notFoundTitle();

    /** Text of the page shown for unknown routes. {route} is the requested route. */
    @Message("Page {route} not found")
    String notFound(String route);

    /** Title of the page shown when the data for a page could not be loaded. */
    @Message("No data")
    String noDataTitle();

    /** Text of the page shown when the data for a page could not be loaded. {path} is the path of the page. */
    @Message("The data for the page {path} could not be loaded.")
    String noData(String path);

    /** Label of the link on a placeholder page that leads back to the dashboard. */
    @Message("Home")
    String home();

    // ------------------------------------------------------ stability banner

    /**
     * Text of the banner shown if the server runs with a stability level other than the default. {level} is the
     * stability level (e.g. Preview, Experimental).
     */
    @Message("The server has been started with stability level <strong>{level}</strong>")
    SafeHtml stabilityLevel(String level);

    /** Screen reader text of the stability banner. {level} is the stability level (e.g. Preview, Experimental). */
    @Message("The server has been started with stability level {level}")
    String stabilityLevelScreenReader(String level);

    /** Label of the button that dismisses the stability banner. */
    @Message("Got it")
    String gotIt();

    /** Label of the link in the stability banner that opens the documentation about stability levels. */
    @Message("More info")
    String moreInfo();

    // ------------------------------------------------------ notification drawer

    /** Title of the empty state in the notification drawer. */
    @Message("No notifications found")
    String noNotificationsTitle();

    /** Body of the empty state in the notification drawer. */
    @Message("There are currently no notifications.")
    String noNotifications();

    /** Accessible label of the actions menu in the header of the notification drawer. */
    @Message("notification drawer actions")
    String notificationDrawerActions();

    /** Menu item in the notification drawer that marks all notifications as read. */
    @Message("Mark all read")
    String markAllRead();

    /** Menu item in the notification drawer that removes all notifications. */
    @Message("Clear all")
    String clearAll();

    /** Menu item in the notification drawer that restores the last removed notification. */
    @Message("Unclear last")
    String unclearLast();

    /** Status in the header of the notification drawer. {count} is the number of unread notifications. */
    @Message("{count} unread")
    String unread(int count);

    /** Accessible label of the actions menu of a single notification. {title} is the title of the notification. */
    @Message("notification item action for {title}")
    String notificationItemActions(String title);

    /** Menu item of a single notification that marks it as read. */
    @Message("Mark as read")
    String markAsRead();

    /** Menu item of a single notification that removes it. */
    @Message("Clear")
    String clear();
}
