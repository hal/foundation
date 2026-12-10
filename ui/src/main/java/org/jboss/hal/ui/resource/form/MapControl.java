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
package org.jboss.hal.ui.resource.form;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jboss.hal.dmr.ModelNode;
import org.jboss.hal.dmr.Property;
import org.jboss.hal.ui.resource.PipelineContext;
import org.jboss.hal.ui.resource.ResolvedAttribute;
import org.patternfly.component.form.FormGroupControl;
import org.patternfly.component.help.HelperText;
import org.patternfly.component.label.Label;
import org.patternfly.component.textinputgroup.FilterInputGroup;

import elemental2.dom.HTMLElement;

import static java.util.stream.Collectors.toList;
import static org.jboss.hal.ui.UiMessages.uiMsg;
import static org.jboss.hal.ui.resource.form.FormMessages.formMsg;
import static org.patternfly.component.ValidationStatus.error;
import static org.patternfly.component.textinputgroup.FilterInputGroup.filterInputGroup;

/**
 * {@link NativeControl} for free-form key-value map attributes. Uses a {@link FilterInputGroup} with {@code key=value} parsing.
 * Each entry appears as a removable label.
 */
public final class MapControl implements NativeControl<FilterInputGroup> {

    private Map<String, String> originalEntries;

    /** Returns the original entries captured at creation time. Used by {@link MapOperationStrategy}. */
    Map<String, String> originalEntries() {
        return originalEntries;
    }

    @Override
    public FilterInputGroup create(PipelineContext context, String identifier, ResolvedAttribute attribute) {
        originalEntries = new LinkedHashMap<>();
        if (attribute.value().isDefined()) {
            for (Property property : attribute.value().asPropertyList()) {
                originalEntries.put(property.getName(), property.getValue().asString());
            }
        }
        FilterInputGroup fi = filterInputGroup(identifier)
                .applyTo(inputElement -> {
                    inputElement.autocomplete("off");
                    inputElement.placeholder(formMsg().keyValuePlaceholder());
                })
                .textToLabel(this::parseKeyValue)
                .allowDuplicates(false);
        if (attribute.value().isDefined()) {
            setLabels(fi, originalEntries);
        } else if (attribute.description().nillable()) {
            fi.placeholder(uiMsg().valueUndefined());
        }
        return fi;
    }

    @Override
    public HTMLElement element(FilterInputGroup control) {
        return control.element();
    }

    @Override
    public ModelNode modelNode(FilterInputGroup control, ResolvedAttribute attribute) {
        Map<String, String> entries = currentEntries(control);
        if (entries.isEmpty()) {
            return new ModelNode();
        }
        ModelNode modelNode = new ModelNode();
        for (Map.Entry<String, String> entry : entries.entrySet()) {
            modelNode.get(entry.getKey()).set(entry.getValue());
        }
        return modelNode;
    }

    @Override
    public boolean isModifiedForNew(FilterInputGroup control, ResolvedAttribute attribute) {
        return !currentEntries(control).isEmpty();
    }

    @Override
    public boolean isModifiedForExisting(FilterInputGroup control, ResolvedAttribute attribute, boolean wasDefined) {
        Map<String, String> current = currentEntries(control);
        if (wasDefined) {
            return !originalEntries.equals(current);
        }
        return !current.isEmpty();
    }

    @Override
    public boolean validate(FilterInputGroup control, ResolvedAttribute attribute, FormGroupControl formGroupControl) {
        if (FormItemBricks.requiredOnItsOwn(attribute) && currentEntries(control).isEmpty()) {
            markInvalid(control);
            formGroupControl.addHelperText(FormItemBricks.requiredHelperText(attribute));
            return false;
        }
        return true;
    }

    @Override
    public void markInvalid(FilterInputGroup control) {
        control.validated(error);
    }

    @Override
    public void resetValidation(FilterInputGroup control) {
        control.resetValidation();
    }

    @Override
    public void disable(FilterInputGroup control) {
        control.disabled();
    }

    @Override
    public void afterSwitchedToNativeMode(FilterInputGroup control, ResolvedAttribute attribute) {
        if (attribute.value().isDefined() && !attribute.expression()) {
            setLabels(control, originalEntries);
        } else if (attribute.description().nillable()) {
            control.placeholder(uiMsg().valueUndefined());
        }
    }

    @Override
    public HelperText nativeHelperText() {
        return HelperText.helperText(formMsg().keyValueHelp());
    }

    // ------------------------------------------------------ internal

    Map<String, String> currentEntries(FilterInputGroup control) {
        Map<String, String> entries = new LinkedHashMap<>();
        for (Label label : control.labelGroup().items()) {
            String text = label.text();
            int eqIndex = text.indexOf('=');
            if (eqIndex > 0) {
                entries.put(text.substring(0, eqIndex), text.substring(eqIndex + 1));
            }
        }
        return entries;
    }

    private Label parseKeyValue(String text) {
        int eqIndex = text.indexOf('=');
        if (eqIndex <= 0) {
            return null;
        }
        String key = text.substring(0, eqIndex);
        String value = text.substring(eqIndex + 1);
        if (value.isEmpty()) {
            return null;
        }
        return Label.label(key + "=" + value).compact().closable();
    }

    private void setLabels(FilterInputGroup fi, Map<String, String> entries) {
        fi.labelGroup().clear();
        List<String> labelTexts = entries.entrySet().stream()
                .map(e -> e.getKey() + "=" + e.getValue())
                .collect(toList());
        fi.labelGroup().addItems(labelTexts, text -> fi.textToLabel().apply(text));
    }
}
