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
package org.jboss.hal.ui.modelbrowser;

import java.util.function.Consumer;

import org.jboss.hal.event.UIEvent;
import org.jboss.hal.meta.AddressTemplate;

import elemental2.dom.CustomEvent;
import elemental2.dom.HTMLElement;

import static org.jboss.hal.ui.UIContext.uic;

/**
 * Umbrella interface for custom model browser UI events.
 * <p>
 * <strong>Please note</strong>
 * <br/> The events must only be triggered by elements which are part of the model browser DOM. The only exception is
 * {@link SelectInTree}: if no model browser handles it, it falls back to navigating to the best matching route.
 */
public interface ModelBrowserEvents {

    // ------------------------------------------------------ add

    /** Event dispatched to add a new child resource to a parent resource in the model browser. */
    interface AddResource extends UIEvent {

        String TYPE = UIEvent.type("model-browser", "add");

        /** Event payload carrying the parent template, child name, and whether it is a singleton. */
        class Details {

            public AddressTemplate parent;
            public String child;
            public boolean singleton;
        }

        /**
         * Creates and returns a custom event to add a singleton resource.
         *
         * @param source the source element used to dispatch the event.
         * @param parent the parent address used to create the event's detail.
         * @param child  the address used to create the event's detail.
         */
        static void dispatch(HTMLElement source, AddressTemplate parent, String child, boolean singleton) {
            Details details = new Details();
            details.parent = parent;
            details.child = child;
            details.singleton = singleton;
            source.dispatchEvent(UIEvent.create(TYPE, details));
        }

        /** Registers a listener for add resource events on the given element. */
        @SuppressWarnings("unchecked")
        static void listen(HTMLElement element, Consumer<Details> listener) {
            element.addEventListener(TYPE, event -> {
                CustomEvent<Details> customEvent = (CustomEvent<Details>) event;
                listener.accept(customEvent.detail);
            });
        }
    }

    /** Event dispatched to delete a resource from the management model. */
    interface DeleteResource extends UIEvent {

        String TYPE = UIEvent.type("model-browser", "delete");

        /** Event payload carrying the address template of the resource to delete. */
        class Details {

            public AddressTemplate template;
        }

        /**
         * Creates and returns a custom event to delete a singleton resource.
         *
         * @param source   the source element used to dispatch the event.
         * @param template the address template to delete.
         */
        static void dispatch(HTMLElement source, AddressTemplate template) {
            Details details = new Details();
            details.template = template;
            source.dispatchEvent(UIEvent.create(TYPE, details));
        }

        /** Registers a listener for delete resource events on the given element. */
        @SuppressWarnings("unchecked")
        static void listen(HTMLElement element, Consumer<Details> listener) {
            element.addEventListener(TYPE, event -> {
                CustomEvent<Details> customEvent = (CustomEvent<Details>) event;
                listener.accept(customEvent.detail);
            });
        }
    }

    // ------------------------------------------------------ select

    /**
     * Event dispatched to select a resource in the tree. Can target a resource by address template, by tree view item
     * identifier, or by parent/child identifier pair.
     */
    interface SelectInTree extends UIEvent {

        String TYPE = UIEvent.type("model-browser", "select-in-tree");

        /** Event payload carrying an optional identifier, parent identifier, and/or address template. */
        class Details {

            public String identifier;
            public String parentIdentifier;
            public AddressTemplate template;
            public String highlight;
        }

        /** Dispatches a select-in-tree event targeting the given address template. */
        static void dispatch(HTMLElement source, AddressTemplate template) {
            Details details = new Details();
            details.template = template;
            dispatch(source, details);
        }

        /** Dispatches a select-in-tree event targeting the given address template. */
        static void dispatch(HTMLElement source, AddressTemplate template, String highlight) {
            Details details = new Details();
            details.template = template;
            details.highlight = highlight;
            dispatch(source, details);
        }

        /** Dispatches a select-in-tree event targeting the given tree view item identifier. */
        static void dispatch(HTMLElement source, String identifier) {
            Details details = new Details();
            details.identifier = identifier;
            dispatch(source, details);
        }

        /** Dispatches a select-in-tree event targeting a child under the given parent identifier. */
        static void dispatch(HTMLElement source, String parentIdentifier, String childIdentifier) {
            Details details = new Details();
            details.parentIdentifier = parentIdentifier;
            details.identifier = childIdentifier;
            dispatch(source, details);
        }

        /**
         * Dispatches the event and falls back to route-based navigation if no model browser handled it (e.g., when the source
         * is part of a finder preview). Identifier-based selections have no route equivalent and are ignored in that case.
         */
        private static void dispatch(HTMLElement source, Details details) {
            boolean handled = !source.dispatchEvent(UIEvent.create(TYPE, details));
            if (!handled && details.template != null) {
                uic().routeRegistry().goTo(details.template, details.highlight);
            }
        }

        /** Registers a listener for select-in-tree events on the given element. */
        @SuppressWarnings("unchecked")
        static void listen(HTMLElement element, Consumer<Details> listener) {
            element.addEventListener(TYPE, event -> {
                event.preventDefault(); // marks the event as handled, see dispatch(HTMLElement, Details)
                CustomEvent<Details> customEvent = (CustomEvent<Details>) event;
                listener.accept(customEvent.detail);
            });
        }
    }
}
