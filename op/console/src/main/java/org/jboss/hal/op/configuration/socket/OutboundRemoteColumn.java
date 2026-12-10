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
package org.jboss.hal.op.configuration.socket;

import jakarta.enterprise.context.Dependent;

import org.jboss.hal.resources.Identifiers;
import org.jboss.hal.ui.finder.ColumnProvider;
import org.patternfly.extension.finder.FinderColumn;

import static org.jboss.hal.op.configuration.ConfigurationMessages.configurationMsg;
import static org.jboss.hal.op.configuration.socket.SocketBindingColumns.socketBindingColumn;

/** Finder column that lists remote-destination outbound socket bindings within a socket binding group. */
@Dependent
public class OutboundRemoteColumn implements ColumnProvider {

    public static final String ID = Identifiers.SOCKET_BINDING_OUTBOUND_REMOTE;

    @Override
    public String identifier() {
        return ID;
    }

    @Override
    public FinderColumn get() {
        return socketBindingColumn(ID, configurationMsg().outboundRemote());
    }
}
