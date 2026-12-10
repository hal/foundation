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
}
