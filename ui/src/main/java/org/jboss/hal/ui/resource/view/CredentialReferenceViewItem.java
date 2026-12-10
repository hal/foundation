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
package org.jboss.hal.ui.resource.view;

import org.jboss.hal.ui.navigation.Highlight;
import org.jboss.hal.ui.resource.PipelineContext;
import org.jboss.hal.ui.resource.ResolvedAttribute;
import org.jboss.hal.ui.resource.pipeline.CredentialReferenceHandler;
import org.jboss.hal.ui.resource.pipeline.CredentialReferenceHandler.Mode;
import org.jboss.hal.ui.resource.pipeline.Pipeline;

import elemental2.dom.HTMLElement;

import static org.jboss.elemento.Elements.span;
import static org.jboss.hal.dmr.ModelDescriptionConstants.ALIAS;
import static org.jboss.hal.dmr.ModelDescriptionConstants.CLEAR_TEXT;
import static org.jboss.hal.dmr.ModelDescriptionConstants.STORE;
import static org.jboss.hal.resources.HalClasses.credentialReference;
import static org.jboss.hal.resources.HalClasses.halComponent;
import static org.jboss.hal.resources.HalClasses.resource;
import static org.jboss.hal.resources.HalClasses.view;
import static org.jboss.hal.ui.UiMessages.uiMsg;
import static org.jboss.hal.ui.resource.shell.ResourceShellMessages.resourceShellMsg;
import static org.patternfly.component.Severity.info;
import static org.patternfly.component.Severity.success;
import static org.patternfly.component.button.Button.button;
import static org.patternfly.component.label.Label.label;
import static org.patternfly.component.list.DescriptionListDescription.descriptionListDescription;
import static org.patternfly.component.list.DescriptionListGroup.descriptionListGroup;
import static org.patternfly.layout.flex.AlignItems.center;
import static org.patternfly.layout.flex.Flex.flex;
import static org.patternfly.layout.flex.Gap.sm;

/**
 * View item for credential reference composite attributes. Shows mode-dependent display: credential store reference with store
 * + alias, clear text with masked password, or "undefined".
 */
public class CredentialReferenceViewItem extends AbstractViewItem {

    private static final String MASKED = "••••••••";
    private final HTMLElement valueElement;
    private final HTMLElement root;

    public CredentialReferenceViewItem(PipelineContext context, String identifier, ResolvedAttribute attribute) {
        super(identifier, attribute);
        this.valueElement = ViewItemBricks.valueElement(context, attribute, this::definedValue);
        this.root = descriptionListGroup(identifier)
                .addTerm(ViewItemBricks.label(context, attribute.description()))
                .addDescription(descriptionListDescription().add(valueElement))
                .element();
    }

    private HTMLElement definedValue(PipelineContext context, ResolvedAttribute attribute) {
        Mode mode = CredentialReferenceHandler.mode(attribute.value());
        HTMLElement root = flex().css(halComponent(resource, view, credentialReference))
                .alignItems(center).columnGap(sm)
                .element();

        switch (mode) {
            case STORE_REFERENCE:
                buildStoreReference(context, root, attribute);
                break;
            case CLEAR_TEXT:
                buildClearText(root, attribute);
                break;
            default:
                root.appendChild(span().text(uiMsg().credentialReferenceNotConfigured()).element());
                break;
        }
        return root;
    }

    private void buildStoreReference(PipelineContext context, HTMLElement root, ResolvedAttribute attribute) {
        ResolvedAttribute storeAttribute = attribute.child(STORE);
        ResolvedAttribute aliasAttribute = attribute.child(ALIAS);
        ViewItem storeItem = Pipeline.instance().viewItem(context, storeAttribute);

        root.appendChild(label(Mode.STORE_REFERENCE.label()).status(success).icon(Mode.STORE_REFERENCE.icon).element());
        root.appendChild(storeItem.valueElement());
        if (aliasAttribute.isDefined()) {
            ViewItem aliasItem = Pipeline.instance().viewItem(context, aliasAttribute);
            root.appendChild(span().css(halComponent(resource, view, credentialReference))
                    .text("/").element());
            root.appendChild(aliasItem.valueElement());
        }
    }

    private void buildClearText(HTMLElement root, ResolvedAttribute attribute) {
        String clearTextValue = attribute.value().get(CLEAR_TEXT).asString();
        HTMLElement maskedElement = span().text(MASKED).element();
        HTMLElement showButton = button(resourceShellMsg().showCredential()).link().inline()
                .onClick((e, btn) -> {
                    if (MASKED.equals(maskedElement.textContent)) {
                        maskedElement.textContent = clearTextValue;
                        btn.text(resourceShellMsg().hideCredential());
                    } else {
                        maskedElement.textContent = MASKED;
                        btn.text(resourceShellMsg().showCredential());
                    }
                })
                .element();

        root.appendChild(label(Mode.CLEAR_TEXT.label()).status(info).icon(Mode.CLEAR_TEXT.icon).element());
        root.appendChild(maskedElement);
        root.appendChild(showButton);
    }

    @Override
    public HTMLElement valueElement() {
        return valueElement;
    }

    @Override
    public HTMLElement element() {
        return root;
    }

    @Override
    public boolean canHighlight(Highlight highlight) {
        return STORE.equals(highlight.name());
    }
}
