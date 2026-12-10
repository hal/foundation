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

import java.util.function.BiFunction;
import java.util.function.IntFunction;

import org.jboss.elemento.IsElement;
import org.jboss.hal.resources.OuiaIds;
import org.patternfly.core.ObservableValue;

import elemental2.dom.HTMLElement;

import static org.jboss.elemento.Elements.span;
import static org.patternfly.core.Ouia.ouiaId;
import static org.patternfly.token.Token.globalFontSizeSm;
import static org.patternfly.token.Token.globalTextColorSubtle;

/**
 * Displays the count of visible items relative to the total (e.g., "3 of 10").
 * <p>
 * Observes changes to both visible and total counts and updates the display text automatically. Uses singular or plural
 * forms based on the count values.
 */
public class ItemCount implements IsElement<HTMLElement> {

    // ------------------------------------------------------ factory

    /**
     * Creates a new item count display.
     *
     * @param visible  observable value for the number of currently visible items
     * @param total    observable value for the total number of items
     * @param all      formats the count when all items are visible (singular/plural handled by the message)
     * @param filtered formats visible and total counts when items are filtered out
     */
    public static ItemCount itemCount(ObservableValue<Integer> visible, ObservableValue<Integer> total,
            IntFunction<String> all, BiFunction<Integer, Integer, String> filtered) {
        return new ItemCount(visible, total, all, filtered);
    }

    /**
     * Creates a new item count display.
     *
     * @param visible  observable value for the number of currently visible items
     * @param total    observable value for the total number of items
     * @param singular singular form of the item noun (e.g., "attribute")
     * @param plural   plural form of the item noun (e.g., "attributes")
     * @deprecated Use {@link #itemCount(ObservableValue, ObservableValue, IntFunction, BiFunction)} with a
     *             {@link org.jboss.hal.resources.ResourceMessages}-based message instead. This factory is removed once
     *             {@code AliasManager} is migrated in #510/#511.
     */
    // Builds the text by concatenation; kept only until AliasManager in op/console is migrated (#511).
    @Deprecated
    public static ItemCount itemCount(ObservableValue<Integer> visible, ObservableValue<Integer> total, String singular,
            String plural) {
        return new ItemCount(visible, total,
                count -> count + " " + (count == 1 ? singular : plural),
                (v, t) -> v + " / " + t + " " + plural);
    }

    // ------------------------------------------------------ instance

    private final IntFunction<String> all;
    private final BiFunction<Integer, Integer, String> filtered;
    private final HTMLElement root;

    ItemCount(ObservableValue<Integer> visible, ObservableValue<Integer> total, IntFunction<String> all,
            BiFunction<Integer, Integer, String> filtered) {
        this.all = all;
        this.filtered = filtered;
        this.root = span()
                .style("color", globalTextColorSubtle.var)
                .style("font-size", globalFontSizeSm.var)
                .element();
        ouiaId(root, OuiaIds.ITEM_COUNT);
        visible.subscribe((v, __) -> root.textContent = text(v, total.get(), all, filtered));
        total.subscribe((t, __) -> root.textContent = text(visible.get(), t, all, filtered));
        visible.publish();
        total.publish();
    }

    @Override
    public HTMLElement element() {
        return root;
    }

    static String text(int visible, int total, IntFunction<String> all, BiFunction<Integer, Integer, String> filtered) {
        if (visible == total) {
            return all.apply(total);
        } else {
            return filtered.apply(visible, total);
        }
    }
}
