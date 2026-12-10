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
package org.jboss.hal.ui.resource.shell;

import org.gwtproject.safehtml.shared.SafeHtml;
import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/**
 * Messages of the resource shell (breadcrumb, tabs, data view, child resource list) and of the read-only resource views.
 */
@MessageBundle(namespace = "hal")
public interface ResourceShellMessages {

    /** @return the singleton instance of this bundle. */
    static ResourceShellMessages resourceShellMsg() {
        return ResourceShellMessagesImpl.INSTANCE;
    }

    // ------------------------------------------------------ breadcrumb

    /** Tooltip of the icon next to the resource breadcrumb that copies the resource address to the clipboard. */
    @Message("Copy address to clipboard")
    String copyAddress();

    /** Tooltip of the copy icon next to the resource breadcrumb after the address has been copied. */
    @Message("Address copied")
    String addressCopied();

    // ------------------------------------------------------ tabs

    /** Title of the tab that shows the attribute values of a resource. */
    @Message("Data")
    String dataTab();

    /** Title of the tab that shows the attribute definitions of a resource. */
    @Message("Attributes")
    String attributesTab();

    /** Title of the tab that shows the operations of a resource. */
    @Message("Operations")
    String operationsTab();

    /** Title of the tab that shows the capabilities of a resource. */
    @Message("Capabilities")
    String capabilitiesTab();

    // ------------------------------------------------------ data

    /** Title of the empty state shown if a resource has no attributes. */
    @Message("No attributes")
    String noAttributesTitle();

    /** Body of the empty state shown if a resource has no attributes. */
    @Message("This resource contains no attributes.")
    String noAttributes();

    /** Title of the empty state shown if reading a resource failed. */
    @Message("Operation failed")
    String operationFailedTitle();

    /**
     * Body of the empty state shown if reading a resource failed, followed by the error returned by the server.
     * {operation} is the name of the failed management operation (e.g. "read-resource").
     */
    @Message("Unable to view resource. Operation <code>{operation}</code> failed:")
    SafeHtml operationFailed(String operation);

    /** Link button in the empty state shown if reading a resource failed. Reads the resource again. */
    @Message("Try again")
    String tryAgain();

    /** Title of the error notification shown if no metadata was found for a resource. */
    @Message("No metadata")
    String noMetadataTitle();

    /** Description of the error notification shown if no metadata was found for a resource. */
    @Message("Unable to view resource: No metadata found!")
    String noMetadata();

    /** Title of the alert shown if saving the attributes of a resource failed. */
    @Message("Update failed")
    String updateFailed();

    // ------------------------------------------------------ data toolbar

    /** Tooltip of the toolbar button that resets the attributes of a resource. */
    @Message("Reset attributes to their initial or default value. Applied only to nillable attributes without "
            + "relationships to other attributes.")
    String resetTooltip();

    /** Tooltip of the toolbar button that switches the data view of a resource to edit mode. */
    @Message("Edit resource")
    String editResource();

    /** Tooltip of the toolbar button that shows the attributes in one flat list. */
    @Message("Switch to flat layout")
    String switchToFlatLayout();

    /** Tooltip of the toolbar button that shows the attributes in groups. */
    @Message("Switch to grouped layout")
    String switchToGroupedLayout();

    // ------------------------------------------------------ child resources

    /** Title of the empty state shown if a resource has no child resources. */
    @Message("No child resources")
    String noChildResourcesTitle();

    /** Body of the empty state shown if a resource has no child resources. */
    @Message("This resource has no child resources.")
    String noChildResources();

    /** Button of a child resource in the list of child resources. Shows the child resource. */
    @Message("View")
    String view();

    // ------------------------------------------------------ view

    /** Text of the collapsed label group with the other allowed values of an attribute. */
    @Message("Allowed values")
    String allowedValues();

    /**
     * Label next to the value of an attribute that references a capability. {count} is the number of resources that provide
     * the capability.
     */
    @Message("{count, plural, one {provided by # resource} other {provided by # resources}}")
    String providedBy(int count);

    /**
     * Shown above the list of resources that provide a capability referenced by an attribute. {value} is the attribute value,
     * {capability} the name of the capability and {count} the number of resources.
     */
    @Message("Attribute <strong>{value}</strong> references the capability<br><strong><code>{capability}</code></strong><br>"
            + "{count, plural, one {provided by <strong>#</strong> resource:} other {provided by <strong>#</strong> resources:}}")
    SafeHtml capabilityProviders(String value, String capability, int count);

    /** Link button that reveals a masked clear text credential. */
    @Message("Show")
    String showCredential();

    /** Link button that masks a revealed clear text credential again. */
    @Message("Hide")
    String hideCredential();
}
