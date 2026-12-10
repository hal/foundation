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
package org.jboss.hal.ui.resource.table;

import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/**
 * Messages of the attributes, operations and capabilities tables of a resource.
 * <p>
 * Column names are used both as table headers and as data labels of the cells (shown in the compact layout on small
 * screens).
 */
@MessageBundle(namespace = "hal")
public interface ResourceTableMessages {

    /** @return the singleton instance of this bundle. */
    static ResourceTableMessages resourceTableMsg() {
        return ResourceTableMessagesImpl.INSTANCE;
    }

    // ------------------------------------------------------ columns

    /** Column with the name of an attribute, operation or capability. */
    @Message("Name")
    String nameColumn();

    /** Column with the type of an attribute. */
    @Message("Type")
    String typeColumn();

    /** Column with the storage of an attribute (configuration or runtime). */
    @Message("Storage")
    String storageColumn();

    /** Column with the access type of an attribute (read-write, read-only, metric). */
    @Message("Access")
    String accessColumn();

    /** Column with the parameters of an operation. */
    @Message("Parameters")
    String parametersColumn();

    /** Column with the return value of an operation. */
    @Message("Return value")
    String returnValueColumn();

    /** Column with the button to execute an operation. Only visible to screen readers. */
    @Message("Execute operation")
    String executeColumn();

    /** Column which shows whether a capability is dynamic (true or false). */
    @Message("Dynamic")
    String dynamicColumn();

    /** Column with the dynamic elements of a capability name. */
    @Message("Dynamic elements")
    String dynamicElementsColumn();

    /** Column with the expand/collapse toggle of a capability. Only visible to screen readers. */
    @Message("Row expansion")
    String rowExpansionColumn();

    /** Column with the name of an attribute that references a capability. */
    @Message("Attribute")
    String attributeColumn();

    /** Column with the resources whose attributes reference a capability. */
    @Message("Resources")
    String resourcesColumn();

    // ------------------------------------------------------ operations

    /** Button in the operations table that opens the dialog to execute an operation. */
    @Message("Execute")
    String execute();

    /** Label next to the name of a global operation (an operation that every resource provides). */
    @Message("global")
    String global();

    /** Label of the switch in the operations toolbar that shows or hides global operations. */
    @Message("Show global operations")
    String showGlobalOperations();

    // ------------------------------------------------------ capabilities

    /** Title of the empty state shown if a resource provides no capabilities. */
    @Message("No capabilities")
    String noCapabilitiesTitle();

    /** Body of the empty state shown if a resource provides no capabilities. */
    @Message("This resource provides no capabilities.")
    String noCapabilities();

    /** Accessible text of the placeholder shown while the references of a capability are loaded. */
    @Message("Loading references")
    String loadingReferences();

    /** Title of the empty state shown if no attributes reference a capability. */
    @Message("No references")
    String noReferencesTitle();

    /** Body of the empty state shown if no attributes reference a capability. */
    @Message("No references found for this capability")
    String noReferences();

    /** Caption of the table with the attributes and resources that reference a capability. */
    @Message("This capability can be referenced by the following attributes and resources.")
    String referencesCaption();
}
