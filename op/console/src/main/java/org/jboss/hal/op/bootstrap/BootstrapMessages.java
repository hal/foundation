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
package org.jboss.hal.op.bootstrap;

import org.gwtproject.safehtml.shared.SafeHtml;
import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/**
 * Messages used by {@link BootstrapErrorElement} to render bootstrap failures, and by {@link org.jboss.hal.op.Main} to
 * notify the user when the requested locale's translations could not be loaded.
 */
@MessageBundle(namespace = "hal")
public interface BootstrapMessages {

    /** @return the singleton instance of this bundle. */
    static BootstrapMessages bootstrapMsg() {
        return BootstrapMessagesImpl.INSTANCE;
    }

    /** Title shown when no management interface was specified in the request parameters. */
    @Message("No management interface specified")
    String noEndpointSpecifiedTitle();

    /** Title shown when the named management interface was not found in storage. */
    @Message("Management interface not found")
    String noEndpointFoundTitle();

    /** Title shown when the URL does not point to a valid WildFly management interface. */
    @Message("Not a valid management interface")
    String notAnEndpointTitle();

    /** Title shown when a network error occurred while contacting the management interface. */
    @Message("Network Error")
    String networkErrorTitle();

    /** Title shown when an unexpected error occurred. */
    @Message("Unknown error")
    String unknownErrorTitle();

    /** Label for the button that lets the user pick another management interface. */
    @Message("Select management interface")
    String selectManagementInterface();

    /** Body text shown when no management interface was specified, naming the missing request parameter. */
    @Message("You have not specified a value for parameter <code>{parameter}</code>.<br>"
            + "You must specify a URL of a management interface or the name of a saved management interface.")
    SafeHtml noEndpointSpecified(String parameter);

    /** Body text shown when the named management interface was not found in storage. */
    @Message("The management interface <code>{name}</code> was not found.")
    SafeHtml noEndpointFound(String name);

    /** Body text shown when the URL does not point to a valid WildFly management interface. */
    @Message("The management interface <a href=\"{url}\" target=\"_blank\">{url}</a> is not a valid management "
            + "interface.")
    SafeHtml notAnEndpoint(String url);

    /** Body text shown when a network error occurred while contacting the management interface. */
    @Message("A network error occurred while accessing <a href=\"{url}\" target=\"_blank\">{url}</a>.")
    SafeHtml networkError(String url);

    /** Body text shown when an unexpected error occurred. */
    @Message("An unknown error occurred.")
    String unknownError();

    /** Title of the notification shown when the requested locale's translations could not be loaded. */
    @Message("Translations not available")
    String translationsUnavailable();

    /** Description of the notification shown when the requested locale's translations could not be loaded. */
    @Message("The translations for {locale} could not be loaded. The console is shown in English.")
    String translationsUnavailableDescription(String locale);


    /** Default browser tab title. {name} is the name of the WildFly instance. */
    @Message("{name} | Management Console")
    String browserTitle(String name);

    /** Browser tab title used if the instance name or a placeholder of a custom title is unknown. */
    @Message("HAL Management Console")
    String browserFallbackTitle();

    // ------------------------------------------------------ endpoint selector

    /** Title of the modal dialog that lets the user select or add a WildFly management interface. */
    @Message("Connect to WildFly")
    String connectToWildFly();

    /** Label of the primary button in the management interface modal that connects to the selected interface. */
    @Message("Connect")
    String connect();

    /**
     * First paragraph in the management interface modal. {origin} is the origin of the console (e.g.
     * http://localhost:9090). The text inside {@code <em>} is replaced by an element that opens a popover with an
     * explanation of the term "allowed origin" and is not rendered in italics.
     */
    @Message("HAL runs in standalone mode. To continue, you must connect to the management interface of a WildFly "
            + "server. This management interface must have an <em>allowed origin</em> for {origin}.")
    SafeHtml standaloneModeDescription(String origin);

    /**
     * Introduction to the CLI commands in the expandable section of the management interface modal. {origin} is the
     * origin of the console. {hostAddress} and {reloadCommand} are CLI syntax.
     */
    @Message("Use the following CLI commands to add an allowed origin for {origin}.<br>"
            + "For domain mode prepend the first command with <code>{hostAddress}</code> and use "
            + "<code>{reloadCommand}</code> to reload the domain.")
    SafeHtml allowedOriginCliDescription(String origin, String hostAddress, String reloadCommand);

    /** Header of the popover that explains the term "allowed origin". */
    @Message("Allowed origin")
    String allowedOriginHeader();

    /** Body of the popover that explains the term "allowed origin". */
    @Message("An allowed origin is a trusted origin for sending Cross-Origin Resource Sharing (CORS) requests on the "
            + "management API once the user is authenticated.")
    String allowedOriginDescription();

    /** Label of the form field for the name of a management interface. */
    @Message("Name")
    String endpointName();

    /** Label of the switch that selects the protocol (HTTP or HTTPS) of a management interface. */
    @Message("Protocol")
    String endpointProtocol();

    /** Label of the form field for the host name of a management interface. */
    @Message("Host")
    String endpointHost();

    /** Label of the form field for the port of a management interface. */
    @Message("Port")
    String endpointPort();

    /** Label of the form field and the table column for the URL of a management interface. */
    @Message("URL")
    String endpointUrl();

    /** Label of the button that checks whether the URL points to a valid management interface. */
    @Message("Ping")
    String ping();

    /** Validation message shown when a management interface with the entered name already exists. */
    @Message("Management interface with that name already exists")
    String endpointNameExists();

    /** Validation message shown when the name of a management interface is empty. */
    @Message("Must not be empty")
    String mustNotBeEmpty();

    /** Message shown after a successful ping of a management interface. */
    @Message("Valid management interface")
    String validEndpoint();

    /** Message shown after a ping when the URL does not point to a valid management interface. */
    @Message("Not a valid management interface")
    String invalidEndpoint();

    /** Message shown after a ping when the management interface could not be reached. */
    @Message("Management endpoint not accessible")
    String endpointNotAccessible();

    /** Text of the empty state in the table of management interfaces. */
    @Message("No management interfaces found")
    String noEndpoints();

    /** Label of the link in the empty state of the table of management interfaces. */
    @Message("Add management interface")
    String addEndpoint();

    /** Header of the table column with the names of the management interfaces. */
    @Message("Name")
    String endpointNameColumn();

    /** Header of the menu group that lists the saved management interfaces in the masthead. */
    @Message("Management interfaces")
    String endpoints();

    /** Label of the link in the masthead menu that opens the dialog to select another management interface. */
    @Message("Choose another management interface")
    String chooseAnotherEndpoint();
}
