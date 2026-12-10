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
package org.jboss.hal.mgt;

import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/**
 * Messages of the model graph tools (MGT) module.
 */
@MessageBundle(namespace = "hal")
public interface MgtMessages {

    /** @return the singleton instance of this bundle. */
    static MgtMessages mgtMsg() {
        return MgtMessagesImpl.INSTANCE;
    }

    /** Label of the model catalog tab that shows results of all types. */
    @Message("All")
    String typeAll();

    /** Label of the model catalog tab that shows resources. */
    @Message("Resources")
    String typeResources();

    /** Label of the model catalog tab that shows attributes. */
    @Message("Attributes")
    String typeAttributes();

    /** Label of the model catalog tab that shows operations. */
    @Message("Operations")
    String typeOperations();

    /** Label of the model catalog tab that shows capabilities. */
    @Message("Capabilities")
    String typeCapabilities();

    /** Type label of a single search or catalog result that is a resource. */
    @Message("Resource")
    String typeResource();

    /** Type label of a single search or catalog result that is an attribute. */
    @Message("Attribute")
    String typeAttribute();

    /** Type label of a single search or catalog result that is an operation. */
    @Message("Operation")
    String typeOperation();

    /** Type label of a single search or catalog result that is a capability. */
    @Message("Capability")
    String typeCapability();
}
