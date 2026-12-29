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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.ejb.Startup;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

import org.jboss.elemento.logger.Logger;
import org.jboss.elemento.router.Place;
import org.jboss.elemento.router.PlaceManager;
import org.patternfly.component.navigation.Navigation;
import org.patternfly.component.navigation.NavigationItem;

import elemental2.promise.Promise;

import static org.patternfly.component.navigation.NavigationItem.navigationItem;

/**
 * CDI-managed registry that collects all {@link NavigationItemProvider} implementations and keeps the primary
 * {@link Navigation} in sync with their {@link NavigationItemProvider#available() availability}.
 * <p>
 * Items are added progressively as their conditions resolve: a slow or failing condition never blocks the other items. An
 * item is inserted before the next visible item with a higher {@link NavigationItemProvider#order() order} (or appended if there
 * is none), so the order is deterministic regardless of the order in which the conditions resolve. Unavailable items are
 * removed. If the evaluations of a provider overlap, the latest one wins.
 * <p>
 * The registry also owns the highlighting of the navigation item that matches the current place, see {@link #select(Place)}.
 * The highlight is re-applied after every insert and remove, so that deep links to items that appear late get highlighted,
 * too.
 */
@Startup
@ApplicationScoped
public class NavigationItemRegistry {

    private static final Logger logger = Logger.getLogger(NavigationItemRegistry.class.getName());

    private final List<NavigationItemProvider> providers;
    private final Navigation navigation;
    private final PlaceManager placeManager;
    private final Map<String, NavigationItemProvider> visible;
    private final Map<String, Integer> evaluations;
    private Place currentPlace;

    @Inject
    public NavigationItemRegistry(Instance<NavigationItemProvider> providers, Navigation navigation,
            PlaceManager placeManager) {
        this(collect(providers), navigation, placeManager);
    }

    /** Constructor for testing without CDI. */
    NavigationItemRegistry(List<NavigationItemProvider> providers, Navigation navigation, PlaceManager placeManager) {
        this.providers = new ArrayList<>(providers);
        this.navigation = navigation;
        this.placeManager = placeManager;
        this.visible = new HashMap<>();
        this.evaluations = new HashMap<>();
    }

    private static List<NavigationItemProvider> collect(Instance<NavigationItemProvider> providers) {
        List<NavigationItemProvider> list = new ArrayList<>();
        for (NavigationItemProvider provider : providers) {
            list.add(provider);
        }
        return list;
    }

    // ------------------------------------------------------ api

    /**
     * Registers the re-evaluation triggers of all providers and evaluates their conditions once. Must be called after the
     * bootstrap and before {@link PlaceManager#start()}.
     */
    public void start() {
        for (NavigationItemProvider provider : providers) {
            provider.reevaluateOn(() -> evaluate(provider));
            evaluate(provider);
        }
    }

    /**
     * Highlights the navigation item whose identifier is the longest prefix of the path of the given place. Remembers the place,
     * so that the highlight can be re-applied when items are added or removed later.
     */
    public void select(Place place) {
        currentPlace = place;
        NavigationItem best = null;
        for (NavigationItem item : navigation) {
            if (place.path().startsWith(item.identifier())) {
                if (best == null || item.identifier().length() > best.identifier().length()) {
                    best = item;
                }
            }
        }
        if (best != null) {
            navigation.select(best.identifier());
        }
    }

    // ------------------------------------------------------ internal

    private void evaluate(NavigationItemProvider provider) {
        String path = provider.path();
        int evaluation = evaluations.getOrDefault(path, 0) + 1;
        evaluations.put(path, evaluation);
        availability(provider).then(available -> {
            if (latest(path, evaluation)) {
                update(provider, Boolean.TRUE.equals(available));
            }
            return null;
        }, error -> {
            if (latest(path, evaluation)) {
                logger.warn("Unable to evaluate availability of navigation item %s: %s", path, error);
                update(provider, false);
            }
            return null;
        });
    }

    private Promise<Boolean> availability(NavigationItemProvider provider) {
        try {
            Promise<Boolean> available = provider.available();
            return available != null ? available : Promise.resolve(false);
        } catch (Throwable t) {
            return Promise.reject(t);
        }
    }

    private boolean latest(String path, int evaluation) {
        return evaluations.getOrDefault(path, 0) == evaluation;
    }

    private void update(NavigationItemProvider provider, boolean available) {
        String path = provider.path();
        boolean present = navigation.contains(path);
        if (available && !present) {
            add(provider);
            highlight();
        } else if (!available && present) {
            navigation.removeItem(path);
            visible.remove(path);
            highlight();
        }
    }

    private void add(NavigationItemProvider provider) {
        String path = provider.path();
        NavigationItem item = navigationItem(path, provider.label(), placeManager.href(path))
                .ouiaId(provider.ouiaId());
        String before = NavigationItemPositions.insertBefore(visible.values(), provider);
        if (before != null) {
            navigation.insertItemBefore(item, before);
        } else {
            navigation.addItem(item);
        }
        visible.put(path, provider);
    }

    private void highlight() {
        if (currentPlace != null) {
            select(currentPlace);
        }
    }
}
