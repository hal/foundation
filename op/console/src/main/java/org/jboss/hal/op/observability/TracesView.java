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

import org.jboss.elemento.IsElement;
import org.jboss.elemento.logger.Logger;
import org.jboss.hal.model.observability.Trace;
import org.gwtproject.event.shared.HandlerRegistration;
import org.patternfly.component.drawer.Drawer;

import elemental2.dom.DomGlobal;
import elemental2.dom.Element;
import elemental2.dom.HTMLElement;

import static org.jboss.elemento.DomGlobal.window;
import static org.jboss.elemento.Elements.div;
import static org.jboss.elemento.EventType.bind;
import static org.jboss.elemento.EventType.resize;
import static org.jboss.elemento.Elements.removeChildrenFrom;
import static org.jboss.hal.op.observability.ObservabilityMessages.observabilityMsg;
import static org.jboss.hal.ui.brick.EmptyStateBricks.error;
import static org.jboss.hal.ui.brick.EmptyStateBricks.noItems;
import static org.jboss.hal.ui.brick.EmptyStateBricks.noResults;
import static org.jboss.hal.ui.filter.FilterMessages.filterMsg;
import static org.patternfly.component.Severity.danger;
import static org.patternfly.component.alert.Alert.alert;
import static org.patternfly.component.button.Button.button;
import static org.patternfly.component.content.Content.content;
import static org.patternfly.component.content.ContentType.small;
import static org.patternfly.component.drawer.Drawer.drawer;
import static org.patternfly.component.drawer.DrawerBody.drawerBody;
import static org.patternfly.component.drawer.DrawerCloseButton.drawerCloseButton;
import static org.patternfly.component.drawer.DrawerContent.drawerContent;
import static org.patternfly.component.drawer.DrawerPanel.drawerPanel;
import static org.patternfly.component.drawer.DrawerPanelHead.drawerPanelHead;
import static org.patternfly.component.emptystate.EmptyState.emptyState;
import static org.patternfly.component.emptystate.EmptyStateActions.emptyStateActions;
import static org.patternfly.component.emptystate.EmptyStateFooter.emptyStateFooter;
import static org.patternfly.component.title.Title.title;
import static org.patternfly.style.Classes.component;
import static org.patternfly.style.Classes.main;
import static org.patternfly.style.Classes.page;
import static org.patternfly.style.Classes.section;
import static org.patternfly.style.Size.lg;

/**
 * The traces tab: the live list of a deployment's recent traces and a drawer with the waterfall of the selected trace. The
 * page starts and stops the view, so only the visible tab polls.
 */
final class TracesView implements IsElement<HTMLElement> {

    private static final Logger logger = Logger.getLogger(TracesView.class.getName());
    private static final String DRAWER_SIZE = "66%";
    private static final String SEPARATOR = " · ";
    /** The drawer never gets smaller than this; on lower screens the page scrolls a bit. */
    private static final int MIN_DRAWER_HEIGHT = 320;
    private static final String HEIGHT = "height";

    private final TelemetryClient client;
    private final TelemetryPoller poller;
    private final TraceList list;
    private final Drawer drawer;
    private final HTMLElement panelHead;
    private final HTMLElement panelBody;
    private final HTMLElement alertHolder;
    private final HTMLElement content;
    private final HTMLElement loading;
    private final HTMLElement loadFailed;
    private final HTMLElement needDeployment;
    private final HTMLElement noTraces;
    private final HTMLElement noResults;
    private final HTMLElement root;
    private ObservabilityFilter filter;
    private List<Trace> traces;
    private String openTraceId;
    private HandlerRegistration resizeHandler;
    private int request;
    private boolean active;
    private boolean loaded;

    TracesView(TelemetryClient client, Runnable onClearFilters) {
        this.client = client;
        this.poller = new TelemetryPoller();
        this.list = new TraceList(this::onSelect);
        this.filter = ObservabilityFilter.DEFAULT;
        this.traces = List.of();
        this.loading = emptyState().spinner(observabilityMsg().loading()).text(observabilityMsg().loading()).element();
        this.loadFailed = error(observabilityMsg().loadFailedTitle(), observabilityMsg().loadFailedBody()).element();
        this.needDeployment = noItems(observabilityMsg().tracesNeedDeployment(),
                observabilityMsg().tracesNeedDeploymentBody()).element();
        this.noTraces = noItems(observabilityMsg().noTraces(), observabilityMsg().noTracesBody()).element();
        this.noResults = noResults(filterMsg().noFilterResults())
                .addFooter(emptyStateFooter()
                        .addActions(emptyStateActions()
                                .add(button(filterMsg().clearAllFilters()).link()
                                        .onClick((event, button) -> onClearFilters.run()))))
                .element();

        this.alertHolder = div().element();
        this.content = div().element();
        this.panelHead = div().element();
        this.panelBody = div().element();
        this.drawer = drawer().inline()
                .addContent(drawerContent()
                        .addBody(drawerBody().add(alertHolder).add(content)))
                .addPanel(drawerPanel().resizable().defaultSize(DRAWER_SIZE)
                        .addHead(drawerPanelHead()
                                .add(panelHead)
                                .addCloseButton(drawerCloseButton()))
                        .addBody(drawerBody().add(panelBody)))
                .onToggle((event, component, expanded) -> {
                    if (!expanded) {
                        closed();
                    }
                });
        this.drawer.collapse(false);
        this.root = drawer.element();
    }

    @Override
    public HTMLElement element() {
        return root;
    }

    // ------------------------------------------------------ api

    /** Shows the traces of the filter's deployment: reads them now and then every 5 seconds. */
    void start(ObservabilityFilter filter) {
        this.filter = filter;
        active = true;
        poller.busy(false);
        reload();
        poller.start(() -> refresh(false));
    }

    /** Stops polling, drops a request in flight and closes the drawer. */
    void stop() {
        active = false;
        request++;
        poller.stop();
        close();
    }

    /** A new deployment closes the drawer and reloads the traces; a new name filter re-filters the last traces. */
    void filter(ObservabilityFilter changed) {
        boolean deploymentChanged = !changed.deployment().equals(filter.deployment());
        filter = changed;
        if (active) {
            if (deploymentChanged) {
                reload();
            } else {
                list.update(traces, filter);
                showState();
            }
        }
    }

    void live(boolean live) {
        poller.live(live);
        if (live) {
            refresh(false);
        }
    }

    /** Reads the traces now and drops a request in flight. */
    void refresh() {
        refresh(true);
    }

    // ------------------------------------------------------ refresh

    private void reload() {
        close();
        loaded = false;
        traces = List.of();
        list.update(traces, filter);
        removeChildrenFrom(alertHolder);
        if (filter.deployment().isEmpty()) {
            // traces come from deployments: no request under the server scope
            request++;
            poller.busy(false);
            show(needDeployment);
        } else {
            show(loading);
            refresh(true);
        }
    }

    /** Reads the traces; {@code force} drops a request in flight instead of waiting for it. */
    private void refresh(boolean force) {
        if (!active || filter.deployment().isEmpty() || (poller.busy() && !force)) {
            return;
        }
        int token = ++request;
        poller.busy(true);
        client.traces(filter).then(result -> {
            if (active && token == request) {
                poller.busy(false);
                removeChildrenFrom(alertHolder);
                loaded = true;
                traces = result;
                list.update(traces, filter);
                showState();
            }
            return null;
        }).catch_(error -> {
            if (active && token == request) {
                poller.busy(false);
                logger.error("Unable to read traces of %s: %s", filter.deployment(), error);
                removeChildrenFrom(alertHolder);
                if (loaded) {
                    alertHolder.appendChild(alert(danger, observabilityMsg().tracesPollFailed()).inline().element());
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
        if (!list.hasTraces()) {
            show(noTraces);
        } else if (list.isEmpty()) {
            show(noResults);
        } else {
            show(list.element());
        }
    }

    private void show(HTMLElement element) {
        if (content.firstElementChild != element) {
            removeChildrenFrom(content);
            content.appendChild(element);
        }
    }

    // ------------------------------------------------------ drawer

    /** Opens the trace in the drawer; the trace that is already open closes the drawer. */
    private void onSelect(Trace trace) {
        if (trace.traceId().equals(openTraceId)) {
            close();
        } else {
            open(trace);
        }
    }

    /** Shows a snapshot of the trace: the drawer doesn't update and keeps the trace when it leaves the list. */
    private void open(Trace trace) {
        openTraceId = trace.traceId();
        list.select(openTraceId);
        list.compact(true);
        removeChildrenFrom(panelHead);
        panelHead.appendChild(title(2, lg, TraceList.displayName(trace)).element());
        panelHead.appendChild(content(small).text(String.join(SEPARATOR, filter.deployment(),
                DetailChart.time(trace.start()), ValueFormat.millis(trace.duration()),
                observabilityMsg().spanCount(trace.spanCount()))).element());
        removeChildrenFrom(panelBody);
        panelBody.appendChild(new TraceWaterfall(trace).element());
        drawer.expand(false);
        fitHeight();
        if (resizeHandler == null) {
            resizeHandler = bind(DomGlobal.window, resize, event -> fitHeight());
        }
    }

    /**
     * Limits the open drawer to the visible part of the page, so that the trace list and the panel scroll on their own
     * instead of the page: otherwise the list moves out of view while reading span details.
     */
    private void fitHeight() {
        Element scroller = root.closest("main");
        HTMLElement pageSection = (HTMLElement) root.closest("." + component(page, main, section));
        if (scroller == null || pageSection == null) {
            return;
        }
        double top = root.getBoundingClientRect().top - scroller.getBoundingClientRect().top + scroller.scrollTop;
        double bottom = parseDouble(window.getComputedStyle(pageSection).getPropertyValue("padding-block-end"));
        double height = Math.max(MIN_DRAWER_HEIGHT, scroller.clientHeight - top - bottom);
        root.style.setProperty(HEIGHT, height + "px");
    }

    private static double parseDouble(String pixels) {
        try {
            return Double.parseDouble(pixels.replace("px", "").trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void close() {
        drawer.collapse(false);
        closed();
    }

    /** Resets the list and the panel after the drawer was collapsed, by {@link #close()} or the close button. */
    private void closed() {
        if (resizeHandler != null) {
            resizeHandler.removeHandler();
            resizeHandler = null;
        }
        root.style.removeProperty(HEIGHT);
        openTraceId = null;
        list.select("");
        list.compact(false);
        removeChildrenFrom(panelHead);
        removeChildrenFrom(panelBody);
    }
}
