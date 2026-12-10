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
package org.jboss.hal.op.catalog;

import org.gwtproject.safehtml.shared.SafeHtml;
import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/**
 * Messages of the model catalog: a faceted search over the WildFly management model, backed by the model graph. The facet
 * values (e.g. read-write, configuration, true) are values of the management model and are not translated.
 */
@MessageBundle(namespace = "hal")
public interface CatalogMessages {

    /** @return the singleton instance of this bundle. */
    static CatalogMessages catalogMsg() {
        return CatalogMessagesImpl.INSTANCE;
    }

    // ------------------------------------------------------ welcome

    /** Title of the welcome text of the model catalog. */
    @Message("Model catalog")
    String welcomeTitle();

    /** Introduction of the welcome text. */
    @Message("The model catalog lets you explore the complete WildFly management model. It indexes all resources, "
            + "attributes, operations, and capabilities across the entire management tree and makes them searchable with "
            + "faceted filters.")
    String welcomeIntro();

    /** Heading of the "getting started" section of the welcome text. */
    @Message("Getting started")
    String gettingStartedTitle();

    /** Text of the "getting started" section of the welcome text. */
    @Message("Select a type from the sidebar to browse a specific category, or enter a search term in the toolbar to find "
            + "entries by name or address. You can also combine type selection with facet filters to narrow down results.")
    String gettingStarted();

    /** Heading of the section that explains the types of catalog entries. */
    @Message("Types")
    String typesTitle();

    /** Explanation of the type "resources". {address} is an example of a resource address. */
    @Message("<strong>Resources</strong> — addressable nodes in the management tree. Each resource has a unique address "
            + "(e.g. {address}) and can be a singleton or a regular resource. Resources "
            + "may declare capabilities that other parts of the model can reference.")
    SafeHtml typeResources(String address);

    /**
     * Explanation of the type "attributes". {stringType}, {intType} and {booleanType} are data types, {readWrite}, {readOnly} and
     * {metric} access types, and {configuration} and {runtime} storage modes of the management model.
     */
    @Message("<strong>Attributes</strong> — configuration and runtime properties of resources. Attributes have a data type "
            + "({stringType}, {intType}, {booleanType}, etc.), an access type ({readWrite}, {readOnly}, or {metric}), and a storage mode "
            + "({configuration} or {runtime}). Some attributes require a server restart when changed.")
    SafeHtml typeAttributes(String stringType, String intType, String booleanType, String readWrite, String readOnly,
            String metric, String configuration, String runtime);

    /** Explanation of the type "operations". */
    @Message("<strong>Operations</strong> — management actions that can be invoked on resources. Operations may accept "
            + "parameters and return values. Some operations are global (available on all resources), while others are "
            + "specific to a resource type.")
    SafeHtml typeOperations();

    /** Explanation of the type "capabilities". */
    @Message("<strong>Capabilities</strong> — named services or features that resources provide and other resources can "
            + "depend on. Capabilities form a dependency graph across the management model.")
    SafeHtml typeCapabilities();

    /** Heading of the section that explains the facet filters. */
    @Message("Filters")
    String filtersTitle();

    /** Text of the section that explains the facet filters. */
    @Message("Use the facet filters in the sidebar to refine your search. Available filters depend on the selected type. "
            + "Common filters include stability level and deprecation status. Type-specific filters let you narrow by data "
            + "type, access type, storage mode, restart requirements, and more.")
    String filters();

    /** Heading of the section that explains the verification on the server. Same text as the toolbar button. */
    @Message("Verify on server")
    String verifyOnServerTitle();

    /**
     * Text of the section that explains the verification on the server. "Verify on server" is the label of the toolbar
     * button and must match {@code verifyOnServer}.
     */
    @Message("The catalog draws its data from the model graph database, which describes the full management model "
            + "independent of any running server. Click \"Verify on server\" in the toolbar to cross-reference catalog "
            + "entries with the connected WildFly instance. This turns catalog links into live navigation:")
    String verifyOnServerIntro();

    /** List item in the section about the verification on the server. */
    @Message("Resources that do not exist on the server lose their clickable link and are shown as plain text.")
    String verifyMissing();

    /** List item in the section about the verification on the server. */
    @Message("Wildcard addresses are resolved against the server. When exactly one matching resource exists, the wildcard "
            + "in the link text is replaced with the actual resource name and the link points directly to it.")
    String verifySingle();

    /** List item in the section about the verification on the server. */
    @Message("When multiple matches exist, the link opens a list that lets you choose which resource to navigate to.")
    String verifyMultiple();

    /** Warning in the section about the verification on the server, shown after a warning icon. */
    @Message("This operation checks each resource address against the running server, which can involve a large number "
            + "of management operations. Depending on the size of the result set, it may take a moment to complete.")
    String verifyWarning();

    // ------------------------------------------------------ toolbar

    /** Placeholder of the search input in the toolbar. */
    @Message("Search model...")
    String searchPlaceholder();

    /** Label of the button that clears all facet filters. */
    @Message("Clear all filters")
    String clearAllFilters();

    /** Label of the button that verifies the results on the connected server. */
    @Message("Verify on server")
    String verifyOnServer();

    /** Progress text of the verify button while the results are verified. */
    @Message("Verifying resources")
    String verifyingResources();

    // ------------------------------------------------------ sidebar

    /** Label of a type in the sidebar. {type} is the type (e.g. Resources), {count} the number of matching entries. */
    @Message("{type} ({count, number})")
    String typeCount(String type, int count);

    /** Number of entries with a facet value, shown after a checkbox in the sidebar. */
    @Message("({count, number})")
    String facetCount(int count);

    /** Placeholder of the text input that filters capabilities by name. */
    @Message("Filter by name...")
    String filterByName();

    /** Header of the facets that apply to resources. */
    @Message("Resources")
    String resourceFacets();

    /** Header of the facets that apply to attributes. */
    @Message("Attributes")
    String attributeFacets();

    /** Header of the facets that apply to operations. */
    @Message("Operations")
    String operationFacets();

    /** Facet: whether the entry is deprecated. */
    @Message("Deprecated")
    String facetDeprecated();

    /** Facet: the stability level of the entry. */
    @Message("Stability")
    String facetStability();

    /** Facet: whether the resource declares a capability. */
    @Message("Declares capability")
    String facetDeclaresCapability();

    /** Facet: whether the resource is a singleton. */
    @Message("Singleton")
    String facetSingleton();

    /** Facet: whether the resource has attribute groups. */
    @Message("Has attribute groups")
    String facetHasAttributeGroups();

    /** Facet: whether the attribute has allowed values. */
    @Message("Allowed values")
    String facetAllowedValues();

    /** Facet: whether the attribute references a capability. */
    @Message("References capability")
    String facetReferencesCapability();

    /** Facet: whether the attribute supports expressions. */
    @Message("Supports expressions")
    String facetSupportsExpressions();

    /** Facet: whether the attribute is required. */
    @Message("Required")
    String facetRequired();

    /** Facet: whether the attribute is nillable. */
    @Message("Nillable")
    String facetNillable();

    /** Facet: whether the attribute has alternatives. */
    @Message("Alternatives")
    String facetAlternatives();

    /** Facet: whether the attribute requires other attributes. */
    @Message("Requires")
    String facetRequires();

    /** Facet: whether the attribute is sensitive. */
    @Message("Sensitive")
    String facetSensitive();

    /** Facet: the data type of the attribute. */
    @Message("Data Type")
    String facetDataType();

    /** Facet: the access type of the attribute. */
    @Message("Access Type")
    String facetAccessType();

    /** Facet: the storage of the attribute. */
    @Message("Storage")
    String facetStorage();

    /** Facet: the unit of the attribute. */
    @Message("Unit")
    String facetUnit();

    /** Facet: the restart requirement of the attribute. */
    @Message("Restart")
    String facetRestart();

    /** Facet: whether the operation has parameters. */
    @Message("Has parameters")
    String facetHasParameters();

    /** Facet: whether the operation has a return value. */
    @Message("Has return value")
    String facetHasReturnValue();

    /** Facet: whether the operation is global. */
    @Message("Global")
    String facetGlobal();

    /** Facet: whether the operation is read only. */
    @Message("Read only")
    String facetReadOnly();

    /** Facet: whether the operation is runtime only. */
    @Message("Runtime only")
    String facetRuntimeOnly();

    // ------------------------------------------------------ table

    /** Table column with the type of a result. */
    @Message("Type")
    String columnType();

    /** Table column with the name of a result. */
    @Message("Name")
    String columnName();

    /** Table column with the address of a resource. */
    @Message("Address")
    String columnAddress();

    /** Table column with the stability level of a result. */
    @Message("Stability")
    String columnStability();

    /** Table column that shows whether a resource is a singleton. */
    @Message("Singleton")
    String columnSingleton();

    /** Table column that shows whether a resource declares a capability. */
    @Message("Declares capability")
    String columnDeclaresCapability();

    /** Table column with the resource of an attribute or operation. */
    @Message("Resource")
    String columnResource();

    /** Table column with the data type of an attribute. */
    @Message("Data type")
    String columnDataType();

    /** Table column with the storage of an attribute. */
    @Message("Storage")
    String columnStorage();

    /** Table column with the access type of an attribute. */
    @Message("Access")
    String columnAccess();

    /** Table column that shows whether an operation has parameters. */
    @Message("Parameter")
    String columnParameter();

    /** Table column that shows whether an operation has a return value. */
    @Message("Return value")
    String columnReturnValue();

    /** Table column with the resources that declare a capability. */
    @Message("Declaring resources")
    String columnDeclaringResources();

    /** Table cell value for a boolean property that is true. */
    @Message("Yes")
    String yes();

    /** Table cell value for a boolean property that is false. */
    @Message("No")
    String no();

    /**
     * Text above the list of resources a wildcard address resolves to. {address} is the address with wildcards.
     */
    @Message("The address <strong>{address}</strong> resolves to multiple resources. Please pick a resource from the "
            + "list.")
    SafeHtml pickResource(String address);

    // ------------------------------------------------------ notifications

    /** Title of the notification shown if a wildcard address does not resolve to any resource. */
    @Message("No matching resources found")
    String noMatchingResourcesTitle();

    /** Description of the notification shown if a wildcard address does not resolve to any resource. */
    @Message("The address {address} does not resolve to any resources.")
    String noMatchingResources(String address);

    /** Title of the notification shown if an address is invalid. */
    @Message("Invalid address")
    String invalidAddressTitle();

    /** Description of the notification shown if an address is invalid. {address} is the address. */
    @Message("The address {address} is invalid.")
    String invalidAddress(String address);

    /** Title of the notification shown if all results have already been verified. */
    @Message("Verification done")
    String verificationDoneTitle();

    /** Description of the notification shown if all results have already been verified. */
    @Message("All results have already been verified.")
    String verificationDone();

    /** Title of the notification shown after the results have been verified. */
    @Message("Verification complete")
    String verificationCompleteTitle();

    /** Description of the notification shown after the results have been verified. {count} is the number of results. */
    @Message("{count, plural, one {# result verified.} other {# results verified.}}")
    String verificationComplete(int count);
}
