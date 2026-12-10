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
package org.jboss.hal.ui.resource.form;

import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/**
 * Messages of resource forms, e.g. the form-level validation messages.
 * <p>
 * Arguments named {@code ...alternatives}, {@code requirers} or {@code others} are lists of attribute labels, already
 * formatted for the current locale (e.g. "'Path' or 'Relative to'").
 */
@MessageBundle(namespace = "hal")
public interface FormMessages {

    /** @return the singleton instance of this bundle. */
    static FormMessages formMsg() {
        return FormMessagesImpl.INSTANCE;
    }

    /**
     * Validation error if none of several required alternative attributes is defined. {alternatives} is a list of attribute
     * labels joined with "or".
     */
    @Message("One of {alternatives} must be defined.")
    String exactlyOneAlternative(String alternatives);

    /**
     * Validation error if an attribute is empty, but required by other attributes that are set. {attribute} is the label of the
     * empty attribute, {requirers} a list of attribute labels joined with "or".
     */
    @Message("{attribute} is required when {requirers} is set.")
    String requiredBy(String attribute, String requirers);

    /**
     * Validation error shown next to an empty attribute that is required by other attributes that are set. {requirers} is a
     * list of attribute labels joined with "or".
     */
    @Message("Required because {requirers} is set.")
    String requiredBecause(String requirers);

    /**
     * Validation error if more than one of several mutually exclusive attributes is set. {alternatives} is a list of attribute
     * labels joined with "or".
     */
    @Message("Only one of {alternatives} may be set at the same time.")
    String notMoreThanOneAlternative(String alternatives);

    /**
     * Validation error shown next to an attribute that is set together with mutually exclusive attributes. {others} is a list
     * of attribute labels joined with "and".
     */
    @Message("Mutually exclusive with {others}.")
    String mutuallyExclusive(String others);

    /**
     * An attribute label in quotes, used in the lists of attribute labels of the validation messages above. {label} is the
     * label derived from the attribute name (e.g. "Relative to").
     */
    @Message("''{label}''")
    String quotedLabel(String label);

    /** Validation error shown below an empty required attribute. {attribute} is the label of the attribute. */
    @Message("{attribute} is a required attribute.")
    String requiredAttribute(String attribute);

    /** Description of the alert shown if a form has more than one validation error. */
    @Message("Please fix the validation errors before saving.")
    String fixValidationErrors();

    /** Validation error if the value of an expression attribute is not a valid expression like ${foo:bar}. */
    @Message("The value is not a valid expression.")
    String invalidExpression();

    /**
     * Validation error if the value of a numeric attribute is not a number. {type} is the technical name of the numeric type
     * (e.g. INT, LONG, DOUBLE).
     */
    @Message("The value is not a number. Only values of type {type} are allowed.")
    String notANumber(String type);

    /**
     * Validation error if the value of a numeric attribute is out of range. {min} and {max} are the allowed minimum and
     * maximum values in the same format the user enters them.
     */
    @Message("The value is out of range. The value must be >= {min} and <= {max}.")
    String outOfRange(String min, String max);

    // ------------------------------------------------------ controls

    /** Tooltip of the button that switches an attribute from the normal input to an input for expressions. */
    @Message("Switch to expression mode")
    String switchToExpressionMode();

    /** Tooltip of the button that switches an attribute from the expression input back to the normal input. */
    @Message("Switch to native mode")
    String switchToNativeMode();

    /**
     * Text of the menu item in a typeahead that adds a new item (e.g. a new resource) using the entered value. {value} is the
     * text the user entered.
     */
    @Message("Add \"{value}\"...")
    String addNewItem(String value);

    /** Placeholder of the input for key-value map attributes. "key" and "value" may be translated. */
    @Message("key=value")
    String keyValuePlaceholder();

    /** Helper text below the input for key-value map attributes. */
    @Message("Use <key>=<value> to add new entries.")
    String keyValueHelp();

    /** Warning below an attribute whose type isn't supported by the form. {type} is the technical type of the attribute. */
    @Message("The type of this attribute is not yet supported: {type}")
    String unsupportedType(String type);

    /** Title of the dialog to add an entry to a list attribute. {attribute} is the label of the attribute. */
    @Message("Add {attribute}")
    String addEntryTitle(String attribute);

    /** Title of the dialog to edit an entry of a list attribute. {attribute} is the label of the attribute. */
    @Message("Edit {attribute}")
    String editEntryTitle(String attribute);

    /** Title of the error notification if no resources can provide a referenced capability. */
    @Message("No provider points")
    String noProviderPointsTitle();

    /** Description of the error notification if no resources can provide a referenced capability. {capability} is its name. */
    @Message("No provider points found for {capability}.")
    String noProviderPoints(String capability);
}
