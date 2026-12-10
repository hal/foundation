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
package org.jboss.hal.core;

import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/**
 * Messages of the core module: notifications sent by {@link CrudOperations} and {@link Notification}.
 * <p>
 * In the CRUD messages, {@code resource} is the resource type label derived from the management model followed by the
 * resource name, e.g. "Data Source ExampleDS". It is not translated.
 */
@MessageBundle(namespace = "hal")
public interface CoreMessages {

    /** @return the singleton instance of this bundle. */
    static CoreMessages coreMsg() {
        return CoreMessagesImpl.INSTANCE;
    }

    // ------------------------------------------------------ add

    /** Title of the notification shown after a resource has been added. */
    @Message("Resource added")
    String resourceAddedTitle();

    /** Description of the notification shown after a resource has been added. {resource} is the resource type and name. */
    @Message("{resource} has been successfully added.")
    String resourceAdded(String resource);

    /** Title of the notification shown when adding a resource failed. */
    @Message("Failed to add resource")
    String addFailedTitle();

    /** Description of the notification shown when adding a resource failed. {resource} is the resource type and name. */
    @Message("An error occurred while adding {resource}.")
    String addFailed(String resource);

    // ------------------------------------------------------ update

    /** Title of the notification shown after a resource has been updated. */
    @Message("Update successful")
    String resourceUpdatedTitle();

    /** Description of the notification shown after a resource has been updated. {resource} is the resource type and name. */
    @Message("{resource} has been successfully updated.")
    String resourceUpdated(String resource);

    /** Title of the notification shown when updating a resource failed. */
    @Message("Failed to update resource")
    String updateFailedTitle();

    /** Description of the notification shown when updating a resource failed. {resource} is the resource type and name. */
    @Message("An error occurred while updating {resource}.")
    String updateFailed(String resource);

    /** Title of the warning shown when a resource was saved without changes. */
    @Message("Not modified")
    String notModifiedTitle();

    /** Description of the warning shown when a resource was saved without changes. {resource} is the resource type and name. */
    @Message("{resource} has not been modified.")
    String notModified(String resource);

    // ------------------------------------------------------ read

    /** Title of the notification shown when reading a resource failed. */
    @Message("Failed to read resource")
    String readFailedTitle();

    /** Description of the notification shown when reading a resource failed. {resource} is the resource type and name. */
    @Message("An error occurred while reading {resource}.")
    String readFailed(String resource);

    // ------------------------------------------------------ delete

    /** Title of the notification shown after a resource has been deleted. */
    @Message("Resource deleted")
    String resourceDeletedTitle();

    /** Description of the notification shown after a resource has been deleted. {resource} is the resource type and name. */
    @Message("{resource} has been successfully deleted.")
    String resourceDeleted(String resource);

    /** Title of the notification shown when deleting a resource failed. */
    @Message("Failed to delete resource")
    String deleteFailedTitle();

    /** Description of the notification shown when deleting a resource failed. {resource} is the resource type and name. */
    @Message("An error occurred while deleting {resource}.")
    String deleteFailed(String resource);

    // ------------------------------------------------------ misc

    /**
     * Used in CRUD notifications instead of the resource type and name, if the resource address has no type (e.g. the
     * root resource of the management model).
     */
    @Message("Management model")
    String managementModel();

    /** Title of the notification shown when the user triggers a feature that has not been implemented yet. */
    @Message("Not yet implemented")
    String notYetImplementedTitle();

    /** Description of the notification shown when the user triggers a feature that has not been implemented yet. */
    @Message("This feature is not yet implemented")
    String notYetImplemented();
}
