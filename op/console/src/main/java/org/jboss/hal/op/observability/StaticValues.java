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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

import org.jboss.elemento.IsElement;
import org.jboss.hal.model.observability.Meter;
import org.jboss.hal.model.observability.MeterCatalog;
import org.jboss.hal.model.observability.MetricUnit;
import org.patternfly.component.list.DescriptionList;
import org.patternfly.component.list.DescriptionListDescription;

import elemental2.dom.HTMLElement;

import static org.jboss.elemento.Elements.setVisible;
import static org.jboss.hal.op.observability.ObservabilityMessages.observabilityMsg;
import static org.patternfly.component.card.Card.card;
import static org.patternfly.component.card.CardBody.cardBody;
import static org.patternfly.component.card.CardHeader.cardHeader;
import static org.patternfly.component.card.CardTitle.cardTitle;
import static org.patternfly.component.list.DescriptionList.descriptionList;
import static org.patternfly.component.list.DescriptionListDescription.descriptionListDescription;
import static org.patternfly.component.list.DescriptionListGroup.descriptionListGroup;
import static org.patternfly.component.list.DescriptionListTerm.descriptionListTerm;
import static org.patternfly.style.Classes.util;

/**
 * The meters whose values are fixed while the server runs (CPUs, memory limits, pool sizes), shown as a description list
 * above the meter cards instead of one card each. Meters with more than one series show their total. The values are updated
 * in place; the list is rebuilt only if other meters match.
 */
final class StaticValues implements IsElement<HTMLElement> {

    private static final String NO_VALUE = "–";

    private final HTMLElement root;
    private final DescriptionList list;
    /** The descriptions of the listed meters by meter key, in list order. */
    private final Map<String, DescriptionListDescription> descriptions;

    StaticValues() {
        this.descriptions = new LinkedHashMap<>();
        this.root = card().css(util("mb-md"))
                .addHeader(cardHeader().addTitle(cardTitle().text(observabilityMsg().staticValues())))
                .addBody(cardBody().add(list = descriptionList().autoFit()))
                .element();
        setVisible(root, false);
    }

    @Override
    public HTMLElement element() {
        return root;
    }

    /** Lists the meters matching {@code filter}; hides the card if none matches. */
    void update(List<Meter> meters, ObservabilityFilter filter) {
        List<Meter> matching = new ArrayList<>();
        List<String> keys = new ArrayList<>();
        for (Meter meter : meters) {
            if (filter.matches(meter)) {
                matching.add(meter);
                keys.add(meter.key());
            }
        }
        if (!keys.equals(new ArrayList<>(descriptions.keySet()))) {
            rebuild(matching);
        } else {
            for (Meter meter : matching) {
                descriptions.get(meter.key()).text(total(meter));
            }
        }
        setVisible(root, !descriptions.isEmpty());
    }

    /** Whether no value is listed. */
    boolean isEmpty() {
        return descriptions.isEmpty();
    }

    // ------------------------------------------------------ internal

    private void rebuild(List<Meter> meters) {
        list.clear();
        descriptions.clear();
        for (Meter meter : meters) {
            // meter names are model terms: never translated
            DescriptionListDescription description = descriptionListDescription(total(meter));
            list.addItem(descriptionListGroup(meter.key())
                    .addTerm(descriptionListTerm(meter.name()))
                    .addDescription(description));
            descriptions.put(meter.key(), description);
        }
    }

    private static String total(Meter meter) {
        OptionalDouble total = MeterCatalog.total(meter);
        return total.isPresent() ? format(total.getAsDouble(), meter.unit()) : NO_VALUE;
    }

    /** An infinite total means unlimited (the JVM reports -1 for an undefined limit). */
    private static String format(double value, MetricUnit unit) {
        return Double.isInfinite(value)
                ? observabilityMsg().unlimited()
                : ValueFormat.parts(value, unit).joined();
    }
}
