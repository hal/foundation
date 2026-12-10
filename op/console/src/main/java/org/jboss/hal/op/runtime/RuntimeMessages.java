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
package org.jboss.hal.op.runtime;

import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/** Messages of the runtime page. */
@MessageBundle(namespace = "hal")
public interface RuntimeMessages {

    /** @return the singleton instance of this bundle. */
    static RuntimeMessages runtimeMsg() {
        return RuntimeMessagesImpl.INSTANCE;
    }

    /** Title of the runtime page. */
    @Message("Runtime")
    String runtimeTitle();

    /** Placeholder text of the runtime page, which has not been implemented yet. */
    @Message("Not yet implemented!")
    String notYetImplemented();

    /** Label of the link on the runtime page that leads back to the dashboard. */
    @Message("Home")
    String home();
}
