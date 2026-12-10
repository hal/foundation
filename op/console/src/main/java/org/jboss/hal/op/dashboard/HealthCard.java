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
package org.jboss.hal.op.dashboard;

import java.util.List;

import org.jboss.elemento.Id;
import org.jboss.hal.dmr.ModelNode;
import org.jboss.hal.dmr.Operation;
import org.jboss.hal.dmr.ResourceAddress;
import org.jboss.hal.dmr.dispatch.Dispatcher;
import org.jboss.hal.meta.AddressTemplate;
import org.jboss.hal.resources.OuiaIds;
import org.patternfly.component.Severity;
import org.patternfly.component.card.CardBody;
import org.patternfly.component.icon.Icon;

import elemental2.dom.HTMLElement;

import static org.jboss.elemento.Elements.removeChildrenFrom;
import static org.jboss.elemento.Elements.span;
import static org.jboss.hal.dmr.ModelDescriptionConstants.CHECKS;
import static org.jboss.hal.dmr.ModelDescriptionConstants.NAME;
import static org.jboss.hal.dmr.ModelDescriptionConstants.STATUS;
import static org.jboss.hal.op.dashboard.Dashboard.dashboardEmptyState;
import static org.jboss.hal.op.dashboard.DashboardMessages.dashboardMsg;
import static org.jboss.hal.ui.brick.CodeBricks.errorCode;
import static org.patternfly.component.card.Card.card;
import static org.patternfly.component.card.CardBody.cardBody;
import static org.patternfly.component.card.CardHeader.cardHeader;
import static org.patternfly.component.card.CardTitle.cardTitle;
import static org.patternfly.component.emptystate.EmptyStateBody.emptyStateBody;
import static org.patternfly.component.icon.Icon.icon;
import static org.patternfly.component.list.DataList.dataList;
import static org.patternfly.component.list.DataListCell.dataListCell;
import static org.patternfly.component.list.DataListItem.dataListItem;
import static org.patternfly.component.title.Title.title;
import static org.patternfly.icon.IconSets.fas.arrowDown;
import static org.patternfly.icon.IconSets.fas.arrowUp;
import static org.patternfly.icon.IconSets.fas.triangleExclamation;
import static org.patternfly.style.Classes.modifier;
import static org.patternfly.style.Size.xl;
import static org.patternfly.style.Status.danger;
import static org.patternfly.style.Status.success;
import static org.patternfly.style.Status.warning;

/**
 * Dashboard card displaying MicroProfile Health check results. Shows the status (UP/DOWN) of each health check from the
 * {@code /subsystem=microprofile-health-smallrye} resource. Only shown in standalone mode when the subsystem is available.
 */
class HealthCard implements DashboardCard {

    private final Dispatcher dispatcher;
    private final CardBody cardBody;
    private final HTMLElement root;

    HealthCard(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;
        this.root = card().ouiaId(OuiaIds.DASHBOARD_HEALTH_CARD)
                .addHeader(cardHeader()
                        .addTitle(cardTitle()
                                .run(ct -> ct.textDelegate().appendChild(title(2, xl, dashboardMsg().healthTitle()).element())))
                        .addActions(refreshActions()))
                .add(cardBody = cardBody())
                .element();
    }

    @Override
    public void refresh() {
        removeChildrenFrom(cardBody);

        ResourceAddress address = AddressTemplate.ofTrusted("/subsystem=microprofile-health-smallrye").resolve();
        Operation operation = new Operation.Builder(address, "check").build();
        dispatcher.execute(operation)
                .then(result -> {
                    if (result.hasDefined(CHECKS)) {
                        List<ModelNode> checks = result.get(CHECKS).asList();
                        if (!checks.isEmpty()) {
                            cardBody.add(dataList().css(modifier("grid-none"))
                                    .addItems(checks, check -> {
                                        String name = check.get(NAME).asString();
                                        String nameId = Id.build(name);
                                        return dataListItem(nameId)
                                                .addCell(dataListCell().add(span().id(nameId).text(name)))
                                                .addCell(dataListCell().alignRight().noFill()
                                                        .add(statusIcon(check)));
                                    }));
                        } else {
                            cardBody.add(dashboardEmptyState()
                                    .status(Severity.warning)
                                    .text(dashboardMsg().noChecks()));
                        }
                    } else {
                        cardBody.add(dashboardEmptyState()
                                .status(Severity.warning)
                                .text(dashboardMsg().noChecks()));
                    }
                    return null;
                })
                .catch_(error -> {
                    cardBody.add(dashboardEmptyState()
                            .status(Severity.warning)
                            .text(dashboardMsg().healthError())
                            .addBody(emptyStateBody().add(errorCode(String.valueOf(error)))));
                    return null;
                });
    }

    private Icon statusIcon(ModelNode check) {
        ModelNode status = check.get(STATUS);
        if ("UP".equals(status.asString())) {
            return icon(arrowUp()).status(success);
        } else if ("DOWN".equals(status.asString())) {
            return icon(arrowDown()).status(danger);
        } else {
            return icon(triangleExclamation()).status(warning);
        }
    }

    @Override
    public HTMLElement element() {
        return root;
    }
}
