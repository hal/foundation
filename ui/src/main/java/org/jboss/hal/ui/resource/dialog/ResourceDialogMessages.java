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
package org.jboss.hal.ui.resource.dialog;

import org.gwtproject.safehtml.shared.SafeHtml;
import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/**
 * Messages of the dialogs to add and delete resources and to execute operations.
 */
@MessageBundle(namespace = "hal")
public interface ResourceDialogMessages {

    /** @return the singleton instance of this bundle. */
    static ResourceDialogMessages resourceDialogMsg() {
        return ResourceDialogMessagesImpl.INSTANCE;
    }

    // ------------------------------------------------------ delete

    /** Title of the dialog to delete a resource. */
    @Message("Delete resource")
    String deleteResourceTitle();

    /** Question in the dialog to delete a resource. {name} is the name of the resource. */
    @Message("Do you really want to delete <strong>{name}</strong>?")
    SafeHtml deleteResourceQuestion(String name);

    // ------------------------------------------------------ add

    /**
     * Title of the dialog or wizard to add a resource whose name is already known. {resource} is the name of the resource
     * (e.g. "ExampleDS").
     */
    @Message("Add <code>{resource}</code>")
    SafeHtml addNamedResourceTitle(String resource);

    /**
     * Title of the dialog to add a resource. {type} is the resource type label derived from the management model (e.g.
     * "Data source").
     */
    @Message("Add {type}")
    String addTypeTitle(String type);

    /**
     * Title of the dialog to add a resource whose name is already known. {type} is the resource type label derived from
     * the management model (e.g. "Data source"), {resource} is the name of the resource (e.g. "ExampleDS").
     */
    @Message("Add {type} <code>{resource}</code>")
    SafeHtml addTypedResourceTitle(String type, String resource);

    /** Description of the wizard to add a resource. {resource} is the name of the resource. */
    @Message("Choose where to add <code>{resource}</code> and fill in the required fields.")
    SafeHtml addResourceWizardDescription(String resource);

    /** Title of the wizard step that selects the location of a new resource. */
    @Message("Select location")
    String selectLocationStep();

    /** Text of the wizard step that selects the location of a new resource. {resource} is the name of the resource. */
    @Message("Please select the location where you want to add <code>{resource}</code>.")
    SafeHtml selectLocation(String resource);

    /** Title of the wizard step that adds a resource. */
    @Message("Add resource")
    String addResourceStep();

    /** Title of the empty state shown if the selected resource has no "add" operation. */
    @Message("No add operation")
    String noAddOperationTitle();

    /** Body of the empty state shown if the selected resource has no "add" operation. {template} is its address. */
    @Message("There''s no add operation defined for <code>{template}</code>. Please select another template.")
    SafeHtml noAddOperation(String template);

    /** Description of the name attribute in the dialog to add a resource, if the server doesn't provide a description. */
    @Message("The name of the resource")
    String nameDescription();

    // ------------------------------------------------------ execute operation

    /** Primary button of the dialog to execute an operation. */
    @Message("Execute")
    String execute();

    /** Button that closes the dialog to execute an operation. */
    @Message("Close")
    String close();

    /** Title of the notification or alert shown if executing an operation failed. */
    @Message("Operation failed")
    String operationFailed();

    /** Description of the notification shown if an operation has no definition. {operation} is the operation name. */
    @Message("No operation definition found for {operation}")
    String noOperationDefinition(String operation);

    /** Title of the alert shown after an operation has been executed. */
    @Message("Operation successfully executed")
    String operationSuccessful();
}
