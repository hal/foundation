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
package org.jboss.hal.op.endpoint;

import org.jboss.elemento.By;
import org.jboss.elemento.Id;
import org.jboss.elemento.IsElement;

import elemental2.dom.Element;
import elemental2.dom.HTMLElement;

import static elemental2.dom.DomGlobal.location;
import static org.jboss.elemento.Elements.div;
import static org.jboss.elemento.Elements.p;
import static org.jboss.elemento.Elements.span;
import static org.jboss.hal.op.bootstrap.BootstrapMessages.bootstrapMsg;
import static org.jboss.hal.resources.HalClasses.halModifier;
import static org.patternfly.component.ComponentMessages.componentMessages;
import static org.patternfly.component.codeblock.CodeBlock.codeBlock;
import static org.patternfly.component.expandable.ExpandableSection.expandableSection;
import static org.patternfly.component.expandable.ExpandableSectionContent.expandableSectionContent;
import static org.patternfly.component.expandable.ExpandableSectionToggle.expandableSectionToggle;
import static org.patternfly.component.popover.Popover.popover;
import static org.patternfly.style.Classes.helpText;

/**
 * Informational element explaining that HAL runs in standalone mode and needs a management interface connection. Displays
 * instructions for adding an allowed CORS origin and CLI commands for both standalone and domain modes.
 */
class EndpointDescription implements IsElement<HTMLElement> {

    // CLI syntax, passed as message arguments so that it's never translated
    private static final String HOST_PRIMARY = "/host=primary";
    private static final String RELOAD_HOST_PRIMARY = "reload --host=primary";

    private final HTMLElement root;

    EndpointDescription() {
        String allowedOriginId = Id.unique();
        HTMLElement description = p().html(bootstrapMsg().standaloneModeDescription(location.origin)).element();
        // The message marks the term "allowed origin" with <em>. Replace it with a span that triggers the popover.
        Element em = description.querySelector("em");
        if (em != null) {
            em.replaceWith(span().css(halModifier(helpText))
                    .id(allowedOriginId)
                    .text(em.textContent)
                    .element());
        }
        this.root = div()
                .add(description)
                .add(expandableSection()
                        .addToggle(expandableSectionToggle(componentMessages().showMore(),
                                componentMessages().showLess()))
                        .addContent(expandableSectionContent()
                                .add(p().html(bootstrapMsg().allowedOriginCliDescription(location.origin, HOST_PRIMARY,
                                        RELOAD_HOST_PRIMARY)))
                                .add(codeBlock()
                                        .code("/core-service=management/management-interface=http-interface:list-add(name=allowed-origins,value=" + location.origin + ")\nreload"))))
                .add(popover()
                        .trigger(By.id(allowedOriginId))
                        .addHeader(bootstrapMsg().allowedOriginHeader())
                        .addBody(bootstrapMsg().allowedOriginDescription()))
                .element();
    }

    @Override
    public HTMLElement element() {
        return root;
    }
}
