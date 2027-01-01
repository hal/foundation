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

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import org.jboss.elemento.IsElement;
import org.jboss.hal.model.observability.Meter;
import org.jboss.hal.model.observability.MeterCatalog;

import elemental2.dom.HTMLElement;

import static org.jboss.elemento.Elements.div;
import static org.jboss.elemento.Elements.setVisible;
import static org.patternfly.layout.gallery.Gallery.gallery;

/**
 * The cards of all meters in name order, with the {@link StaticValues static values} above them. Which meters get a visible
 * card follows the {@link MeterCatalog}: duplicates and SDK internals are hidden and meters with fixed values are listed as
 * static values, unless the filter shows all meters. Cards are added, updated in place and removed by meter key; existing
 * cards are never moved (moving a chart element re-mounts it).
 */
final class MeterGallery implements IsElement<HTMLElement> {

    private static final String MIN_WIDTH = "18rem";

    private final HTMLElement root;
    private final HTMLElement cardHolder;
    private final StaticValues staticValues;
    private final Consumer<String> onOpen;
    private final Map<String, MeterCard> cards;
    private List<Meter> meters;
    private MeterCatalog.Curated curated;
    private Set<String> cardKeys;
    private int visible;

    MeterGallery(Consumer<String> onOpen) {
        this.onOpen = onOpen;
        this.cards = new LinkedHashMap<>();
        this.meters = List.of();
        this.curated = MeterCatalog.curate(List.of());
        this.cardKeys = Set.of();
        this.staticValues = new StaticValues();
        this.cardHolder = gallery().gutter()
                .style("--pf-v6-l-gallery--GridTemplateColumns--min", MIN_WIDTH)
                .element();
        this.root = div().add(staticValues).add(cardHolder).element();
    }

    @Override
    public HTMLElement element() {
        return root;
    }

    /** Adds, updates and removes cards so that they match {@code meters} (sorted by name), and applies the filter. */
    void update(List<Meter> meters, ObservabilityFilter filter) {
        this.meters = meters;
        this.curated = MeterCatalog.curate(meters);
        this.cardKeys = keys(curated.cards());
        Set<String> keys = keys(meters);
        cards.entrySet().removeIf(entry -> {
            boolean gone = !keys.contains(entry.getKey());
            if (gone) {
                entry.getValue().element().remove();
            }
            return gone;
        });

        visible = 0;
        MeterCard next = null;
        for (int i = meters.size() - 1; i >= 0; i--) {
            Meter meter = meters.get(i);
            MeterCard card = cards.get(meter.key());
            if (card == null) {
                card = new MeterCard(meter, onOpen);
                cardHolder.insertBefore(card.element(), next != null ? next.element() : null);
                cards.put(meter.key(), card);
            } else {
                card.update(meter);
            }
            if (show(card, meter, filter)) {
                visible++;
            }
            next = card;
        }
        updateStaticValues(filter);
    }

    /** Shows only the cards matching {@code filter}, without new data. */
    void filter(ObservabilityFilter filter) {
        visible = 0;
        for (Meter meter : meters) {
            MeterCard card = cards.get(meter.key());
            if (card != null && show(card, meter, filter)) {
                visible++;
            }
        }
        updateStaticValues(filter);
    }

    /** Removes all cards, e.g. when the scope changes. */
    void clear() {
        cards.values().forEach(card -> card.element().remove());
        cards.clear();
        meters = List.of();
        curated = MeterCatalog.curate(List.of());
        cardKeys = Set.of();
        visible = 0;
        staticValues.update(List.of(), ObservabilityFilter.DEFAULT);
    }

    /** The meter of the last update with the given key, {@code null} if there is none. */
    Meter meter(String key) {
        return meters.stream().filter(meter -> meter.key().equals(key)).findFirst().orElse(null);
    }

    /** All meters of the last update, including the ones hidden by the filter. */
    List<Meter> meters() {
        return meters;
    }

    /** Whether the last update contained any meter. */
    boolean hasMeters() {
        return !meters.isEmpty();
    }

    /** Whether neither a card nor a static value is visible. */
    boolean isEmpty() {
        return visible == 0 && staticValues.isEmpty();
    }

    // ------------------------------------------------------ internal

    /** Shows the card if the meter matches the filter and is a curated card (or the filter shows all meters). */
    private boolean show(MeterCard card, Meter meter, ObservabilityFilter filter) {
        boolean shown = filter.matches(meter) && (filter.showAll() || cardKeys.contains(meter.key()));
        setVisible(card.element(), shown);
        return shown;
    }

    /** All meters are cards if the filter shows all meters: no static values then. */
    private void updateStaticValues(ObservabilityFilter filter) {
        staticValues.update(filter.showAll() ? List.of() : curated.statics(), filter);
    }

    private static Set<String> keys(List<Meter> meters) {
        Set<String> keys = new HashSet<>();
        meters.forEach(meter -> keys.add(meter.key()));
        return keys;
    }
}
