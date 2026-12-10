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
package org.jboss.hal.ui.filter;

import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/**
 * Messages of the filter components: menu toggles, menu groups and values of the multi-select filters, the filter labels
 * in toolbars, and the name search input.
 */
@MessageBundle(namespace = "hal")
public interface FilterMessages {

    /** @return the singleton instance of this bundle. */
    static FilterMessages filterMsg() {
        return FilterMessagesImpl.INSTANCE;
    }

    // ------------------------------------------------------ filter names

    /**
     * Name of the status filter (required, deprecated, expressions, ...). Used as text of the filter menu toggle and as
     * category of the active filter labels in toolbars.
     */
    @Message("Status")
    String status();

    /**
     * Name of the mode filter (storage and access type of attributes). Used as text of the filter menu toggle and as
     * category of the active filter labels in toolbars.
     */
    @Message("Mode")
    String mode();

    /**
     * Name of the type filter (value types of attributes). Used as text of the filter menu toggle and as category of the
     * active filter labels in toolbars.
     */
    @Message("Type")
    String type();

    /**
     * Name of the signature filter (parameters and return value of operations). Used as text of the filter menu toggle and
     * as category of the active filter labels in toolbars.
     */
    @Message("Signature")
    String signature();

    // ------------------------------------------------------ menu groups

    /** Heading of the menu group with the storage values (configuration, runtime) in the mode filter. */
    @Message("Storage")
    String storageGroup();

    /** Heading of the menu group with the access type values (read-write, read-only, metric) in the mode filter. */
    @Message("Access type")
    String accessTypeGroup();

    /** Heading of the menu group with the values "Required" and "Optional" in the status filter. */
    @Message("Required")
    String requiredGroup();

    /** Heading of the menu group with the values "Deprecated" and "Not deprecated" in the status filter. */
    @Message("Deprecated")
    String deprecatedGroup();

    /** Heading of the menu group with the values "Parameters" and "No parameters" in the signature filter. */
    @Message("Parameters")
    String parametersGroup();

    /** Heading of the menu group with the values "Return value" and "No return value" in the signature filter. */
    @Message("Return value")
    String returnValueGroup();

    // ------------------------------------------------------ values

    /** Filter value (menu item and label) for attributes that have a value. */
    @Message("Defined")
    String defined();

    /** Filter value (menu item and label) for attributes that have no value. */
    @Message("Undefined")
    String undefined();

    /** Filter value (menu item and label) for required attributes. */
    @Message("Required")
    String required();

    /** Filter value (menu item and label) for optional attributes. */
    @Message("Optional")
    String optional();

    /** Filter value (menu item and label) for deprecated attributes or operations. */
    @Message("Deprecated")
    String deprecated();

    /** Filter value (menu item and label) for attributes or operations that are not deprecated. */
    @Message("Not deprecated")
    String notDeprecated();

    /** Filter value (menu item and label) for attributes that support expressions. */
    @Message("Expressions allowed")
    String expressionsAllowed();

    /** Filter value (menu item and label) for attributes that don't support expressions. */
    @Message("No expressions allowed")
    String noExpressionsAllowed();

    /** Filter value (menu item and label) for operations with parameters. */
    @Message("Parameters")
    String parameters();

    /** Filter value (menu item and label) for operations without parameters. */
    @Message("No parameters")
    String noParameters();

    /** Filter value (menu item and label) for operations with a return value. */
    @Message("Return value")
    String returnValue();

    /** Filter value (menu item and label) for operations without a return value. */
    @Message("No return value")
    String noReturnValue();

    // ------------------------------------------------------ misc

    /** Default placeholder of the search input that filters items by name. */
    @Message("Filter by name")
    String filterByName();

    /**
     * Placeholder of a search input that can be focused with the "/" keyboard shortcut. {placeholder} is the original
     * placeholder (e.g. "Filter by name").
     */
    @Message("{placeholder} (press /)")
    String shortcutPlaceholder(String placeholder);

    /** Link button in toolbars and empty states that removes all active filters. */
    @Message("Clear all filters")
    String clearAllFilters();

    /** Link button in toolbars that saves the active filters. */
    @Message("Save filter")
    String saveFilter();

    /** Body of the empty state shown when no items match the active filters. */
    @Message("No results match the filter criteria. Clear all filters and try again.")
    String noFilterResults();
}
