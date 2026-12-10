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
package org.jboss.hal.op.configuration;

import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

import org.jboss.hal.op.configuration.socket.SocketBindingGroupColumn;
import org.jboss.hal.resources.Identifiers;
import org.jboss.hal.ui.finder.ColumnProvider;
import org.jboss.hal.ui.finder.ColumnRegistry;
import org.patternfly.extension.finder.FinderColumn;

import static org.jboss.hal.op.configuration.ConfigurationMessages.configurationMsg;
import static org.jboss.hal.ui.finder.FinderBricks.stackPreview;
import static org.patternfly.component.content.Content.content;
import static org.patternfly.component.content.ContentType.p;
import static org.patternfly.extension.finder.FinderColumn.finderColumn;
import static org.patternfly.extension.finder.FinderColumnHeader.finderColumnHeader;
import static org.patternfly.extension.finder.FinderItem.finderItem;
import static org.patternfly.layout.stack.StackItem.stackItem;

/** Top-level finder column listing the configuration categories (subsystems, interfaces, paths, etc.). */
@Dependent
public class ConfigurationColumn implements ColumnProvider {

    /** Column identifier used for registration and test IDs. */
    public static final String ID = Identifiers.CONFIGURATION_COLUMN;

    // Technical terms in the descriptions, passed as message arguments so that they're never translated
    private static final String DOMAIN_XML = "domain.xml";
    private static final String HOST_XML = "host.xml";
    private static final String STANDALONE_XML = "standalone.xml";
    private static final String LOG_DIR_PATH = "jboss.server.log.dir";
    private static final String LOG_DIR = "log";

    private final Instance<ColumnRegistry> registry;

    @Inject
    public ConfigurationColumn(Instance<ColumnRegistry> registry) {
        this.registry = registry;
    }

    @Override
    public String identifier() {
        return ID;
    }

    @Override
    public FinderColumn get() {
        return finderColumn(ID)
                .addHeader(finderColumnHeader(configurationMsg().configuration()))
                .addItem(finderItem(Identifiers.SUBSYSTEMS_ITEM, configurationMsg().subsystems())
                        .nextColumn(registry.get().column(SubsystemColumn.ID))
                        .onPreview((item, preview) ->
                                stackPreview(preview, configurationMsg().subsystems(), stack -> stack
                                        .addItem(stackItem().add(content(p).editorial().html(configurationMsg().subsystemDescription()))))))
                .addItem(finderItem(Identifiers.INTERFACES_ITEM, configurationMsg().interfaces())
                        .nextColumn(registry.get().column(InterfaceColumn.ID))
                        .onPreview((item, preview) ->
                                stackPreview(preview, configurationMsg().interfaces(), stack -> stack
                                        .addItem(stackItem()
                                                .add(content(p).editorial().html(configurationMsg().interfaceDescription1(DOMAIN_XML, HOST_XML,
                                                        STANDALONE_XML)))
                                                .add(content(p).editorial().html(configurationMsg().interfaceDescription2()))))))
                .addItem(finderItem(Identifiers.SOCKET_BINDINGS_ITEM, configurationMsg().socketBindings())
                        .nextColumn(registry.get().column(SocketBindingGroupColumn.ID))
                        .onPreview((item, preview) ->
                                stackPreview(preview, configurationMsg().socketBindings(), stack -> stack
                                        .addItem(stackItem().add(content(p).editorial().html(configurationMsg().socketBindingDescription(DOMAIN_XML,
                                                STANDALONE_XML)))))))
                .addItem(finderItem(Identifiers.PATHS_ITEM, configurationMsg().paths())
                        .nextColumn(registry.get().column(PathColumn.ID))
                        .onPreview((item, preview) ->
                                stackPreview(preview, configurationMsg().paths(), stack -> stack
                                        .addItem(stackItem()
                                                .add(content(p).editorial().html(configurationMsg().pathDescription1(DOMAIN_XML, HOST_XML, STANDALONE_XML)))
                                                .add(content(p).editorial().html(configurationMsg().pathDescription2(LOG_DIR_PATH, LOG_DIR)))))))
                .addItem(finderItem(Identifiers.SYSTEM_PROPERTIES_ITEM, configurationMsg().systemProperties())
                        .nextColumn(registry.get().column(SystemPropertyColumn.ID))
                        .onPreview((item, preview) ->
                                stackPreview(preview, configurationMsg().systemProperties(), stack -> stack
                                        .addItem(stackItem().add(content(p).editorial().html(configurationMsg().systemPropertyDescription(DOMAIN_XML,
                                                HOST_XML, STANDALONE_XML)))))));
    }
}
