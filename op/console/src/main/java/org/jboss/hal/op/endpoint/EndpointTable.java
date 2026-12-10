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
package org.jboss.hal.op.endpoint;

import java.util.List;
import java.util.function.Consumer;

import org.jboss.elemento.Callback;
import org.jboss.elemento.IsElement;
import org.jboss.hal.resources.Identifiers;
import org.jboss.hal.resources.OuiaIds;
import org.patternfly.component.table.Table;
import org.patternfly.component.table.Tr;
import org.patternfly.core.OuiaSupport;
import org.patternfly.handler.SelectHandler;
import org.patternfly.icon.IconSets;

import elemental2.dom.HTMLElement;

import static org.jboss.hal.op.bootstrap.BootstrapMessages.bootstrapMsg;
import static org.jboss.hal.resources.ResourceMessages.resourceMsg;
import static org.patternfly.component.SelectionMode.single;
import static org.patternfly.component.button.Button.button;
import static org.patternfly.component.emptystate.EmptyState.emptyState;
import static org.patternfly.component.emptystate.EmptyStateFooter.emptyStateFooter;
import static org.patternfly.component.table.Table.table;
import static org.patternfly.component.table.TableText.tableText;
import static org.patternfly.component.table.Tbody.tbody;
import static org.patternfly.component.table.Td.td;
import static org.patternfly.component.table.Th.th;
import static org.patternfly.component.table.Thead.thead;
import static org.patternfly.component.table.Tr.tr;
import static org.patternfly.component.table.Wrap.fitContent;
import static org.patternfly.icon.IconSets.fas.penToSquare;
import static org.patternfly.icon.IconSets.fas.trash;
import static org.patternfly.layout.bullseye.Bullseye.bullseye;

/**
 * Table displaying management interface endpoints with single-row selection. Supports inline edit and remove actions per row,
 * and shows an empty state with an add button when no endpoints exist.
 */
class EndpointTable implements IsElement<HTMLElement>, OuiaSupport<HTMLElement, EndpointTable> {

    private final Table table;
    private final Tr emptyRow;
    private final Consumer<Endpoint> update;
    private final Consumer<Endpoint> delete;

    EndpointTable(Callback create, Consumer<Endpoint> update, Consumer<Endpoint> delete) {
        emptyRow = tr(Identifiers.ENDPOINT_EMPTY)
                .addItem(td().colSpan(4)
                        .add(bullseye()
                                .add(emptyState()
                                        .icon(IconSets.fas.ban())
                                        .text(bootstrapMsg().noEndpoints())
                                        .headingLevel(2)
                                        .addFooter(emptyStateFooter()
                                                .add(button().link().text(bootstrapMsg().addEndpoint())
                                                        .ouiaId(OuiaIds.ENDPOINT_TABLE_ADD_BTN)
                                                        .onClick((event, component) -> create.call()))))));
        this.update = update;
        this.delete = delete;
        table = table()
                .ouiaId(OuiaIds.ENDPOINT_TABLE)
                .selectionMode(single)
                .addHead(thead()
                        .addRow(tr(Identifiers.ENDPOINT_THEAD)
                                .addItem(th().text(bootstrapMsg().endpointNameColumn()))
                                .addItem(th().text(bootstrapMsg().endpointUrl()))
                                .addItem(th().screenReader(resourceMsg().edit()))
                                .addItem(th().screenReader(resourceMsg().remove()))))
                .addBody(tbody());
        initOuia();
    }

    @Override
    public String ouiaComponentType() {
        return "halOP/EndpointTable";
    }

    @Override
    public EndpointTable that() {
        return this;
    }

    @Override
    public HTMLElement element() {
        return table.element();
    }

    EndpointTable onSelect(SelectHandler<Tr> handler) {
        table.onSingleSelect(handler);
        return this;
    }

    void select(String key) {
        table.select(key);
    }

    void show(List<Endpoint> endpoints) {
        if (endpoints.isEmpty()) {
            table.tbody().clear();
            table.tbody().addRow(emptyRow);
        } else {
            table.tbody().clear();
            table.tbody().addRows(endpoints, endpoint -> tr(endpoint.id)
                    .clickable()
                    .addItem(td(bootstrapMsg().endpointNameColumn()).text(endpoint.name))
                    .addItem(td(bootstrapMsg().endpointUrl()).text(endpoint.url))
                    .addItem(td(resourceMsg().edit()).action().wrap(fitContent)
                            .add(tableText()
                                    .add(button().plain().icon(penToSquare()).ariaLabel(resourceMsg().edit())
                                            .onClick((event, component) -> update.accept(endpoint)))))
                    .addItem(td(resourceMsg().remove()).action().wrap(fitContent)
                            .add(tableText()
                                    .add(button().plain().icon(trash()).ariaLabel(resourceMsg().remove())
                                            .onClick((event, component) -> delete.accept(endpoint))))));
        }
    }
}
