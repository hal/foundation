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
import java.util.function.Consumer;

import org.jboss.elemento.Id;
import org.jboss.elemento.IsElement;
import org.jboss.hal.model.observability.MetricSource;
import org.jboss.hal.ui.filter.FilterShortcut;
import org.patternfly.component.menu.MenuList;
import org.patternfly.component.menu.SingleSelect;
import org.patternfly.component.switch_.Switch;
import org.patternfly.component.textinputgroup.SearchInputGroup;
import org.patternfly.component.toolbar.ToolbarItem;

import elemental2.dom.HTMLElement;

import static org.jboss.elemento.Elements.setVisible;
import static org.jboss.hal.op.observability.ObservabilityMessages.observabilityMsg;
import static org.jboss.hal.resources.OuiaIds.PAGE_OBSERVABILITY_TOOLBAR;
import static org.jboss.hal.resources.OuiaIds.SEARCH_FILTER;
import static org.jboss.hal.resources.ResourceMessages.resourceMsg;
import static org.jboss.hal.ui.filter.FilterMessages.filterMsg;
import static org.patternfly.component.button.Button.button;
import static org.patternfly.component.menu.MenuContent.menuContent;
import static org.patternfly.component.menu.MenuItem.menuItem;
import static org.patternfly.component.menu.MenuList.menuList;
import static org.patternfly.component.menu.SingleSelect.singleSelect;
import static org.patternfly.component.menu.SingleSelectMenu.singleSelectMenu;
import static org.patternfly.component.switch_.Switch.switch_;
import static org.patternfly.component.textinputgroup.SearchInputGroup.searchInputGroup;
import static org.patternfly.component.toolbar.Toolbar.toolbar;
import static org.patternfly.component.toolbar.ToolbarContent.toolbarContent;
import static org.patternfly.component.toolbar.ToolbarGroup.toolbarGroup;
import static org.patternfly.component.toolbar.ToolbarGroupType.actionGroup;
import static org.patternfly.component.toolbar.ToolbarGroupType.filterGroup;
import static org.patternfly.component.toolbar.ToolbarItem.toolbarItem;
import static org.patternfly.icon.IconSets.fas.arrowsRotate;
import static org.patternfly.icon.IconSets.fas.magnifyingGlass;
import static org.patternfly.style.Classes.modifier;

/** Scope, source and name filters plus the live switch and refresh button of the observability page. */
final class ObservabilityToolbar implements IsElement<HTMLElement> {

    private static final String SERVER = "server";
    private static final String ALL_SOURCES = "all";

    private final Consumer<ObservabilityFilter> onFilter;
    private final SingleSelect scope;
    private final MenuList scopeList;
    private final SingleSelect source;
    private final ToolbarItem sourceItem;
    private final SearchInputGroup search;
    private final Switch allMetrics;
    private final ToolbarItem allMetricsItem;
    private final HTMLElement root;
    private ObservabilityFilter filter;

    ObservabilityToolbar(ObservabilityFilter initial, Consumer<ObservabilityFilter> onFilter, Consumer<Boolean> onLive,
            Runnable onRefresh) {
        this.filter = initial;
        this.onFilter = onFilter;

        scope = singleSelect(observabilityMsg().server())
                .add(singleSelectMenu()
                        .onSingleSelect((event, item, selected) ->
                                change(filter.withDeployment(SERVER.equals(item.identifier()) ? "" : item.identifier())))
                        .addContent(menuContent()
                                .addList(scopeList = menuList().add(menuItem(SERVER, observabilityMsg().server())))));
        source = singleSelect(observabilityMsg().allSources())
                .add(singleSelectMenu()
                        .onSingleSelect((event, item, selected) -> change(filter.withSource(MetricSource.of(item.identifier()))))
                        .addContent(menuContent()
                                .addList(menuList()
                                        .add(menuItem(ALL_SOURCES, observabilityMsg().allSources()))
                                        .add(menuItem(MetricSource.OPENTELEMETRY.id(), "OpenTelemetry"))
                                        .add(menuItem(MetricSource.MICROMETER.id(), "Micrometer")))));
        search = searchInputGroup(Id.unique())
                .ouiaId(SEARCH_FILTER)
                .icon(magnifyingGlass())
                .placeholder(filterMsg().filterByName())
                .onKeyup((event, input, value) -> change(filter.withText(value)))
                .onClear((event, input) -> change(filter.withText("")));
        search.input().apply(input -> input.autocomplete = "off");
        FilterShortcut.register(search);
        allMetrics = switch_(Id.unique(), "observability-all-metrics", initial.showAll())
                .label(observabilityMsg().allMetrics())
                .onChange((event, component, value) -> change(filter.withShowAll(value)));
        Switch live = switch_(Id.unique(), "observability-live", true)
                .label(observabilityMsg().live())
                .onChange((event, component, value) -> onLive.accept(value));

        sourceItem = toolbarItem().add(source);
        allMetricsItem = toolbarItem().add(allMetrics);
        root = toolbar().ouiaId(PAGE_OBSERVABILITY_TOOLBAR)
                .addContent(toolbarContent()
                        .addGroup(toolbarGroup(filterGroup)
                                .addItem(toolbarItem().add(scope))
                                .addItem(sourceItem)
                                .addItem(toolbarItem().css(modifier("search-filter")).add(search))
                                .addItem(allMetricsItem))
                        .addGroup(toolbarGroup(actionGroup).css(modifier("align-end"))
                                .addItem(toolbarItem().add(live))
                                .addItem(toolbarItem().add(button().plain().icon(arrowsRotate())
                                        .ariaLabel(resourceMsg().refresh())
                                        .onClick((event, button) -> onRefresh.run())))))
                .element();
        filter(initial);
    }

    @Override
    public HTMLElement element() {
        return root;
    }

    /** Replaces the deployments of the scope select. */
    void deployments(List<String> names) {
        scopeList.clear();
        scopeList.add(menuItem(SERVER, observabilityMsg().server()));
        names.forEach(name -> scopeList.add(menuItem(name, name)));
        scope.select(filter.deployment().isEmpty() ? SERVER : filter.deployment(), false);
    }

    /**
     * Shows {@code filter} without firing the filter callback. The source select and the all metrics switch are shown on
     * the metrics tab only and the search placeholder follows the tab.
     */
    void filter(ObservabilityFilter filter) {
        this.filter = filter;
        if (scopeList.contains(filter.deployment())) {
            scope.select(filter.deployment(), false);
        } else {
            scope.select(SERVER, false);
        }
        source.select(filter.source() == MetricSource.UNDEFINED ? ALL_SOURCES : filter.source().id(), false);
        if (!search.value().equals(filter.text())) {
            search.value(filter.text(), false);
        }
        boolean metrics = filter.view() == ObservabilityView.METRICS;
        if (allMetrics.value() != filter.showAll()) {
            allMetrics.value(filter.showAll(), false);
        }
        setVisible(sourceItem.element(), metrics);
        setVisible(allMetricsItem.element(), metrics);
        search.placeholder(metrics ? filterMsg().filterByName() : observabilityMsg().filterTraces());
    }

    private void change(ObservabilityFilter changed) {
        if (!changed.equals(filter)) {
            filter = changed;
            onFilter.accept(changed);
        }
    }
}
