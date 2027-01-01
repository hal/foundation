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
package org.jboss.hal.op.observability;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;

import org.jboss.elemento.logger.Logger;
import org.jboss.elemento.router.LoadedData;
import org.jboss.elemento.router.Page;
import org.jboss.elemento.router.Parameter;
import org.jboss.elemento.router.Place;
import org.jboss.elemento.router.Route;
import org.jboss.hal.env.Environment;
import org.jboss.hal.model.observability.Meter;
import org.jboss.hal.resources.Identifiers;
import org.jboss.hal.ui.navigation.spi.NavigationConditions;
import org.patternfly.component.tabs.Tabs;

import elemental2.dom.HTMLElement;
import elemental2.dom.URLSearchParams;
import elemental2.promise.Promise;

import static elemental2.dom.DomGlobal.history;
import static elemental2.dom.DomGlobal.location;
import static org.jboss.elemento.Elements.div;
import static org.jboss.elemento.Elements.removeChildrenFrom;
import static org.jboss.elemento.Elements.setVisible;
import static org.jboss.hal.op.observability.ObservabilityMessages.observabilityMsg;
import static org.jboss.hal.resources.OuiaIds.PAGE_OBSERVABILITY;
import static org.jboss.hal.resources.OuiaIds.PAGE_OBSERVABILITY_HEADER;
import static org.jboss.hal.ui.brick.EmptyStateBricks.error;
import static org.jboss.hal.ui.brick.EmptyStateBricks.noItems;
import static org.jboss.hal.ui.brick.EmptyStateBricks.noResults;
import static org.jboss.hal.ui.filter.FilterMessages.filterMsg;
import static org.patternfly.component.Severity.danger;
import static org.patternfly.component.alert.Alert.alert;
import static org.patternfly.component.button.Button.button;
import static org.patternfly.component.content.Content.content;
import static org.patternfly.component.emptystate.EmptyState.emptyState;
import static org.patternfly.component.emptystate.EmptyStateActions.emptyStateActions;
import static org.patternfly.component.emptystate.EmptyStateFooter.emptyStateFooter;
import static org.patternfly.component.page.PageSection.pageSection;
import static org.patternfly.component.tabs.Tab.tab;
import static org.patternfly.component.tabs.TabContent.tabContent;
import static org.patternfly.component.tabs.Tabs.tabs;
import static org.patternfly.component.title.Title.title;
import static org.patternfly.icon.IconSets.fas.ban;
import static org.patternfly.icon.IconSets.fas.lock;
import static org.patternfly.style.Classes.util;
import static org.patternfly.style.Size._3xl;

/**
 * Shows the telemetry of the local-observability subsystem in two tabs: one live card per metric meter and the recent traces
 * of a deployment. Only the visible tab polls. Standalone servers only.
 */
@Dependent
@Route(Identifiers.NAV_OBSERVABILITY)
public class ObservabilityPage implements Page {

    private static final Logger logger = Logger.getLogger(ObservabilityPage.class.getName());

    private final Environment environment;
    private final NavigationConditions conditions;
    private final TelemetryClient client;
    private final TelemetryPoller poller;
    private final MeterGallery gallery;
    private final ObservabilityToolbar toolbar;
    private final TracesView tracesView;
    private final Tabs tabs;
    private final HTMLElement pageState;
    private final HTMLElement alertHolder;
    private final HTMLElement content;
    private final HTMLElement loading;
    private final HTMLElement noMetrics;
    private final HTMLElement noResults;
    private final HTMLElement loadFailed;
    private ObservabilityFilter filter;
    private MeterModal modal;
    private int request;
    private boolean active;
    private boolean loaded;

    @Inject
    public ObservabilityPage(Environment environment, NavigationConditions conditions, TelemetryClient client) {
        this.environment = environment;
        this.conditions = conditions;
        this.client = client;
        this.poller = new TelemetryPoller();
        this.gallery = new MeterGallery(this::open);
        this.filter = ObservabilityFilter.DEFAULT;
        this.toolbar = new ObservabilityToolbar(filter, this::onFilter, this::onLive, this::onRefresh);
        this.tracesView = new TracesView(client, this::clearFilters);
        this.pageState = div().element();
        this.alertHolder = div().element();
        this.content = div().element();
        this.tabs = tabs()
                .addItem(tab(ObservabilityView.METRICS.id(), observabilityMsg().metrics())
                        .addContent(tabContent().css(util("pt-md")).add(alertHolder).add(content)))
                .addItem(tab(ObservabilityView.TRACES.id(), observabilityMsg().traces())
                        .addContent(tabContent().css(util("pt-md")).add(tracesView)))
                .onSelect((event, tab, selected) -> {
                    if (selected) {
                        onView(ObservabilityView.of(tab.identifier()));
                    }
                });
        this.loading = emptyState().spinner(observabilityMsg().loading()).text(observabilityMsg().loading()).element();
        this.loadFailed = error(observabilityMsg().loadFailedTitle(), observabilityMsg().loadFailedBody()).element();
        this.noMetrics = noItems(observabilityMsg().noMetricsTitle(), observabilityMsg().noMetricsBody()).element();
        this.noResults = noResults(filterMsg().noFilterResults())
                .addFooter(emptyStateFooter()
                        .addActions(emptyStateActions()
                                .add(button(filterMsg().clearAllFilters()).link()
                                        .onClick((event, button) -> clearFilters()))))
                .element();
    }

    @Override
    public Iterable<HTMLElement> elements(Place place, Parameter parameter, LoadedData data) {
        HTMLElement header = pageSection().ouiaId(PAGE_OBSERVABILITY_HEADER).limitWidth()
                .add(content().add(title(1, _3xl, observabilityMsg().observability())))
                .element();
        HTMLElement main = pageSection().ouiaId(PAGE_OBSERVABILITY).limitWidth()
                .add(toolbar)
                .add(pageState)
                .add(tabs)
                .element();
        return List.of(header, main);
    }

    @Override
    public void attach() {
        active = true;
        loaded = false;
        poller.busy(false);
        filter = readUrl();
        toolbar.filter(filter);
        // the tabs select the initial tab when they are attached to the DOM
        tabs.initialSelection(filter.view().id());
        tabs.select(filter.view().id(), false);
        setVisible(toolbar.element(), false);
        setVisible(tabs.element(), false);
        show(loading);
        showPage(emptyState().spinner(observabilityMsg().loading()).text(observabilityMsg().loading()).element());
        access().then(access -> {
            if (active) {
                switch (access) {
                    case GRANTED -> start();
                    case DENIED -> showPage(noItems(observabilityMsg().noPermissionTitle(),
                            observabilityMsg().noPermissionBody()).icon(lock()).element());
                    default -> showPage(noItems(observabilityMsg().unavailableTitle(),
                            observabilityMsg().unavailableBody()).icon(ban()).element());
                }
            }
            return null;
        }).catch_(error -> {
            logger.error("Unable to check access to %s: %s", TelemetryClient.SUBSYSTEM, error);
            if (active) {
                showPage(error(observabilityMsg().loadFailedTitle(), observabilityMsg().loadFailedBody()).element());
            }
            return null;
        });
    }

    @Override
    public void detach() {
        active = false;
        stopMetrics();
        tracesView.stop();
        if (modal != null) {
            modal.close();
        }
    }

    private void start() {
        client.deployments().catch_(error -> {
            logger.error("Unable to read deployments: %s", error);
            return Promise.resolve(List.<String>of());
        }).then(deployments -> {
            if (active) {
                toolbar.deployments(deployments);
                if (!filter.deployment().isEmpty() && !deployments.contains(filter.deployment())) {
                    filter = filter.withDeployment("");
                    toolbar.filter(filter);
                    writeUrl();
                }
                setVisible(toolbar.element(), true);
                removeChildrenFrom(pageState);
                setVisible(tabs.element(), true);
                if (filter.view() == ObservabilityView.TRACES) {
                    tracesView.start(filter);
                } else {
                    startMetrics();
                }
            }
            return null;
        });
    }

    // ------------------------------------------------------ tabs

    /** Switches the tab: clears the name filter, stops the hidden tab and refreshes the visible one immediately. */
    private void onView(ObservabilityView view) {
        if (!active || view == filter.view()) {
            return;
        }
        filter = filter.withView(view);
        toolbar.filter(filter);
        writeUrl();
        if (view == ObservabilityView.TRACES) {
            stopMetrics();
            tracesView.start(filter);
        } else {
            tracesView.stop();
            startMetrics();
        }
    }

    /** Shows the last metrics, reads them now and then every 5 seconds. */
    private void startMetrics() {
        gallery.filter(filter);
        showState();
        refresh(true);
        poller.start(() -> refresh(false));
    }

    /** Stops polling the metrics and drops a request in flight. */
    private void stopMetrics() {
        request++;
        poller.stop();
        poller.busy(false);
    }

    // ------------------------------------------------------ filter

    private void onFilter(ObservabilityFilter changed) {
        boolean scopeChanged = !changed.deployment().equals(filter.deployment()) || changed.source() != filter.source();
        filter = changed;
        writeUrl();
        if (filter.view() == ObservabilityView.TRACES) {
            if (scopeChanged) {
                // the hidden metrics reload when their tab becomes visible
                resetMetrics();
            }
            tracesView.filter(filter);
        } else if (scopeChanged) {
            resetMetrics();
            refresh(true);
        } else {
            gallery.filter(filter);
            showState();
        }
    }

    private void resetMetrics() {
        loaded = false;
        gallery.clear();
        removeChildrenFrom(alertHolder);
        show(loading);
    }

    /** Clears the name filter (and the source on the metrics tab); keeps the scope, the tab and the all metrics switch. */
    private void clearFilters() {
        ObservabilityFilter cleared = filter.view() == ObservabilityView.METRICS
                ? ObservabilityFilter.DEFAULT.withDeployment(filter.deployment()).withShowAll(filter.showAll())
                : filter.withText("");
        toolbar.filter(cleared);
        onFilter(cleared);
    }

    /** Both tabs keep the live state; only the visible tab refreshes. */
    private void onLive(boolean live) {
        poller.live(live);
        tracesView.live(live);
        if (live && active && filter.view() == ObservabilityView.METRICS) {
            refresh(false);
        }
    }

    private void onRefresh() {
        if (filter.view() == ObservabilityView.TRACES) {
            tracesView.refresh();
        } else {
            refresh(true);
        }
    }

    private ObservabilityFilter readUrl() {
        URLSearchParams params = new URLSearchParams(location.search);
        Map<String, String> query = new HashMap<>();
        for (String name : ObservabilityFilter.PARAMETERS) {
            if (params.has(name)) {
                query.put(name, params.get(name));
            }
        }
        return ObservabilityFilter.of(query);
    }

    /** Replaces the filter parameters in the URL and keeps all other parameters. */
    private void writeUrl() {
        URLSearchParams params = new URLSearchParams(location.search);
        ObservabilityFilter.PARAMETERS.forEach(params::delete);
        filter.toQuery().forEach(params::set);
        String query = params.toString();
        // keep the router's state (the route): the router ignores popstate events without state
        history.replaceState(history.state, "", location.pathname + (query.isEmpty() ? "" : "?" + query) + location.hash);
    }

    // ------------------------------------------------------ refresh

    /** Reads the metrics; {@code force} drops a request in flight instead of waiting for it. */
    private void refresh(boolean force) {
        if (poller.busy() && !force) {
            return;
        }
        int token = ++request;
        poller.busy(true);
        client.metrics(filter).then(meters -> {
            if (active && token == request) {
                poller.busy(false);
                removeChildrenFrom(alertHolder);
                loaded = true;
                gallery.update(meters, filter);
                updateModal();
                showState();
            }
            return null;
        }).catch_(error -> {
            if (active && token == request) {
                poller.busy(false);
                logger.error("Unable to read metrics: %s", error);
                removeChildrenFrom(alertHolder);
                if (loaded) {
                    alertHolder.appendChild(alert(danger, observabilityMsg().pollFailed()).inline().element());
                } else {
                    show(loadFailed);
                }
            }
            return null;
        });
    }

    private void showState() {
        if (!loaded) {
            return;
        }
        if (!gallery.hasMeters()) {
            show(noMetrics);
        } else if (gallery.isEmpty()) {
            show(noResults);
        } else {
            show(gallery.element());
        }
    }

    private void open(String key) {
        Meter meter = gallery.meter(key);
        if (meter != null && modal == null) {
            modal = new MeterModal(meter, gallery.meters(), () -> modal = null);
            modal.open();
        }
    }

    /** Forwards the latest data to the open modal; a meter that disappeared keeps its last data. */
    private void updateModal() {
        if (modal != null) {
            Meter meter = gallery.meter(modal.key());
            if (meter != null) {
                modal.update(meter, gallery.meters());
            }
        }
    }

    // ------------------------------------------------------ access

    private enum Access {
        UNAVAILABLE, DENIED, GRANTED
    }

    private Promise<Access> access() {
        Promise<Boolean> available = environment.standalone()
                ? conditions.subsystem(TelemetryClient.SUBSYSTEM)
                : Promise.resolve(false);
        return available.then(yes -> yes
                ? client.permitted().then(permitted -> Promise.resolve(permitted ? Access.GRANTED : Access.DENIED))
                : Promise.resolve(Access.UNAVAILABLE));
    }

    /** Shows a state that replaces the toolbar and the tabs (loading, no access, unavailable). */
    private void showPage(HTMLElement element) {
        removeChildrenFrom(pageState);
        pageState.appendChild(element);
    }

    /** Shows a state of the metrics tab. */
    private void show(HTMLElement element) {
        if (content.firstElementChild != element) {
            removeChildrenFrom(content);
            content.appendChild(element);
        }
    }
}
