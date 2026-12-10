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

import org.gwtproject.safehtml.shared.SafeHtml;
import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/**
 * Messages of the general purpose UI building blocks: bricks (attribute descriptions, empty states), components (model
 * graph indicator) and navigation.
 */
@MessageBundle(namespace = "hal")
public interface UiMessages {

    /** @return the singleton instance of this bundle. */
    static UiMessages uiMsg() {
        return UiMessagesImpl.INSTANCE;
    }

    // ------------------------------------------------------ empty states

    /** Title of the empty state shown when a search or filter yields no results. */
    @Message("No results found")
    String noResultsFound();

    // ------------------------------------------------------ descriptions

    /**
     * First line of the deprecation notice below the description of an attribute, operation or resource. {version} is the
     * management model version (e.g. "24.0.0") since which the item is deprecated.
     */
    @Message("Deprecated since {version}")
    String deprecatedSince(String version);

    /**
     * Second line of the deprecation notice below the description of an attribute, operation or resource. {reason} is the
     * reason provided by the server (not translated).
     */
    @Message("Reason: {reason}")
    String deprecationReason(String reason);

    /** Item in the list of facts below an attribute description: the attribute can only be read. */
    @Message("Read-only.")
    String attributeReadOnly();

    /** Item in the list of facts below an attribute description: the attribute is required. */
    @Message("Required.")
    String attributeRequired();

    /**
     * Item in the list of facts below an attribute description. {capability} is the name of the capability the attribute
     * references (e.g. "org.wildfly.data-source").
     */
    @Message("References the capability <code>{capability}</code>.")
    SafeHtml attributeCapabilityReference(String capability);

    /** Item in the list of facts below an attribute description: the attribute supports expressions like ${a:b}. */
    @Message("Supports expressions.")
    String attributeSupportsExpressions();

    /** Item in the list of facts below an attribute description. {unit} is the unit name from the model (e.g. "SECONDS"). */
    @Message("Uses <em>{unit}</em> as unit.")
    SafeHtml attributeUnit(String unit);

    /** Item in the list of facts below an attribute description. {value} is the default value of the attribute. */
    @Message("Defaults to <em>{value}</em> when undefined.")
    SafeHtml attributeDefault(String value);

    /**
     * Item in the list of facts below an attribute description. {attributes} is a list of attribute names (e.g.
     * "path, relative-to") which must be defined as well.
     */
    @Message("Requires <code>{attributes}</code>")
    SafeHtml attributeRequires(String attributes);

    /**
     * Item in the list of facts below an attribute description. {attributes} is a list of attribute names (e.g.
     * "path, relative-to") which must not be defined together with this attribute.
     */
    @Message("Mutually exclusive to <code>{attributes}</code>")
    SafeHtml attributeAlternatives(String attributes);

    /** Item in the list of facts below an attribute description: what a modification of the attribute requires. */
    @Message("A modification requires a restart of all services, but does not require a full JVM restart.")
    String restartAllServices();

    /** Item in the list of facts below an attribute description: what a modification of the attribute requires. */
    @Message("A modification requires a full JVM restart.")
    String restartJvm();

    /** Item in the list of facts below an attribute description: what a modification of the attribute requires. */
    @Message("A modification doesn''t require a restart.")
    String restartNoServices();

    /** Item in the list of facts below an attribute description: what a modification of the attribute requires. */
    @Message("A modification requires a restart of services, associated with the attribute''s resource, "
            + "but does not require a restart of all services or a full JVM restart.")
    String restartResourceServices();

    /**
     * Shown between a path and the path it is relative to, e.g. "log/server.log  relative to  jboss.server.base.dir". Both
     * values are rendered as separate elements before and after this text.
     */
    @Message("relative to")
    String relativeTo();

    // ------------------------------------------------------ access type and storage

    /** Tooltip of the icon for attributes that can be read and written (column "Access" in the attributes table). */
    @Message("read-write")
    String accessTypeReadWrite();

    /** Tooltip of the icon for attributes that can only be read (column "Access" in the attributes table). */
    @Message("read-only")
    String accessTypeReadOnly();

    /** Tooltip of the icon for metric attributes (column "Access" in the attributes table). */
    @Message("metric")
    String accessTypeMetric();

    /** Tooltip of the icon for attributes stored in the configuration (column "Storage" in the attributes table). */
    @Message("Configuration")
    String storageConfiguration();

    /** Tooltip of the icon for attributes that only exist at runtime, in memory (column "Storage" in the attributes table). */
    @Message("Memory")
    String storageRuntime();

    // ------------------------------------------------------ resources

    /** Name of the root resource of the management model, used as header and in the model browser tree. */
    @Message("Management Model")
    String managementModel();

    /** Title of the empty state shown if no page is registered for a resource. */
    @Message("Resource not found")
    String resourceNotFound();

    // ------------------------------------------------------ model graph indicator

    /** Heading of the menu of the model graph indicator in the masthead. */
    @Message("Model graph")
    String modelGraph();

    /** Status in the menu of the model graph indicator if the model graph tools are available. */
    @Message("Model graph tools are available.")
    String modelGraphAvailable();

    /** Status in the menu of the model graph indicator if the model graph tools are not available. */
    @Message("Model graph tools are not available.")
    String modelGraphNotAvailable();

    /** Link in the menu of the model graph indicator. Opens a web page about the model graph tools. */
    @Message("More info")
    String moreInfo();

    // ------------------------------------------------------ attribute values and labels

    /**
     * Accessible label of the help button next to an attribute label, which opens the attribute description. {attribute}
     * is the label of the attribute (e.g. "Relative to").
     */
    @Message("{attribute} description")
    String attributeDescriptionLabel(String attribute);

    /** Tooltip of the button next to an expression, which resolves the expression. */
    @Message("Resolve expression")
    String resolveExpression();

    /** Shown instead of the value of an attribute that has no value. */
    @Message("undefined")
    String valueUndefined();

    /** Shown instead of the value of an attribute the current user is not allowed to read. */
    @Message("restricted")
    String valueRestricted();

    /** Toggle in a credential reference form item: the credential reference has no value. */
    @Message("Undefined")
    String credentialReferenceUndefined();

    /** Toggle and label of a credential reference: the credential is given as clear text. */
    @Message("Clear text")
    String credentialReferenceClearText();

    /** Toggle and label of a credential reference: the credential is taken from a credential store. */
    @Message("Credential store")
    String credentialReferenceStore();

    /** Shown in the view of a credential reference that has no value. */
    @Message("Not configured")
    String credentialReferenceNotConfigured();
}
