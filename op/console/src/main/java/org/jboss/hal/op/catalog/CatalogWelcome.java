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
package org.jboss.hal.op.catalog;

import org.jboss.elemento.IsElement;

import elemental2.dom.HTMLElement;

import static org.jboss.elemento.Elements.li;
import static org.jboss.elemento.Elements.p;
import static org.jboss.elemento.Elements.ul;
import static org.jboss.hal.dmr.ModelDescriptionConstants.CONFIGURATION;
import static org.jboss.hal.dmr.ModelDescriptionConstants.METRIC;
import static org.jboss.hal.dmr.ModelDescriptionConstants.READ_ONLY;
import static org.jboss.hal.dmr.ModelDescriptionConstants.READ_WRITE;
import static org.jboss.hal.dmr.ModelDescriptionConstants.RUNTIME;
import static org.jboss.hal.op.catalog.CatalogMessages.catalogMsg;
import static org.patternfly.component.content.Content.content;
import static org.patternfly.component.content.ContentType.h3;
import static org.patternfly.component.content.ContentType.h4;
import static org.patternfly.component.icon.Icon.icon;
import static org.patternfly.icon.IconSets.rhUi.warning;
import static org.patternfly.style.Status.warning;

class CatalogWelcome implements IsElement<HTMLElement> {

    // Values of the management model in the descriptions, passed as message arguments so that they're never translated
    private static final String EXAMPLE_ADDRESS = "/subsystem=datasources/data-source=ExampleDS";
    private static final String STRING_TYPE = "string";
    private static final String INT_TYPE = "int";
    private static final String BOOLEAN_TYPE = "boolean";

    private final HTMLElement root;

    CatalogWelcome() {
        root = content().editorial()
                .add(content(h3).text(catalogMsg().welcomeTitle()))
                .add(p().text(catalogMsg().welcomeIntro()))

                .add(content(h4).text(catalogMsg().gettingStartedTitle()))
                .add(p().text(catalogMsg().gettingStarted()))

                .add(content(h4).text(catalogMsg().typesTitle()))
                .add(ul()
                        .add(li().html(catalogMsg().typeResources(EXAMPLE_ADDRESS)))
                        .add(li().html(catalogMsg().typeAttributes(STRING_TYPE, INT_TYPE, BOOLEAN_TYPE,
                                READ_WRITE, READ_ONLY, METRIC, CONFIGURATION, RUNTIME)))
                        .add(li().html(catalogMsg().typeOperations()))
                        .add(li().html(catalogMsg().typeCapabilities())))

                .add(content(h4).text(catalogMsg().filtersTitle()))
                .add(p().text(catalogMsg().filters()))

                .add(content(h4).text(catalogMsg().verifyOnServerTitle()))
                .add(p().text(catalogMsg().verifyOnServerIntro()))
                .add(ul()
                        .add(li().text(catalogMsg().verifyMissing()))
                        .add(li().text(catalogMsg().verifySingle()))
                        .add(li().text(catalogMsg().verifyMultiple())))
                .add(p().add(icon(warning()).status(warning).inline())
                        .add(" ") // separates the icon from the text
                        .add(catalogMsg().verifyWarning()))
                .element();
    }

    @Override
    public HTMLElement element() {
        return root;
    }
}
