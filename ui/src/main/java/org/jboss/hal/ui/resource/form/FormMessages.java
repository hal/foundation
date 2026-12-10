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
}
