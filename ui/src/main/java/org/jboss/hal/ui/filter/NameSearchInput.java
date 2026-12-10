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

import org.jboss.elemento.Id;
import org.jboss.elemento.IsElement;
import org.jboss.hal.model.filter.NameAttribute;
import org.patternfly.component.textinputgroup.SearchInputGroup;
import org.patternfly.filter.Filter;

import elemental2.dom.HTMLElement;

import static org.jboss.hal.resources.OuiaIds.SEARCH_FILTER;
import static org.jboss.hal.ui.filter.FilterMessages.filterMsg;
import static org.patternfly.component.textinputgroup.SearchInputGroup.searchInputGroup;
import static org.patternfly.icon.IconSets.fas.magnifyingGlass;

/**
 * Search input for filtering management model entries by name.
 * <p>
 * Provides a PatternFly search input with autocomplete disabled and bidirectional synchronization with the filter state.
 */
public class NameSearchInput<T> implements IsElement<HTMLElement> {

    // ------------------------------------------------------ factory

    /** Creates a name search input with the default placeholder "Filter by name". */
    public static <T> NameSearchInput<T> nameSearchInput(Filter<T> filter) {
        return new NameSearchInput<>(filter, filterMsg().filterByName());
    }

    /** Creates a name search input with a custom placeholder text. */
    public static <T> NameSearchInput<T> nameSearchInput(Filter<T> filter, String placeholder) {
        return new NameSearchInput<>(filter, placeholder);
    }

    // ------------------------------------------------------ instance

    private final SearchInputGroup searchInput;

    NameSearchInput(Filter<T> filter, String placeholder) {
        searchInput = searchInputGroup(Id.unique())
                .ouiaId(SEARCH_FILTER)
                .icon(magnifyingGlass())
                .placeholder(placeholder)
                .onKeyup((event, textInputGroup, value) -> filter.set(NameAttribute.NAME, value))
                .onClear((event, textInputGroup) -> filter.reset(NameAttribute.NAME));
        searchInput.input().apply(input -> input.autocomplete = "off");
        filter.onChange((f, origin) -> {
            if (!f.defined(NameAttribute.NAME)) {
                searchInput.value("", false);
            }
        });
    }

    /** Sets the OUIA component ID for testing purposes. */
    public NameSearchInput<T> ouiaId(String id) {
        searchInput.ouiaId(id);
        return this;
    }

    /**
     * Lets the user focus this search input with the "/" keyboard shortcut and adds the shortcut to the placeholder.
     *
     * @see FilterShortcut
     */
    public NameSearchInput<T> focusShortcut() {
        FilterShortcut.register(searchInput);
        return this;
    }

    @Override
    public HTMLElement element() {
        return searchInput.element();
    }
}
