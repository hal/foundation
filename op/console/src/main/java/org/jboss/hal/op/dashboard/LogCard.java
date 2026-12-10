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

import java.util.Iterator;
import java.util.Map;
import java.util.function.Supplier;

import org.jboss.hal.core.Notifications;
import org.jboss.hal.dmr.Operation;
import org.jboss.hal.dmr.ResourceAddress;
import org.jboss.hal.dmr.dispatch.Dispatcher;
import org.jboss.hal.meta.AddressTemplate;
import org.jboss.hal.resources.OuiaIds;
import org.patternfly.component.card.CardBody;
import org.patternfly.component.title.Title;
import org.patternfly.icon.PredefinedIcon;
import org.patternfly.layout.flex.AlignItems;
import org.patternfly.layout.flex.Flex;
import org.patternfly.layout.flex.JustifyContent;

import elemental2.dom.HTMLElement;

import static java.util.function.Function.identity;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;
import static org.jboss.elemento.Elements.div;
import static org.jboss.elemento.Elements.removeChildrenFrom;
import static org.jboss.elemento.Elements.span;
import static org.jboss.hal.core.Notification.nyi;
import static org.jboss.hal.dmr.ModelDescriptionConstants.LINES;
import static org.jboss.hal.dmr.ModelDescriptionConstants.READ_LOG_FILE;
import static org.jboss.hal.dmr.ModelDescriptionConstants.TAIL;
import static org.jboss.hal.op.dashboard.Dashboard.dashboardEmptyState;
import static org.jboss.hal.op.dashboard.DashboardMessages.dashboardMsg;
import static org.patternfly.component.Severity.warning;
import static org.patternfly.component.button.Button.button;
import static org.patternfly.component.card.Card.card;
import static org.patternfly.component.card.CardBody.cardBody;
import static org.patternfly.component.card.CardFooter.cardFooter;
import static org.patternfly.component.card.CardHeader.cardHeader;
import static org.patternfly.component.card.CardTitle.cardTitle;
import static org.patternfly.component.divider.Divider.divider;
import static org.patternfly.component.divider.DividerType.hr;
import static org.patternfly.component.emptystate.EmptyStateActions.emptyStateActions;
import static org.patternfly.component.emptystate.EmptyStateBody.emptyStateBody;
import static org.patternfly.component.emptystate.EmptyStateFooter.emptyStateFooter;
import static org.patternfly.component.title.Title.title;
import static org.patternfly.icon.IconSets.fas.circleCheck;
import static org.patternfly.icon.IconSets.fas.circleXmark;
import static org.patternfly.icon.IconSets.fas.triangleExclamation;
import static org.patternfly.layout.flex.Flex.flex;
import static org.patternfly.layout.flex.FlexItem.flexItem;
import static org.patternfly.layout.flex.SpaceItems.md;
import static org.patternfly.layout.flex.SpaceItems.sm;
import static org.patternfly.style.Classes.util;
import static org.patternfly.style.Orientation.vertical;
import static org.patternfly.style.Size.xl;
import static org.patternfly.token.Token.chartGlobalDangerColor100;
import static org.patternfly.token.Token.chartGlobalWarningColor100;
import static org.patternfly.token.Token.globalColorStatusSuccess100;

/**
 * Dashboard card that reads the last 100 lines of {@code server.log} and displays a summary of errors and warnings. Provides
 * a link to show the full log file.
 */
// TODO Include boot errors
class LogCard implements DashboardCard {

    private enum Status {
        ERROR(() -> circleXmark().attr("color", chartGlobalDangerColor100.var)),
        WARN(() -> triangleExclamation().attr("color", chartGlobalWarningColor100.var)),
        SKIP(null);

        final Supplier<PredefinedIcon> icon;

        Status(Supplier<PredefinedIcon> icon) {
            this.icon = icon;
        }

        /** The number of log entries with this status including the noun, e.g. "3 errors". */
        String text(long count) {
            return switch (this) {
                case ERROR -> dashboardMsg().errors(count);
                case WARN -> dashboardMsg().warnings(count);
                case SKIP -> "";
            };
        }

        static Status parse(final String line) {
            if (line.contains("ERROR")) {
                return Status.ERROR;
            } else if (line.contains("WARN")) {
                return Status.WARN;
            } else {
                return Status.SKIP;
            }
        }
    }

    private final Dispatcher dispatcher;
    private final Notifications notifications;
    private final Title title;
    private final CardBody cardBody;
    private final HTMLElement root;

    LogCard(Dispatcher dispatcher, Notifications notifications) {
        this.dispatcher = dispatcher;
        this.notifications = notifications;
        this.title = title(2, xl, "");
        this.root = card().ouiaId(OuiaIds.DASHBOARD_LOG_CARD).fullHeight()
                .addHeader(cardHeader()
                        .addTitle(cardTitle()
                                .run(ct -> ct.textDelegate().appendChild(title.element())))
                        .addActions(refreshActions()))
                .addBody(cardBody = cardBody().style("text-align", "center"))
                .add(divider(hr))
                .addFooter(cardFooter()
                        .add(button(dashboardMsg().showLogFile()).link().inline()
                                .ouiaId(OuiaIds.LOG_SHOW_BTN)
                                .onClick((e, c) -> notifications.send(nyi()))))
                .element();

    }

    @Override
    public HTMLElement element() {
        return root;
    }

    @Override
    public void refresh() {
        String logFile = "server.log";
        title.text(logFile);
        removeChildrenFrom(cardBody);

        ResourceAddress address = AddressTemplate.ofTrusted("subsystem=logging").append("log-file", logFile).resolve();
        Operation operation = new Operation.Builder(address, READ_LOG_FILE)
                .param(LINES, 100)
                .param(TAIL, true)
                .build();
        dispatcher.execute(operation,
                result -> {
                    Map<Status, Long> statusMap = result.asList()
                            .stream()
                            .map(node -> Status.parse(node.asString()))
                            .filter(status -> status != Status.SKIP)
                            .collect(groupingBy(identity(), counting()));
                    if (statusMap.isEmpty()) {
                        cardBody.add(flex().css(util("h-100"))
                                .justifyContent(JustifyContent.center)
                                .alignItems(AlignItems.center)
                                .spaceItems(md)
                                .add(flex().spaceItems(sm)
                                        .add(flexItem()
                                                .add(circleCheck().attr("color", globalColorStatusSuccess100.var)))
                                        .add(div().text(dashboardMsg().noErrorsOrWarnings()))));
                    } else if (statusMap.size() == 1) {
                        Map.Entry<Status, Long> entry = statusMap.entrySet().iterator().next();
                        cardBody.add(flex().css(util("h-100"))
                                .justifyContent(JustifyContent.center)
                                .alignItems(AlignItems.center)
                                .spaceItems(md)
                                .add(flex().spaceItems(sm)
                                        .add(flexItem().add(entry.getKey().icon.get()))
                                        .add(div().text(entry.getKey().text(entry.getValue())))));
                    } else {
                        Flex flex = flex().css(util("h-100"))
                                .justifyContent(JustifyContent.center)
                                .alignItems(AlignItems.center)
                                .spaceItems(md);
                        cardBody.add(flex);
                        for (Iterator<Map.Entry<Status, Long>> iterator = statusMap.entrySet().iterator();
                                iterator.hasNext(); ) {
                            Map.Entry<Status, Long> entry = iterator.next();
                            flex.add(flex().spaceItems(sm)
                                    .add(flexItem().add(entry.getKey().icon.get())));
                            flex.add(div().text(entry.getKey().text(entry.getValue())));
                            if (iterator.hasNext()) {
                                flex.add(divider(hr).orientation(vertical));
                            }
                        }
                    }
                },
                (op, error) -> cardBody.add(dashboardEmptyState()
                        .status(warning)
                        .text(dashboardMsg().logFileNotFoundTitle())
                        .addBody(emptyStateBody()
                                .add(span().html(dashboardMsg().logFileNotFound(logFile))))
                        .addFooter(emptyStateFooter()
                                .addActions(emptyStateActions()
                                        .add(button(dashboardMsg().chooseLogFile())
                                                .link()
                                                .ouiaId(OuiaIds.LOG_CHOOSE_BTN)
                                                .onClick((event, component) -> chooseLogFile()))))));
    }

    private void chooseLogFile() {
        // TODO Implement choose log file
        notifications.send(nyi());
    }
}
