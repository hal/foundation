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
package org.jboss.hal.op.bootstrap;

import org.jboss.elemento.IsElement;
import org.jboss.hal.resources.OuiaIds;
import org.patternfly.component.content.Content;

import elemental2.dom.HTMLElement;

import static elemental2.dom.DomGlobal.location;
import static org.jboss.elemento.Elements.p;
import static org.jboss.elemento.Elements.pre;
import static org.jboss.hal.op.bootstrap.BootstrapMessages.bootstrapMsg;
import static org.patternfly.component.Severity.danger;
import static org.patternfly.component.button.Button.button;
import static org.patternfly.component.content.Content.content;
import static org.patternfly.component.emptystate.EmptyState.emptyState;
import static org.patternfly.component.emptystate.EmptyStateActions.emptyStateActions;
import static org.patternfly.component.emptystate.EmptyStateBody.emptyStateBody;
import static org.patternfly.component.emptystate.EmptyStateFooter.emptyStateFooter;

/** Renders a {@link BootstrapError} as a PatternFly empty state with failure-specific header, details, and a recovery action. */
public class BootstrapErrorElement implements IsElement<HTMLElement> {

    // ------------------------------------------------------ factory

    /** Creates a new bootstrap error element for the given error. */
    public static BootstrapErrorElement bootstrapError(BootstrapError error) {
        return new BootstrapErrorElement(error);
    }

    // ------------------------------------------------------ instance

    private final HTMLElement root;

    BootstrapErrorElement(BootstrapError error) {
        String selectUrl = location.origin + location.pathname;
        this.root = emptyState()
                .status(danger)
                .text(header(error))
                .addBody(emptyStateBody()
                        .add(details(error)))
                .addFooter(emptyStateFooter()
                        .addActions(emptyStateActions()
                                .add(button(bootstrapMsg().selectManagementInterface(), selectUrl).primary()
                                        .ouiaId(OuiaIds.BOOTSTRAP_SELECT_BTN))))
                .element();
    }

    private String header(BootstrapError error) {
        switch (error.failure()) {
            case NO_ENDPOINT_SPECIFIED:
                return bootstrapMsg().noEndpointSpecifiedTitle();
            case NO_ENDPOINT_FOUND:
                return bootstrapMsg().noEndpointFoundTitle();
            case NOT_AN_ENDPOINT:
                return bootstrapMsg().notAnEndpointTitle();
            case NETWORK_ERROR:
                return bootstrapMsg().networkErrorTitle();
            case UNKNOWN:
                return bootstrapMsg().unknownErrorTitle();
        }
        return bootstrapMsg().unknownErrorTitle();
    }

    private HTMLElement details(BootstrapError error) {
        Content textContent = content();
        switch (error.failure()) {
            case NO_ENDPOINT_SPECIFIED:
                textContent.add(p().html(bootstrapMsg().noEndpointSpecified(error.data())));
                break;
            case NO_ENDPOINT_FOUND:
                textContent.add(p().html(bootstrapMsg().noEndpointFound(error.data())));
                break;
            case NOT_AN_ENDPOINT:
                textContent.add(p().html(bootstrapMsg().notAnEndpoint(error.data())));
                break;
            case NETWORK_ERROR:
                textContent.add(p().html(bootstrapMsg().networkError(error.data())));
                break;
            case UNKNOWN:
                textContent
                        .add(p().text(bootstrapMsg().unknownError()))
                        .add(pre().text(error.data()));
                break;
        }
        return textContent.element();
    }

    @Override
    public HTMLElement element() {
        return root;
    }
}
