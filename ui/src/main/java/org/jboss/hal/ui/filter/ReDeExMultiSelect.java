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
package org.jboss.hal.ui.filter;

import java.util.ArrayList;
import java.util.List;

import org.jboss.elemento.IsElement;
import org.jboss.hal.model.filter.DeprecatedAttribute;
import org.jboss.hal.model.filter.ExpressionAttribute;
import org.jboss.hal.model.filter.RequiredAttribute;
import org.patternfly.component.menu.MultiSelect;
import org.patternfly.filter.Filter;

import elemental2.dom.HTMLElement;

import static org.jboss.hal.ui.filter.FilterMessages.filterMsg;
import static org.jboss.hal.ui.filter.MultiSelects.setBooleanFilter;
import static org.patternfly.component.menu.MenuContent.menuContent;
import static org.patternfly.component.menu.MenuGroup.menuGroup;
import static org.patternfly.component.menu.MenuItem.menuItem;
import static org.patternfly.component.menu.MenuList.menuList;
import static org.patternfly.component.menu.MenuToggle.menuToggle;
import static org.patternfly.component.menu.MultiSelect.multiSelect;
import static org.patternfly.component.menu.MultiSelectMenu.multiSelectGroupMenu;

/**
 * Multi-select filter combining required, deprecated, and expression status filters.
 * <p>
 * Provides three filter groups under a single "Status" toggle: required/optional, deprecated/not deprecated, and
 * expressions allowed/not allowed. Used in contexts where the defined status is not relevant, such as operation
 * parameter views.
 */
public class ReDeExMultiSelect<T> implements IsElement<HTMLElement> {

    // ------------------------------------------------------ factory

    /** Creates a new required/deprecated/expression multi-select filter. */
    public static <T> ReDeExMultiSelect<T> reDeExMultiSelect(Filter<T> filter) {
        return new ReDeExMultiSelect<>(filter);
    }

    // ------------------------------------------------------ instance

    private static final String ORIGIN = "ReDeExMultiSelect";
    private final MultiSelect multiSelect;

    ReDeExMultiSelect(Filter<T> filter) {
        filter.onChange(this::onFilterChanged);
        this.multiSelect = multiSelect(menuToggle().text(filterMsg().status()))
                .addMenu(multiSelectGroupMenu()
                        .onMultiSelect((e, c, menuItems) -> {
                            setBooleanFilter(filter, RequiredAttribute.NAME, menuItems, ORIGIN);
                            setBooleanFilter(filter, DeprecatedAttribute.NAME, menuItems, ORIGIN);
                            setBooleanFilter(filter, ExpressionAttribute.NAME, menuItems, ORIGIN);
                        })
                        .addContent(menuContent()
                                .addGroup(menuGroup(filterMsg().requiredGroup())
                                        .addList(menuList()
                                                .addItem(menuItem(RequiredAttribute.NAME + "-true", filterMsg().required()))
                                                .addItem(menuItem(RequiredAttribute.NAME + "-false", filterMsg().optional()))))
                                .addDivider()
                                .addGroup(menuGroup(filterMsg().deprecatedGroup())
                                        .addList(menuList()
                                                .addItem(menuItem(DeprecatedAttribute.NAME + "-true", filterMsg().deprecated()))
                                                .addItem(menuItem(DeprecatedAttribute.NAME + "-false", filterMsg().notDeprecated()))))
                                .addDivider()
                                .addGroup(menuGroup()
                                        .addList(menuList()
                                                .addItem(menuItem(ExpressionAttribute.NAME + "-true", filterMsg().expressionsAllowed()))
                                                .addItem(menuItem(ExpressionAttribute.NAME + "-false",
                                                        filterMsg().noExpressionsAllowed()))))));
    }

    @Override
    public HTMLElement element() {
        return multiSelect.element();
    }

    // ------------------------------------------------------ internal

    @SuppressWarnings("DuplicatedCode")
    private void onFilterChanged(Filter<T> filter, String origin) {
        if (!origin.equals(ORIGIN)) {
            multiSelect.clear(false);
            List<String> identifiers = new ArrayList<>();
            MultiSelects.<T, Boolean>collectIdentifiers(identifiers, filter, RequiredAttribute.NAME,
                    value -> RequiredAttribute.NAME + "-" + value);
            MultiSelects.<T, Boolean>collectIdentifiers(identifiers, filter, DeprecatedAttribute.NAME,
                    value -> DeprecatedAttribute.NAME + "-" + value);
            MultiSelects.<T, Boolean>collectIdentifiers(identifiers, filter, ExpressionAttribute.NAME,
                    value -> ExpressionAttribute.NAME + "-" + value);
            multiSelect.selectIdentifiers(identifiers, false);
        }
    }
}
