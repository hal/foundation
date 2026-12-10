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

import java.util.ArrayList;
import java.util.List;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;

import org.jboss.elemento.router.LoadData;
import org.jboss.elemento.router.LoadedData;
import org.jboss.elemento.router.Page;
import org.jboss.elemento.router.Parameter;
import org.jboss.elemento.router.Place;
import org.jboss.elemento.router.Route;
import org.jboss.hal.core.Notifications;
import org.jboss.hal.dmr.Operation;
import org.jboss.hal.dmr.ResourceAddress;
import org.jboss.hal.dmr.dispatch.Dispatcher;
import org.jboss.hal.env.Environment;
import org.jboss.hal.meta.AddressTemplate;
import org.jboss.hal.meta.MetadataRepository;
import org.jboss.hal.meta.StatementContext;
import org.jboss.hal.model.deployment.Deployments;
import org.patternfly.layout.flex.FlexItem;

import elemental2.dom.HTMLElement;
import elemental2.promise.Promise;

import static java.util.Arrays.asList;
import static org.jboss.hal.dmr.ModelDescriptionConstants.READ_RESOURCE_OPERATION;
import static org.jboss.hal.resources.OuiaIds.PAGE_DASHBOARD;
import static org.jboss.hal.resources.OuiaIds.PAGE_DASHBOARD_HEADER;
import static org.jboss.hal.ui.UIContext.uic;
import static org.patternfly.component.content.Content.content;
import static org.patternfly.component.page.PageSection.pageSection;
import static org.patternfly.component.title.Title.title;
import static org.patternfly.layout.flex.Direction.column;
import static org.patternfly.layout.flex.Flex.flex;
import static org.patternfly.layout.flex.FlexShorthand._1;
import static org.patternfly.layout.flex.Gap.md;
import static org.patternfly.layout.grid.Grid.grid;
import static org.patternfly.layout.grid.GridItem.gridItem;
import static org.patternfly.style.Size._3xl;

/**
 * The main dashboard page of the halOP console, routed to {@code /}. Displays a grid of dashboard cards showing server
 * overview, status, runtime information, deployments, documentation links, log summaries, and (if available) MicroProfile
 * Health checks.
 */
@Dependent
@Route("/")
public class DashboardPage implements Page {

    /**
     * Returns a data loader that checks whether the MicroProfile Health subsystem is available. The result is used to
     * conditionally show the {@link HealthCard}.
     */
    public static LoadData<Boolean> checkHealth() {
        return (place, parameter) -> {
            ResourceAddress address = AddressTemplate.ofTrusted("/subsystem=microprofile-health-smallrye").resolve();
            Operation operation = new Operation.Builder(address, READ_RESOURCE_OPERATION).build();
            return uic().dispatcher().execute(operation, false)
                    .then(result -> Promise.resolve(true))
                    .catch_(error -> Promise.resolve(false));
        };
    }

    private final Environment environment;
    private final StatementContext statementContext;
    private final Dispatcher dispatcher;
    private final MetadataRepository metadataRepository;
    private final Deployments deployments;
    private final Notifications notifications;
    private final List<DashboardCard> cards;

    @Inject
    public DashboardPage(Environment environment,
            StatementContext statementContext,
            Dispatcher dispatcher,
            MetadataRepository metadataRepository,
            Deployments deployments,
            Notifications notifications) {
        this.environment = environment;
        this.statementContext = statementContext;
        this.dispatcher = dispatcher;
        this.metadataRepository = metadataRepository;
        this.deployments = deployments;
        this.notifications = notifications;
        this.cards = new ArrayList<>();
    }

    @Override
    public Iterable<HTMLElement> elements(Place place, Parameter parameter, LoadedData data) {
        Boolean healthAvailable = data.get();
        DashboardCard deploymentCard = new DeploymentCard(environment, deployments);
        DashboardCard documentationCard = new DocumentationCard(environment);
        DashboardCard healthCard = new HealthCard(dispatcher);
        DashboardCard logCard = new LogCard(dispatcher, notifications);
        DashboardCard overviewCard = new OverviewCard(environment, statementContext, dispatcher, metadataRepository);
        DashboardCard runtimeCard = new RuntimeCard(statementContext, dispatcher, metadataRepository);
        DashboardCard statusCard = new StatusCard(environment, statementContext, dispatcher, metadataRepository);

        if (environment.standalone()) {
            cards.addAll(asList(
                    deploymentCard,
                    documentationCard,
                    logCard,
                    overviewCard,
                    runtimeCard,
                    statusCard));
            if (healthAvailable) {
                cards.add(healthCard);
            }
        } else {
            cards.addAll(asList(
                    deploymentCard,
                    documentationCard,
                    overviewCard,
                    runtimeCard,
                    statusCard));
        }

        HTMLElement header = pageSection().ouiaId(PAGE_DASHBOARD_HEADER).limitWidth()
                // product name: not translated
                .add(content().add(title(1, _3xl).text("WildFly Application Server")))
                .element();
        HTMLElement dashboard = pageSection().ouiaId(PAGE_DASHBOARD).limitWidth()
                .add(grid().gutter().run(grid -> {
                            if (environment.standalone()) {
                                grid
                                        .addItem(gridItem().span(12).add(overviewCard))
                                        .addItem(gridItem().span(12).add(statusCard))
                                        .addItem(gridItem().span(9).add(runtimeCard));
                                if (healthAvailable) {
                                    grid
                                            .addItem(gridItem().span(3).rowSpan(3)
                                                    .add(flex().direction(column).gap(md)
                                                            .addItem(FlexItem.flexItem().flex(_1).add(logCard))
                                                            .addItem(FlexItem.flexItem().flex(_1).add(healthCard))))
                                            .addItem(gridItem().span(9).add(deploymentCard))
                                            .addItem(gridItem().span(9).add(documentationCard));
                                } else {
                                    grid
                                            .addItem(gridItem().span(3).add(logCard))
                                            .addItem(gridItem().span(6).add(deploymentCard))
                                            .addItem(gridItem().span(6).add(documentationCard));
                                }
                            } else {
                                grid
                                        .addItem(gridItem().span(12).add(overviewCard))
                                        .addItem(gridItem().span(12).add(statusCard))
                                        .addItem(gridItem().span(12).add(runtimeCard))
                                        .addItem(gridItem().span(6).add(deploymentCard))
                                        .addItem(gridItem().span(6).add(documentationCard));
                            }
                        })
                )
                .element();
        return asList(header, dashboard);
    }

    @Override
    public void attach() {
        refresh();
    }

    private void refresh() {
        // Look up all necessary metadata for all cards here.
        // The metadata in the cards will then be read from the cache.
        metadataRepository.lookup(asList(
                AddressTemplate.ofTrusted("{domain.controller}"),
                environment.standalone()
                        ? AddressTemplate.ofTrusted("core-service=server-environment")
                        : AddressTemplate.ofTrusted("{domain.controller}/core-service=host-environment"),
                AddressTemplate.ofTrusted("{domain.controller}/core-service=platform-mbean/type=runtime")
        )).then(__ -> {
            for (DashboardCard card : cards) {
                card.refresh();
            }
            return null;
        });
    }
}
