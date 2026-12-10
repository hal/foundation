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
package org.jboss.hal.op.configuration;

import org.gwtproject.safehtml.shared.SafeHtml;
import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/**
 * Messages of the configuration: finder columns, the descriptions shown in the finder previews, data sources and the
 * alias manager of credential stores.
 */
@MessageBundle(namespace = "hal")
public interface ConfigurationMessages {

    /** @return the singleton instance of this bundle. */
    static ConfigurationMessages configurationMsg() {
        return ConfigurationMessagesImpl.INSTANCE;
    }

    // ------------------------------------------------------ finder columns and items

    /** Title of the configuration page and header of the first finder column. */
    @Message("Configuration")
    String configuration();

    /** Finder item and preview title for the subsystems. */
    @Message("Subsystems")
    String subsystems();

    /** Finder item and preview title for the interfaces. */
    @Message("Interfaces")
    String interfaces();

    /** Finder item and preview title for the socket bindings. */
    @Message("Socket Bindings")
    String socketBindings();

    /** Finder item and preview title for the paths. */
    @Message("Paths")
    String paths();

    /** Finder item and preview title for the system properties. */
    @Message("System Properties")
    String systemProperties();

    /** Header of the finder column with the subsystems. */
    @Message("Subsystem")
    String subsystemColumn();

    /** Header of the finder column with the interfaces. */
    @Message("Interface")
    String interfaceColumn();

    /** Header of the finder column with the paths. */
    @Message("Path")
    String pathColumn();

    /** Header of the finder column with the system properties. */
    @Message("System Property")
    String systemPropertyColumn();

    /** Header of the finder column with the socket binding groups. */
    @Message("Socket Binding Group")
    String socketBindingGroupColumn();

    /** Header of the finder column with the socket binding types (inbound, outbound local, outbound remote). */
    @Message("Type")
    String socketBindingTypeColumn();

    /** Finder item and column header for inbound socket bindings. */
    @Message("Inbound")
    String inbound();

    /** Finder item and column header for outbound socket bindings to a local socket binding. */
    @Message("Outbound Local")
    String outboundLocal();

    /** Finder item and column header for outbound socket bindings to a remote host. */
    @Message("Outbound Remote")
    String outboundRemote();

    // ------------------------------------------------------ descriptions

    /** First paragraph of the configuration description in the finder preview. */
    @Message("Configure subsystems and global resources such as interfaces, socket bindings, paths and system properties.")
    SafeHtml configurationDescription1();

    /** Second paragraph of the configuration description in the finder preview. */
    @Message("View and modify the configuration for each available subsystem. For example, add a data source, configure a "
            + "messaging provider, or set up application security.")
    SafeHtml configurationDescription2();

    /** First paragraph of the interface description. {domainXml}, {hostXml} and {standaloneXml} are the names of the configuration files. */
    @Message("A logical name for a network interface / IP address / host name to which sockets can be bound. The "
            + "<code>{domainXml}</code>, <code>{hostXml}</code> and <code>{standaloneXml}</code> configurations all include "
            + "a section where interfaces can be declared. Other sections of the configuration can then reference those "
            + "interfaces by their logical name, rather than having to include the full details of the interface (which "
            + "may vary on different machines).")
    SafeHtml interfaceDescription1(String domainXml, String hostXml, String standaloneXml);

    /** Second paragraph of the interface description. */
    @Message("An interface configuration includes the logical name of the interface as well as information specifying "
            + "the criteria to use for resolving the actual physical address to use.")
    SafeHtml interfaceDescription2();

    /** First paragraph of the path description. {domainXml}, {hostXml} and {standaloneXml} are the names of the configuration files. */
    @Message("A logical name for a filesystem path. The <code>{domainXml}</code>, <code>{hostXml}</code> and "
            + "<code>{standaloneXml}</code> configurations all include a section where paths can be declared. Other "
            + "sections of the configuration can then reference those paths by their logical name, rather than having to "
            + "include the full details of the path (which may vary on different machines).")
    SafeHtml pathDescription1(String domainXml, String hostXml, String standaloneXml);

    /** Second paragraph of the path description. {path} is the name of a path, {directory} the name of a directory. */
    @Message("For example, the logging subsystem configuration includes a reference to the "
            + "<code>{path}</code> path that points to the server''s <code>{directory}</code> directory.")
    SafeHtml pathDescription2(String path, String directory);

    /** Description of socket bindings. {domainXml} and {standaloneXml} are the names of the configuration files. */
    @Message("A socket binding is a named configuration for a socket. The <code>{domainXml}</code> and "
            + "<code>{standaloneXml}</code> configurations both include a section where named socket configurations can be "
            + "declared. Other sections of the configuration can then reference those sockets by their logical name, "
            + "rather than having to include the full details of the socket configuration (which may vary on different "
            + "machines).")
    SafeHtml socketBindingDescription(String domainXml, String standaloneXml);

    /** Description of subsystems. EJB and JTA are technical terms. */
    @Message("A set of subsystem configurations. A subsystem is an added set of capabilities added to the core server by "
            + "an extension. As such a subsystem provides servlet handling capabilities, an EJB container, JTA support, "
            + "etc.")
    SafeHtml subsystemDescription();

    /** Description of system properties. {domainXml}, {hostXml} and {standaloneXml} are the names of the configuration files. */
    @Message("System property values can be set in a number of places in <code>{domainXml}</code>, "
            + "<code>{hostXml}</code> and <code>{standaloneXml}</code>. The values in <code>{standaloneXml}</code> are set as "
            + "part of the server boot process. Values in <code>{domainXml}</code> and <code>{hostXml}</code> are applied to servers when they "
            + "are launched.")
    SafeHtml systemPropertyDescription(String domainXml, String hostXml, String standaloneXml);

    // ------------------------------------------------------ data source

    /** Status label of an enabled data source. */
    @Message("enabled")
    String enabled();

    /** Status label of a disabled data source. */
    @Message("disabled")
    String disabled();

    // ------------------------------------------------------ credential store aliases

    /** Title of the tab with the aliases of a credential store. */
    @Message("Aliases")
    String aliasesTab();

    /** Count of aliases, shown when all aliases are visible. */
    @Message("{count, plural, one {# alias} other {# aliases}}")
    String aliases(int count);

    /** Count of aliases, shown when aliases are filtered. */
    @Message("{visible} / {total, plural, one {# alias} other {# aliases}}")
    String aliasesFiltered(int visible, int total);

    /** Label of the button that sets the secret of an alias. */
    @Message("Set secret")
    String setSecret();

    /** Title of the empty state if a credential store has no aliases. */
    @Message("No aliases")
    String noAliasesTitle();

    /** Body of the empty state if a credential store has no aliases. */
    @Message("This credential store doesn''t contain aliases.")
    String noAliases();

    /** Title of the modal dialog that adds an alias. */
    @Message("Add alias")
    String addAlias();

    /** Title of the modal dialog that sets the secret of an alias. */
    @Message("set secret")
    String setSecretTitle();

    /** Title of the notification and alerts shown when an operation failed. */
    @Message("Operation failed")
    String operationFailed();

    /** Description of the notification shown if an operation is not defined. {operation} is the operation name. */
    @Message("No operation definition found for {operation}")
    String noOperationDefinition(String operation);

    /** Title of the notification shown after an alias has been added. */
    @Message("Alias added")
    String aliasAddedTitle();

    /** Description of the notification shown after an alias has been added. {alias} is the name of the alias. */
    @Message("Alias {alias} has been successfully added.")
    String aliasAdded(String alias);

    /** Title of the notification shown after the secret of an alias has been set. */
    @Message("Secret set")
    String secretSetTitle();

    /** Description of the notification shown after the secret of an alias has been set. {alias} is the alias. */
    @Message("Secret for {alias} has been successfully set.")
    String secretSet(String alias);

    /** Title of the modal dialog that deletes an alias. */
    @Message("Delete alias")
    String deleteAlias();

    /** Question in the modal dialog that deletes an alias. {alias} is the name of the alias. */
    @Message("Do you really want to delete <b>{alias}</b>?")
    SafeHtml deleteAliasQuestion(String alias);

    /** Title of the notification shown after an alias has been removed. */
    @Message("Alias removed")
    String aliasRemovedTitle();

    /** Description of the notification shown after an alias has been removed. {alias} is the name of the alias. */
    @Message("Alias {alias} has been successfully removed.")
    String aliasRemoved(String alias);

    /** Description of the notification shown when an alias could not be removed. {alias} is the name of the alias. */
    @Message("Alias {alias} could not be removed.")
    String aliasNotRemoved(String alias);

    /** Label of the button that closes the modal dialog of an operation. */
    @Message("Close")
    String close();
}
