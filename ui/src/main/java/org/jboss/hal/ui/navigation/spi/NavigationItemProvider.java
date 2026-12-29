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
package org.jboss.hal.ui.navigation.spi;

import elemental2.promise.Promise;

/**
 * SPI for contributing an item to the primary (masthead) navigation. Implementations are CDI beans, discovered and managed by
 * {@link NavigationItemRegistry}.
 * <p>
 * Each provider declares:
 * <ul>
 *     <li>{@link #path()} — the route path, which is also the identifier of the navigation item</li>
 *     <li>{@link #label()} — the text of the navigation item</li>
 *     <li>{@link #order()} — the position of the navigation item, see {@link NavigationOrder}</li>
 *     <li>{@link #available()} — an optional, asynchronous condition; the item is shown only while it resolves to
 *     {@code true}</li>
 *     <li>{@link #reevaluateOn(Runnable)} — optional triggers to re-evaluate {@link #available()}</li>
 * </ul>
 * <p>
 * {@link #available()} is evaluated once at startup and then whenever a trigger registered in {@link #reevaluateOn(Runnable)}
 * fires. A rejected promise counts as unavailable. Use {@link NavigationConditions} for common conditions:
 * {@snippet :
 * @ApplicationScoped
 * public class ObservabilityNavigationItem implements NavigationItemProvider {
 *
 *     @Inject Environment environment;
 *     @Inject NavigationConditions conditions;
 *
 *     @Override
 *     public Promise<Boolean> available() {
 *         return environment.standalone() ? conditions.subsystem("local-observability") : Promise.resolve(false);
 *     }
 *
 *     // path(), label(), order() omitted
 * }
 *}
 * <p>
 * <strong>Routes are not guarded.</strong> The SPI controls the navigation item only. A page can still be reached by a deep
 * link while its item is unavailable, so a page with a condition must handle its own unavailable state (typically with an
 * {@code EmptyState}).
 * <p>
 * Implementations are created when the registry is created, which may happen before the message bundles are loaded. Resolve
 * localized texts in {@link #label()}, not in the constructor.
 */
public interface NavigationItemProvider {

    /** The route path. Also used as the identifier of the navigation item. */
    String path();

    /** The text of the navigation item. Called each time the navigation item is (re-)created. */
    String label();

    /** The position of the navigation item. Lower values come first; ties are broken by {@link #path()}. */
    int order();

    /**
     * The OUIA ID of the navigation item. Defaults to {@code hal-nav-} followed by the path without the leading {@code /} and
     * all other {@code /} replaced by {@code -} ({@code hal-nav-root} for {@code /}).
     */
    default String ouiaId() {
        String path = path();
        String segments = (path.startsWith("/") ? path.substring(1) : path).replace('/', '-');
        return "hal-nav-" + (segments.isEmpty() ? "root" : segments);
    }

    /** Whether the navigation item should be shown. Defaults to {@code true}. */
    default Promise<Boolean> available() {
        return Promise.resolve(true);
    }

    /**
     * Registers triggers that re-evaluate {@link #available()}. Call {@code reevaluate} whenever the condition might have
     * changed, e.g. from an event listener. Called once by the registry at startup. Does nothing by default.
     */
    default void reevaluateOn(Runnable reevaluate) {
        // no re-evaluation by default
    }
}
