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
package org.jboss.hal.ui.modelbrowser;

import org.gwtproject.safehtml.shared.SafeHtml;
import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/**
 * Messages of the model browser: tree toolbar, detail header, "go to resource" and the "find a resource" dialog.
 * <p>
 * Resource addresses like {@code /subsystem=datasources/data-source=ExampleDS} are technical and never translated. They're
 * passed as arguments where needed.
 */
@MessageBundle(namespace = "hal")
public interface ModelBrowserMessages {

    /** @return the singleton instance of this bundle. */
    static ModelBrowserMessages modelBrowserMsg() {
        return ModelBrowserMessagesImpl.INSTANCE;
    }

    // ------------------------------------------------------ model browser

    /** Accessible label of the splitter between the tree and the detail view of the model browser. */
    @Message("Resize")
    String resize();

    // ------------------------------------------------------ tree

    /** Tooltip of the toolbar button that selects the root resource of the model browser tree. */
    @Message("Home")
    String home();

    /** Tooltip of the toolbar button that opens the "find a resource" dialog. */
    @Message("Find a resource")
    String findResourceTooltip();

    /** Tooltip of the toolbar button that opens the "go to resource" input. */
    @Message("Go to resource")
    String gotoResourceTooltip();

    /** Tooltip of the toolbar button that collapses all nodes of the model browser tree. */
    @Message("Collapse all")
    String collapseAll();

    /** Tooltip of the back button in the model browser tree. {address} is the address of the previous resource. */
    @Message("Go back to {address}")
    String goBackTo(String address);

    /** Tooltip of the forward button in the model browser tree. {address} is the address of the next resource. */
    @Message("Go forward to {address}")
    String goForwardTo(String address);

    /** Text in the popover of a singleton resource that doesn't exist yet. */
    @Message("This resource does not yet exist.")
    String resourceDoesNotExist();

    /** Link button in the popover of a singleton resource that doesn't exist yet. Opens the dialog to add the resource. */
    @Message("Add resource")
    String addResource();

    // ------------------------------------------------------ detail

    /**
     * Header of the model browser detail view if a folder of singleton resources is selected. {name} is the resource type
     * (e.g. "service").
     */
    @Message("Singleton child resources of <code>{name}</code>")
    SafeHtml singletonChildResourcesOf(String name);

    /**
     * Header of the model browser detail view if a folder of resources is selected. {name} is the resource type (e.g.
     * "data-source").
     */
    @Message("Child resources of <code>{name}</code>")
    SafeHtml childResourcesOf(String name);

    // ------------------------------------------------------ go to resource

    /** Placeholder of the input to enter the address of a resource to go to. */
    @Message("Goto resource")
    String gotoResourcePlaceholder();

    /** Shown below the "go to resource" input if the address contains wildcards, followed by a list of matching resources. */
    @Message("The address you entered contains wildcards. Please select a resource from the list below.")
    String addressContainsWildcards();

    // ------------------------------------------------------ find resource

    /** Title of the dialog to find a resource in the management model. */
    @Message("Find a resource")
    String findResourceTitle();

    /** Label of the input with the search term in the "find a resource" dialog. */
    @Message("Name")
    String nameLabel();

    /** Validation error if the search term in the "find a resource" dialog is empty. */
    @Message("Must not be empty")
    String mustNotBeEmpty();

    /** Label of the input with the address where the search starts in the "find a resource" dialog. */
    @Message("Root")
    String rootLabel();

    /** Helper text of the root input if the search is limited to the selected resource. */
    @Message("Search is limited to this resource and its children.")
    String rootScoped();

    /** Helper text of the root input if the search is not limited to a resource. */
    @Message("Leave empty to search the whole model.")
    String rootUnscoped();

    /** Label of the text area with the resource addresses to exclude from the search in the "find a resource" dialog. */
    @Message("Exclude")
    String excludeLabel();

    /** Helper text of the text area with the resource addresses to exclude from the search. */
    @Message("Enter resource addresses to exclude (separated by line breaks)")
    String excludeHelp();

    /** Label of the radio group that selects which part of a resource address to search in. */
    @Message("Scope")
    String scopeLabel();

    /** Title and accessible label of the help popover of the scope radio group. */
    @Message("Where to search")
    String scopeHelp();

    /** Scope radio button and term in the scope help: search anywhere in the resource address. */
    @Message("Address")
    String scopeAddress();

    /** Description of the "Address" scope in the scope help, followed by an example. */
    @Message("Search anywhere in the resource address")
    String scopeAddressDescription();

    /** Scope radio button and term in the scope help: search in the resource type (the key of the last segment). */
    @Message("Type")
    String scopeType();

    /** Description of the "Type" scope in the scope help, followed by an example. */
    @Message("Search in the resource type")
    String scopeTypeDescription();

    /** Scope radio button and term in the scope help: search in the resource name (the value of the last segment). */
    @Message("Name")
    String scopeName();

    /** Description of the "Name" scope in the scope help, followed by an example. */
    @Message("Search in the resource name")
    String scopeNameDescription();

    /** Introduction of the examples in the scope help. "contains" refers to the comparison radio button. */
    @Message("Given comparison is ''contains'':")
    String scopeHelpIntro();

    /** Label of the radio group that selects how to compare the search term. */
    @Message("Comparison")
    String comparisonLabel();

    /** Title and accessible label of the help popover of the comparison radio group. */
    @Message("How to search")
    String comparisonHelp();

    /** Comparison radio button and term in the comparison help: the result must contain the search term. */
    @Message("contains")
    String comparisonContains();

    /** Description of the "contains" comparison in the comparison help, followed by an example. */
    @Message("The search result must contain the search term")
    String comparisonContainsDescription();

    /** Comparison radio button and term in the comparison help: the result must match the search term. */
    @Message("equals")
    String comparisonEquals();

    /** Description of the "equals" comparison in the comparison help, followed by an example. */
    @Message("The search result must match the search term")
    String comparisonEqualsDescription();

    /** Introduction of the examples in the comparison help. "Name" refers to the scope radio button. */
    @Message("Given scope is ''Name'':")
    String comparisonHelpIntro();

    /** Last paragraph of the scope and comparison help. */
    @Message("The search is case insensitive by default.")
    String caseInsensitive();

    /** Body of the empty state shown if the search found no resources. */
    @Message("No resources match the search criteria.")
    String noMatchingResources();

    /** Button that starts the search. */
    @Message("Search")
    String search();

    /** Button that stops a running search. Replaces the "Search" button while the search is running. */
    @Message("Stop")
    String stop();

    /** Accessible text of the progress indicator of the search button. */
    @Message("Search is in progress")
    String searchInProgress();

    /** Status shown while searching. {address} is the address of the resource being processed. */
    @Message("Process {address}")
    String processing(String address);

    /**
     * Status shown after the search. {matches} is the number of matching resources, {resources} the number of searched
     * resources.
     */
    @Message("Found {matches, plural, one {<strong>#</strong> match} other {<strong>#</strong> matches}} in "
            + "{resources, plural, one {<strong>#</strong> resource} other {<strong>#</strong> resources}}.")
    SafeHtml searchResult(int matches, int resources);

    /** Status shown if the search failed. {reason} is the error message (not translated). */
    @Message("Error while searching: {reason}")
    String searchError(String reason);

    /** Used as reason in "Error while searching: {reason}" if no reason is available. */
    @Message("Unknown error")
    String unknownError();
}
