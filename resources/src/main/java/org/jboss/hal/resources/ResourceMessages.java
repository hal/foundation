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
package org.jboss.hal.resources;

import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/**
 * Messages shared across resource related UI components, such as toolbars and item counts.
 */
@MessageBundle(namespace = "hal")
public interface ResourceMessages {

    /** @return the singleton instance of this bundle. */
    static ResourceMessages resourceMsg() {
        return ResourceMessagesImpl.INSTANCE;
    }

    /** Label for the button that saves changes. */
    @Message("Save")
    String save();

    /** Label for the button that cancels changes. */
    @Message("Cancel")
    String cancel();


    /** Label for buttons and menu items that add a new resource or item. */
    @Message("Add")
    String add();

    /** Label for buttons and menu items that remove a resource or item. */
    @Message("Remove")
    String remove();

    /** Label for buttons and menu items that delete a resource or item. */
    @Message("Delete")
    String delete();

    /** Label for buttons and menu items that switch a resource or item to edit mode. */
    @Message("Edit")
    String edit();

    /** Label for buttons and menu items that reload the displayed data. */
    @Message("Refresh")
    String refresh();

    /** Count of attributes, shown when all attributes are visible. */
    @Message("{count, plural, one {# attribute} other {# attributes}}")
    String attributes(int count);

    /** Count of attributes, shown when attributes are filtered. */
    @Message("{visible} / {total, plural, one {# attribute} other {# attributes}}")
    String attributesFiltered(int visible, int total);

    /** Count of resources, shown when all resources are visible. */
    @Message("{count, plural, one {# resource} other {# resources}}")
    String resources(int count);

    /** Count of resources, shown when resources are filtered. */
    @Message("{visible} / {total, plural, one {# resource} other {# resources}}")
    String resourcesFiltered(int visible, int total);

    /** Count of operations, shown when all operations are visible. */
    @Message("{count, plural, one {# operation} other {# operations}}")
    String operations(int count);

    /** Count of operations, shown when operations are filtered. */
    @Message("{visible} / {total, plural, one {# operation} other {# operations}}")
    String operationsFiltered(int visible, int total);
}
