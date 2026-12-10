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
import java.util.function.Supplier;

import org.jboss.elemento.Id;
import org.jboss.hal.env.Environment;
import org.jboss.hal.resources.OuiaIds;
import org.patternfly.layout.flex.AlignItems;
import org.patternfly.layout.flex.AlignSelf;

import elemental2.dom.HTMLElement;

import static java.util.Arrays.asList;
import static org.jboss.elemento.Elements.a;
import static org.jboss.hal.op.dashboard.DashboardMessages.dashboardMsg;
import static org.jboss.hal.resources.Urls.BROWSE_ISSUES;
import static org.jboss.hal.resources.Urls.DEVELOPER_MAILING_LIST;
import static org.jboss.hal.resources.Urls.FORUM;
import static org.jboss.hal.resources.Urls.GETTING_STARTED;
import static org.jboss.hal.resources.Urls.LATEST_NEWS;
import static org.jboss.hal.resources.Urls.WILDFLY_CATALOG;
import static org.jboss.hal.resources.Urls.WILDFLY_DOCUMENTATION;
import static org.jboss.hal.resources.Urls.WILDFLY_GUIDES;
import static org.jboss.hal.resources.Urls.WILDFLY_HOMEPAGE;
import static org.jboss.hal.resources.Urls.ZULIP_CHAT;
import static org.jboss.hal.resources.Urls.replaceVersion;
import static org.patternfly.component.card.Card.card;
import static org.patternfly.component.card.CardBody.cardBody;
import static org.patternfly.component.card.CardHeader.cardHeader;
import static org.patternfly.component.card.CardTitle.cardTitle;
import static org.patternfly.component.divider.Divider.divider;
import static org.patternfly.component.divider.DividerType.hr;
import static org.patternfly.component.list.List.list;
import static org.patternfly.component.list.ListItem.listItem;
import static org.patternfly.component.title.Title.title;
import static org.patternfly.layout.flex.Flex.flex;
import static org.patternfly.layout.flex.FlexItem.flexItem;
import static org.patternfly.layout.flex.FlexShorthand._1;
import static org.patternfly.style.Breakpoint.md;
import static org.patternfly.style.Breakpoints.breakpoints;
import static org.patternfly.style.Classes.util;
import static org.patternfly.style.Orientation.vertical;
import static org.patternfly.style.Size.xl;

/** Dashboard card with links to WildFly documentation, community resources, and help channels. Content is static. */
class DocumentationCard implements DashboardCard {

    // The ids are used to build the list item ids and must not change. The labels are resolved when the card is created.
    private static final List<DocumentationLink> GENERAL_RESOURCES = asList(
            new DocumentationLink("WildFly homepage", () -> dashboardMsg().wildFlyHomepage(), WILDFLY_HOMEPAGE),
            new DocumentationLink("WildFly documentation", () -> dashboardMsg().wildFlyDocumentation(),
                    WILDFLY_DOCUMENTATION),
            new DocumentationLink("WildFly catalog", () -> dashboardMsg().wildFlyCatalog(), WILDFLY_CATALOG),
            new DocumentationLink("Latest news", () -> dashboardMsg().latestNews(), LATEST_NEWS),
            new DocumentationLink("Browse issues", () -> dashboardMsg().browseIssues(), BROWSE_ISSUES)
    );

    private static final List<DocumentationLink> GET_HELP = asList(
            new DocumentationLink("Getting started", () -> dashboardMsg().gettingStarted(), GETTING_STARTED),
            new DocumentationLink("WildFly guides", () -> dashboardMsg().wildFlyGuides(), WILDFLY_GUIDES),
            new DocumentationLink("Join the forum", () -> dashboardMsg().joinForum(), FORUM),
            new DocumentationLink("Join Zulip chat", () -> dashboardMsg().joinZulipChat(), ZULIP_CHAT),
            new DocumentationLink("Developer mailing list", () -> dashboardMsg().developerMailingList(),
                    DEVELOPER_MAILING_LIST)
    );

    private record DocumentationLink(String id, Supplier<String> label, String url) {}

    private final HTMLElement root;

    DocumentationCard(Environment environment) {
        this.root = card().ouiaId(OuiaIds.DASHBOARD_DOCUMENTATION_CARD).fullHeight().add(flex().css(util("h-100"))
                        .alignItems(AlignItems.stretch)
                        .alignSelf(AlignSelf.stretch)
                        .addItem(flexItem().flex(_1)
                                .add(card().fullHeight().plain()
                                        .addHeader(cardHeader().addTitle(cardTitle().run(ct -> ct.textDelegate()
                                                .appendChild(title(2, xl, dashboardMsg().generalResources()).element()))))
                                        .addBody(cardBody().add(list().plain()
                                                .addItems(GENERAL_RESOURCES, nu ->
                                                        listItem(Id.build("general-resources", nu.id()))
                                                                .add(a(replaceVersion(nu.url(), environment.productVersionLink()),
                                                                        "_blank")
                                                                        .text(nu.label().get())))))))
                        .add(divider(hr).orientation(breakpoints(md, vertical)))
                        .addItem(flexItem().flex(_1)
                                .add(card().fullHeight().plain()
                                        .addHeader(cardHeader().addTitle(cardTitle().run(ct -> ct.textDelegate()
                                                .appendChild(title(2, xl, dashboardMsg().getHelp()).element()))))
                                        .addBody(cardBody().add(list().plain()
                                                .addItems(GET_HELP, nu ->
                                                        listItem(Id.build("get-help", nu.id()))
                                                                .add(a(replaceVersion(nu.url(), environment.productVersionLink()),
                                                                        "_blank")
                                                                        .text(nu.label().get()))))))))
                .element();
    }

    @Override
    public HTMLElement element() {
        return root;
    }

    @Override
    public void refresh() {
        // nop
    }
}
