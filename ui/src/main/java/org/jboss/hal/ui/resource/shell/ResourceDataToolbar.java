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
package org.jboss.hal.ui.resource.shell;

import org.jboss.elemento.By;
import org.jboss.elemento.Id;
import org.jboss.elemento.IsElement;
import org.jboss.hal.meta.security.ElementGuard;
import org.jboss.hal.meta.security.SecurityContext;
import org.jboss.hal.model.filter.AccessTypeAttribute;
import org.jboss.hal.model.filter.DefinedAttribute;
import org.jboss.hal.model.filter.DeprecatedAttribute;
import org.jboss.hal.model.filter.ExpressionAttribute;
import org.jboss.hal.model.filter.RequiredAttribute;
import org.jboss.hal.model.filter.StorageAttribute;
import org.jboss.hal.model.filter.TypesAttribute;
import org.jboss.hal.resources.OuiaIds;
import org.jboss.hal.ui.filter.FilterLabels;
import org.jboss.hal.ui.resource.ResolvedAttribute;
import org.jboss.hal.ui.resource.shell.ResourceData.State;
import org.patternfly.component.toolbar.Toolbar;
import org.patternfly.component.toolbar.ToolbarContent;
import org.patternfly.component.toolbar.ToolbarGroup;
import org.patternfly.component.toolbar.ToolbarItem;
import org.patternfly.core.ObservableValue;
import org.patternfly.core.OuiaSupport;
import org.patternfly.filter.Filter;

import elemental2.dom.HTMLElement;

import static org.jboss.elemento.Elements.failSafeRemoveFromParent;
import static org.jboss.elemento.Elements.setVisible;
import static org.jboss.hal.resources.ResourceMessages.resourceMsg;
import static org.jboss.hal.ui.filter.DeReDeExMultiSelect.deReDeExMultiSelect;
import static org.jboss.hal.ui.filter.FilterMessages.filterMsg;
import static org.jboss.hal.ui.filter.ItemCount.itemCount;
import static org.jboss.hal.ui.filter.NameSearchInput.nameSearchInput;
import static org.jboss.hal.ui.filter.StorageAccessTypeMultiSelect.storageAccessTypeMultiSelect;
import static org.jboss.hal.ui.filter.TypesMultiSelect.typesFilterMultiSelect;
import static org.jboss.hal.ui.resource.shell.ResourceData.State.EDIT;
import static org.jboss.hal.ui.resource.shell.ResourceData.State.VIEW;
import static org.jboss.hal.ui.resource.shell.ResourceShellMessages.resourceShellMsg;
import static org.patternfly.component.button.Button.button;
import static org.patternfly.component.toolbar.Toolbar.toolbar;
import static org.patternfly.component.toolbar.ToolbarContent.toolbarContent;
import static org.patternfly.component.toolbar.ToolbarFilterContent.toolbarFilterContent;
import static org.patternfly.component.toolbar.ToolbarFilterLabelGroup.toolbarFilterLabelGroup;
import static org.patternfly.component.toolbar.ToolbarGroup.toolbarGroup;
import static org.patternfly.component.toolbar.ToolbarGroupType.actionGroupPlain;
import static org.patternfly.component.toolbar.ToolbarGroupType.buttonGroup;
import static org.patternfly.component.toolbar.ToolbarGroupType.filterGroup;
import static org.patternfly.component.toolbar.ToolbarItem.toolbarItem;
import static org.patternfly.component.toolbar.ToolbarItemType.searchFilter;
import static org.patternfly.component.tooltip.Tooltip.tooltip;
import static org.patternfly.icon.IconSets.fas.layerGroup;
import static org.patternfly.icon.IconSets.fas.list;
import static org.patternfly.icon.IconSets.fas.penToSquare;
import static org.patternfly.icon.IconSets.fas.powerOff;
import static org.patternfly.icon.IconSets.fas.rotateRight;
import static org.patternfly.style.Classes.modifier;

/**
 * Action toolbar for the {@link ResourceData}. Provides attribute filters (name, type, status, storage, access type) and
 * context-aware action buttons that change between view mode (refresh, reset, edit) and edit mode (save, cancel). Filter
 * chips and a clear-all action are shown when filter criteria are active.
 */
public class ResourceDataToolbar implements IsElement<HTMLElement>, OuiaSupport<HTMLElement, ResourceDataToolbar> {

    // ------------------------------------------------------ factory

    /** Creates a new toolbar bound to the given resource data component, filter, and item counters. */
    public static ResourceDataToolbar resourceDataToolbar(ResourceData resourceData,
            Filter<ResolvedAttribute> filter, ObservableValue<Integer> visible, ObservableValue<Integer> total) {
        return new ResourceDataToolbar(resourceData, filter, visible, total);
    }

    // ------------------------------------------------------ instance

    private final String resetId;
    private final String refreshId;
    private final String editId;
    private final String groupToggleId;
    private final Toolbar toolbar;
    private final ToolbarContent toolbarContent;
    private final ResourceData resourceData;
    private ToolbarGroup viewActionGroup;
    private ToolbarGroup editActionGroup;
    private ToolbarItem resetItem;
    private ToolbarItem editItem;

    private ResourceDataToolbar(ResourceData resourceData, Filter<ResolvedAttribute> filter,
            ObservableValue<Integer> visible, ObservableValue<Integer> total) {
        this.resourceData = resourceData;

        this.resetId = Id.unique("reset");
        this.refreshId = Id.unique("refresh");
        this.editId = Id.unique("edit");
        this.groupToggleId = Id.unique("group-toggle");
        this.toolbar = toolbar().css(modifier("inset-none"))
                .addContent(toolbarContent = toolbarContent()
                        .addItem(toolbarItem(searchFilter).add(nameSearchInput(filter).focusShortcut()))
                        .addGroup(toolbarGroup(filterGroup)
                                .addItem(toolbarItem().add(typesFilterMultiSelect(filter)))
                                .addItem(toolbarItem().add(deReDeExMultiSelect(filter)))
                                .addItem(toolbarItem().add(storageAccessTypeMultiSelect(filter))))
                        .addItem(toolbarItem()
                                .style("align-self", "center")
                                .add(itemCount(visible, total, resourceMsg()::attributes, resourceMsg()::attributesFiltered))))
                .addFilterContent(toolbarFilterContent()
                        .bindVisibility(filter,
                                TypesAttribute.NAME,
                                DefinedAttribute.NAME,
                                RequiredAttribute.NAME,
                                DeprecatedAttribute.NAME,
                                StorageAttribute.NAME,
                                AccessTypeAttribute.NAME,
                                ExpressionAttribute.NAME)
                        .addGroup(toolbarGroup()
                                .add(toolbarFilterLabelGroup(filter, filterMsg().type())
                                        .filterAttributes(TypesAttribute.NAME)
                                        .filterToLabels(FilterLabels::typeLabels))
                                .add(toolbarFilterLabelGroup(filter, filterMsg().status())
                                        .filterAttributes(DefinedAttribute.NAME,
                                                RequiredAttribute.NAME,
                                                DeprecatedAttribute.NAME,
                                                ExpressionAttribute.NAME)
                                        .filterToLabels(FilterLabels::deReDeExLabels))
                                .add(toolbarFilterLabelGroup(filter, filterMsg().mode())
                                        .filterAttributes(StorageAttribute.NAME, AccessTypeAttribute.NAME)
                                        .filterToLabels(FilterLabels::storageAccessTypeLabels)))
                        .addItem(toolbarItem()
                                .add(button(filterMsg().clearAllFilters()).link().inline()
                                        .onClick((e, c) -> filter.resetAll()))));
        initOuia();
    }

    @Override
    public String ouiaComponentType() {
        return "halOP/ResourceDataToolbar";
    }

    @Override
    public ResourceDataToolbar that() {
        return this;
    }

    @Override
    public HTMLElement element() {
        return toolbar.element();
    }

    void adjust(State state, SecurityContext securityContext) {
        failSafeRemoveFromParent(editActionGroup);
        failSafeRemoveFromParent(viewActionGroup);
        if (state == VIEW) {
            ElementGuard.toggle(resetItem, securityContext.writable());
            ElementGuard.toggle(editItem, securityContext.writable());
            toolbarContent.addGroup(viewActionGroup()); // recreate!
        } else if (state == EDIT) {
            toolbarContent.addGroup(editActionGroup()); // recreate!
        }
    }

    // The toolbar groups, items and most important their tooltips are recreated each time so that the attach()
    // method on the tooltips is called and the overlay setup is done correctly.
    private ToolbarGroup viewActionGroup() {
        ToolbarItem groupToggleItem = groupToggleItem();
        setVisible(groupToggleItem, resourceData.supportsGrouping());
        resetItem = toolbarItem()
                .add(button().id(resetId).plain().icon(powerOff())
                        .ouiaId(OuiaIds.RESET_BTN)
                        .onClick((e, b) -> resourceData.reset()))
                .add(tooltip(By.id(resetId), resourceShellMsg().resetTooltip()));
        ToolbarItem refreshItem = toolbarItem()
                .add(button().id(refreshId).plain().icon(rotateRight())
                        .ouiaId(OuiaIds.REFRESH_BTN)
                        .onClick((e, b) -> resourceData.refresh()))
                .add(tooltip(By.id(refreshId), resourceMsg().refresh()));
        editItem = toolbarItem()
                .add(button().id(editId).plain().icon(penToSquare())
                        .ouiaId(OuiaIds.EDIT_BTN)
                        .onClick((e, b) -> resourceData.load(EDIT)))
                .add(tooltip(By.id(editId), resourceShellMsg().editResource()));
        viewActionGroup = toolbarGroup(actionGroupPlain).css(modifier("align-right"))
                .addItem(groupToggleItem)
                .addItem(refreshItem)
                .addItem(resetItem)
                .addItem(editItem);
        return viewActionGroup;
    }

    private ToolbarGroup editActionGroup() {
        ToolbarItem groupToggleItem = groupToggleItem();
        setVisible(groupToggleItem, resourceData.supportsGrouping());
        ToolbarItem saveItem = toolbarItem()
                .add(button(resourceMsg().save()).primary()
                        .ouiaId(OuiaIds.SAVE_BTN)
                        .onClick((e, b) -> resourceData.save()));
        ToolbarItem cancelItem = toolbarItem()
                .add(button(resourceMsg().cancel()).secondary()
                        .ouiaId(OuiaIds.CANCEL_BTN)
                        .onClick((e, b) -> resourceData.cancel()));
        editActionGroup = toolbarGroup(buttonGroup).css(modifier("align-right"))
                .addItem(groupToggleItem)
                .addItem(saveItem)
                .addItem(cancelItem);
        return editActionGroup;
    }

    private ToolbarItem groupToggleItem() {
        return toolbarItem()
                .add(button().id(groupToggleId).plain()
                        .icon(resourceData.isGrouped() ? list() : layerGroup())
                        .onClick((e, b) -> resourceData.toggleGrouped()))
                .add(tooltip(By.id(groupToggleId),
                        resourceData.isGrouped()
                                ? resourceShellMsg().switchToFlatLayout()
                                : resourceShellMsg().switchToGroupedLayout()));
    }
}
