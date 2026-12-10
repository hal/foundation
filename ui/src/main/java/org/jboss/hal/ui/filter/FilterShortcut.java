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

import org.jboss.elemento.Attachable;
import org.patternfly.component.textinputgroup.SearchInputGroup;

import elemental2.dom.Element;
import elemental2.dom.Event;
import elemental2.dom.HTMLInputElement;
import elemental2.dom.KeyboardEvent;
import elemental2.dom.MutationRecord;
import jsinterop.base.Js;

import static elemental2.dom.DomGlobal.document;
import static org.jboss.elemento.EventType.keydown;
import static org.jboss.hal.ui.filter.FilterMessages.filterMsg;
import static org.patternfly.style.Classes.backdrop;
import static org.patternfly.style.Classes.component;
import static org.patternfly.style.Classes.open;

/**
 * Keyboard shortcut {@code /} that focuses the filter input of the current view.
 * <p>
 * Search inputs opt in with {@link #register(SearchInputGroup)}. The input is added on attach and removed on detach. When the
 * user presses {@code /}, the most recently attached input that is currently visible gets the focus. The shortcut does nothing
 * while the focus is in an editable element or while a modal is open.
 */
public final class FilterShortcut {

    private static final String SHORTCUT = "/";
    private static final List<HTMLInputElement> inputs = new ArrayList<>();
    private static boolean installed = false;

    /**
     * Registers the search input for the {@code /} shortcut and adds the shortcut to its placeholder. Call this before the
     * search input is attached to the DOM.
     */
    public static void register(SearchInputGroup searchInput) {
        HTMLInputElement input = searchInput.input().element();
        input.placeholder = filterMsg().shortcutPlaceholder(input.placeholder);
        Attachable.register(searchInput, new Attachable() {
            @Override
            public void attach(MutationRecord mutationRecord) {
                install();
                inputs.remove(input);
                inputs.add(input);
            }

            @Override
            public void detach(MutationRecord mutationRecord) {
                inputs.remove(input);
            }
        });
    }

    private static void install() {
        if (!installed) {
            document.addEventListener(keydown.name, FilterShortcut::onKeydown);
            installed = true;
        }
    }

    private static void onKeydown(Event event) {
        KeyboardEvent keyboardEvent = (KeyboardEvent) event;
        if (!SHORTCUT.equals(keyboardEvent.key) || keyboardEvent.ctrlKey || keyboardEvent.metaKey || keyboardEvent.altKey
                || isEditable(document.activeElement) || document.body.classList.contains(component(backdrop, open))) {
            return;
        }
        for (int i = inputs.size() - 1; i >= 0; i--) {
            HTMLInputElement input = inputs.get(i);
            if (input.getClientRects().length > 0) {
                keyboardEvent.preventDefault();
                input.focus();
                return;
            }
        }
    }

    private static boolean isEditable(Element element) {
        if (element == null) {
            return false;
        }
        String tagName = element.tagName;
        return "INPUT".equals(tagName) || "TEXTAREA".equals(tagName) || "SELECT".equals(tagName)
                || Js.isTruthy(Js.asPropertyMap(element).get("isContentEditable"));
    }

    private FilterShortcut() {
    }
}
