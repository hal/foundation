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

import java.util.List;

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

import elemental2.dom.HTMLElement;
import elemental2.promise.Promise;

import static org.jboss.elemento.Elements.div;
import static org.jboss.elemento.Elements.removeChildrenFrom;
import static org.jboss.hal.op.observability.ObservabilityMessages.observabilityMsg;
import static org.jboss.hal.resources.OuiaIds.PAGE_OBSERVABILITY;
import static org.jboss.hal.resources.OuiaIds.PAGE_OBSERVABILITY_HEADER;
import static org.jboss.hal.ui.brick.EmptyStateBricks.noItems;
import static org.jboss.hal.ui.brick.EmptyStateBricks.noResults;
import static org.jboss.hal.ui.filter.FilterMessages.filterMsg;
import static org.patternfly.component.Severity.danger;
import static org.patternfly.component.alert.Alert.alert;
import static org.patternfly.component.content.Content.content;
import static org.patternfly.component.emptystate.EmptyState.emptyState;
import static org.patternfly.component.page.PageSection.pageSection;
import static org.patternfly.component.title.Title.title;
import static org.patternfly.icon.IconSets.fas.ban;
import static org.patternfly.icon.IconSets.fas.lock;
import static org.patternfly.style.Size._3xl;

/** Shows one live card per metric meter of the local-observability subsystem. Standalone servers only. */
@Dependent
@Route(Identifiers.NAV_OBSERVABILITY)
public class ObservabilityPage implements Page {

    private static final Logger logger = Logger.getLogger(ObservabilityPage.class.getName());

    private final Environment environment;
    private final NavigationConditions conditions;
    private final TelemetryClient client;
    private final TelemetryPoller poller;
    private final MeterGallery gallery;
    private final HTMLElement alertHolder;
    private final HTMLElement content;
    private ObservabilityFilter filter;
    private int request;
    private boolean active;

    @Inject
    public ObservabilityPage(Environment environment, NavigationConditions conditions, TelemetryClient client) {
        this.environment = environment;
        this.conditions = conditions;
        this.client = client;
        this.poller = new TelemetryPoller();
        this.gallery = new MeterGallery(this::open);
        this.alertHolder = div().element();
        this.content = div().element();
        this.filter = ObservabilityFilter.DEFAULT;
    }

    @Override
    public Iterable<HTMLElement> elements(Place place, Parameter parameter, LoadedData data) {
        HTMLElement header = pageSection().ouiaId(PAGE_OBSERVABILITY_HEADER).limitWidth()
                .add(content().add(title(1, _3xl, observabilityMsg().observability())))
                .element();
        HTMLElement main = pageSection().ouiaId(PAGE_OBSERVABILITY).limitWidth()
                .add(alertHolder)
                .add(content)
                .element();
        return List.of(header, main);
    }

    @Override
    public void attach() {
        active = true;
        show(emptyState().spinner(observabilityMsg().loading()).text(observabilityMsg().loading()).element());
        access().then(access -> {
            if (active) {
                switch (access) {
                    case GRANTED -> {
                        refresh();
                        poller.start(this::refresh);
                    }
                    case DENIED -> show(noItems(observabilityMsg().noPermissionTitle(),
                            observabilityMsg().noPermissionBody()).icon(lock()).element());
                    default -> show(noItems(observabilityMsg().unavailableTitle(),
                            observabilityMsg().unavailableBody()).icon(ban()).element());
                }
            }
            return null;
        });
    }

    @Override
    public void detach() {
        active = false;
        request++;
        poller.stop();
    }

    // ------------------------------------------------------ refresh

    private void refresh() {
        if (poller.busy()) {
            return;
        }
        int token = ++request;
        poller.busy(true);
        client.metrics(filter).then(meters -> {
            if (active && token == request) {
                removeChildrenFrom(alertHolder);
                render(meters);
            }
            poller.busy(false);
            return null;
        }).catch_(error -> {
            if (active && token == request) {
                logger.error("Unable to read metrics: %s", error);
                removeChildrenFrom(alertHolder);
                alertHolder.appendChild(alert(danger, observabilityMsg().pollFailed()).inline().element());
            }
            poller.busy(false);
            return null;
        });
    }

    private void render(List<Meter> meters) {
        gallery.update(meters, filter);
        if (meters.isEmpty()) {
            show(noItems(observabilityMsg().noMetricsTitle(), observabilityMsg().noMetricsBody()).element());
        } else if (gallery.isEmpty()) {
            show(noResults(filterMsg().noFilterResults()).element());
        } else {
            show(gallery.element());
        }
    }

    private void open(String key) {
        // detail modal: see task 7
    }

    // ------------------------------------------------------ states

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

    private void showNoPermissionIfNeeded() {
        if (content.firstElementChild == null || content.firstElementChild != gallery.element()) {
            // keep the unavailable state if it is already shown
            if (!content.textContent.contains(observabilityMsg().unavailableTitle())) {
                show(noItems(observabilityMsg().noPermissionTitle(), observabilityMsg().noPermissionBody())
                        .icon(lock()).element());
            }
        }
    }

    private void show(HTMLElement element) {
        if (content.firstElementChild != element) {
            removeChildrenFrom(content);
            content.appendChild(element);
        }
    }
}
