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
package org.jboss.hal.model;

import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/**
 * Messages of the model module: labels of the predefined filter values in {@link org.jboss.hal.model.filter}.
 */
@MessageBundle(namespace = "hal")
public interface ModelMessages {

    /** @return the singleton instance of this bundle. */
    static ModelMessages modelMsg() {
        return ModelMessagesImpl.INSTANCE;
    }

    /** Filter value for attributes that can be read and written. */
    @Message("Read-write")
    String accessTypeReadWrite();

    /** Filter value for attributes that can only be read. */
    @Message("Read-only")
    String accessTypeReadOnly();

    /** Filter value for metric attributes (runtime statistics). */
    @Message("Metric")
    String accessTypeMetric();

    /** Filter value for attributes stored in the persistent configuration. */
    @Message("Configuration")
    String storageConfiguration();

    /** Filter value for attributes that only exist at runtime. */
    @Message("Runtime")
    String storageRuntime();

    /** Filter value for attributes of any numeric type (int, long, double, big integer, big decimal). */
    @Message("Numeric")
    String typeNumeric();
}
