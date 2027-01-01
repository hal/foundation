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

import java.util.List;

import org.jboss.elemento.Id;
import org.jboss.hal.model.observability.Meter;
import org.jboss.hal.model.observability.MetricSample;
import org.patternfly.component.modal.Modal;

import elemental2.dom.HTMLElement;

import static org.jboss.elemento.Elements.div;
import static org.jboss.elemento.Elements.removeChildrenFrom;
import static org.jboss.hal.op.observability.ObservabilityMessages.observabilityMsg;
import static org.patternfly.component.content.Content.content;
import static org.patternfly.component.content.ContentType.small;
import static org.patternfly.component.label.Label.label;
import static org.patternfly.component.modal.Modal.modal;
import static org.patternfly.component.modal.ModalBody.modalBody;
import static org.patternfly.component.modal.ModalHeader.modalHeader;
import static org.patternfly.component.modal.ModalHeaderTitle.modalHeaderTitle;
import static org.patternfly.component.table.Table.table;
import static org.patternfly.component.table.Tbody.tbody;
import static org.patternfly.component.table.Td.td;
import static org.patternfly.component.table.Th.th;
import static org.patternfly.component.table.Thead.thead;
import static org.patternfly.component.table.Tr.tr;
import static org.patternfly.component.tabs.Tab.tab;
import static org.patternfly.component.tabs.TabContent.tabContent;
import static org.patternfly.component.tabs.Tabs.tabs;
import static org.patternfly.style.Classes.util;
import static org.patternfly.style.Size.lg;

/** Shows one meter in a modal: a live chart and a snapshot of the raw samples. */
final class MeterModal {

    private static final String NO_VALUE = "–";

    private final String key;
    private final String dataTab;
    private final Modal modal;
    private final DetailChart chart;
    private final HTMLElement dataHolder;
    private Meter meter;

    MeterModal(Meter meter, List<Meter> meters, Runnable onClose) {
        this.key = meter.key();
        this.meter = meter;
        this.chart = new DetailChart(meter, meters);
        this.dataHolder = div().element();
        String chartTab = Id.unique("chart");
        this.dataTab = Id.unique("data");
        this.modal = modal().size(lg).top()
                .addHeader(modalHeader()
                        .addTitle(modalHeaderTitle().text(meter.name())
                                .add(label(meter.source().id()).compact().css(util("ml-sm")))))
                .addBody(modalBody()
                        .add(tabs()
                                .addItem(tab(chartTab, observabilityMsg().chart())
                                        .addContent(tabContent().add(div().css(util("pt-md")).add(chart))))
                                .addItem(tab(dataTab, observabilityMsg().data())
                                        .addContent(tabContent().add(dataHolder)))
                                .onSelect((event, tab, selected) -> {
                                    if (selected && dataTab.equals(tab.identifier())) {
                                        showData();
                                    }
                                })))
                .onClose((event, component) -> onClose.run())
                .appendToBody();
    }

    String key() {
        return key;
    }

    void open() {
        modal.open();
    }

    void close() {
        modal.close();
    }

    /**
     * Updates the chart; the data tab keeps its snapshot until it is selected again. {@code meters} is the whole snapshot,
     * needed for limits in other meters.
     */
    void update(Meter meter, List<Meter> meters) {
        this.meter = meter;
        chart.update(meter, meters);
    }

    // ------------------------------------------------------ data

    private void showData() {
        ChartPlan plan = ChartPlan.of(meter);
        DataRows data = DataRows.of(meter);
        removeChildrenFrom(dataHolder);
        if (data.capped()) {
            dataHolder.appendChild(content(small).css(util("pt-md"))
                    .text(observabilityMsg().newestReadings(ValueFormat.number(data.rows().size()),
                            ValueFormat.number(data.total())))
                    .element());
        }
        dataHolder.appendChild(table().compact()
                .addHead(thead().addRow(tr(Id.unique("head"))
                        .addItem(th("time").text(observabilityMsg().timeColumn()))
                        .addItem(th("statistic").text(observabilityMsg().statisticColumn()))
                        .addItem(th("value").text(observabilityMsg().valueColumn()))
                        .addItem(th("labels").text(observabilityMsg().labelsColumn()))))
                .addBody(tbody().addRows(data.rows(), row -> tr(Id.unique("row"))
                        .addItem(td(observabilityMsg().timeColumn()).text(DetailChart.time(row.sample().timestamp())))
                        // statistics are DMR values, not translated
                        .addItem(td(observabilityMsg().statisticColumn()).text(row.sample().statistic()))
                        .addItem(td(observabilityMsg().valueColumn()).text(value(plan, row.sample())))
                        .addItem(td(observabilityMsg().labelsColumn()).text(row.labels()))))
                .element());
    }

    private static String value(ChartPlan plan, MetricSample sample) {
        return sample.hasValue() && plan.defined(sample.value())
                ? ValueFormat.format(sample.value(), plan.unit(sample))
                : NO_VALUE;
    }
}
