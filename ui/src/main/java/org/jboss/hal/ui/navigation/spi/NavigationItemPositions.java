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

import java.util.Collection;
import java.util.Comparator;

import static java.util.Comparator.comparing;
import static java.util.Comparator.comparingInt;

/** Pure functions to determine the position of navigation items. */
final class NavigationItemPositions {

    /** Orders providers by {@link NavigationItemProvider#order()}, then by {@link NavigationItemProvider#path()}. */
    static final Comparator<NavigationItemProvider> ORDER = comparingInt(NavigationItemProvider::order)
            .thenComparing(comparing(NavigationItemProvider::path));

    private NavigationItemPositions() {
    }

    /**
     * Returns the path of the visible item the given item must be inserted before, or {@code null} if the item must be
     * appended.
     */
    static String insertBefore(Collection<NavigationItemProvider> visible, NavigationItemProvider item) {
        return visible.stream()
                .filter(v -> ORDER.compare(v, item) > 0)
                .min(ORDER)
                .map(NavigationItemProvider::path)
                .orElse(null);
    }
}
