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
package org.jboss.hal.op.task.statistics;

import java.util.function.Consumer;

import org.jboss.hal.dmr.Expression;
import org.jboss.hal.resources.Identifiers;
import org.jboss.hal.resources.OuiaIds;
import org.patternfly.component.ValidationStatus;
import org.patternfly.component.form.TextInput;
import org.patternfly.component.help.HelperText;
import org.patternfly.component.modal.Modal;

import elemental2.dom.Element;
import elemental2.dom.HTMLElement;

import static org.jboss.elemento.Elements.setVisible;
import static org.jboss.elemento.Elements.span;
import static org.jboss.elemento.EventType.keydown;
import static org.jboss.elemento.Key.Enter;
import static org.jboss.hal.op.task.statistics.StatisticsMessages.statisticsMsg;
import static org.jboss.hal.resources.ResourceMessages.resourceMsg;
import static org.jboss.hal.ui.brick.ExpressionBricks.renderExpression;
import static org.patternfly.component.button.Button.button;
import static org.patternfly.component.form.Form.form;
import static org.patternfly.component.form.FormGroup.formGroup;
import static org.patternfly.component.form.FormGroupControl.formGroupControl;
import static org.patternfly.component.form.FormGroupLabel.formGroupLabel;
import static org.patternfly.component.form.TextInput.textInput;
import static org.patternfly.component.help.HelperText.helperText;
import static org.patternfly.component.modal.Modal.modal;
import static org.patternfly.component.modal.ModalBody.modalBody;
import static org.patternfly.component.modal.ModalFooter.modalFooter;
import static org.patternfly.component.modal.ModalHeader.modalHeader;
import static org.patternfly.component.modal.ModalHeaderDescription.modalHeaderDescription;
import static org.patternfly.style.Size.md;

/**
 * Modal dialog that prompts the user to enter a new DMR expression in the format {@code ${expression:default}}. Validates
 * the input and invokes a callback with the expression string on successful entry.
 */
class NewExpressionModal {

    // ------------------------------------------------------ factory

    /** Creates a new expression modal with the given callback for accepted expressions. */
    static NewExpressionModal newExpressionModal(Consumer<String> callback) {
        return new NewExpressionModal(callback);
    }

    // ------------------------------------------------------ instance

    private static final String EXAMPLE_EXPRESSION = "${expression:default}";
    private final Consumer<String> callback;
    private final Modal modal;
    private final TextInput textInput;
    private final HelperText helperText;

    NewExpressionModal(Consumer<String> callback) {
        this.callback = callback;
        this.modal = modal().size(md).ouiaId(OuiaIds.EXPRESSION_MODAL);
        this.textInput = textInput("new-expression").applyTo(input ->
                input.on(keydown, event -> {
                    if (Enter.match(event)) {
                        event.preventDefault();
                        validate(input.element().value);
                    }
                }));
        this.helperText = helperText(statisticsMsg().invalidExpression(), ValidationStatus.error);
        setVisible(helperText, false);
    }

    /** Opens the modal dialog and focuses the expression text input. */
    void open() {
        modal.addHeader(modalHeader()
                        .addTitle(statisticsMsg().newExpression())
                        .addDescription(modalHeaderDescription()
                                .add(exampleDescription())))
                .addBody(modalBody()
                        .add(form().addGroup(formGroup(Identifiers.NEW_EXPRESSION).required()
                                .addLabel(formGroupLabel(statisticsMsg().expression()))
                                .addControl(formGroupControl()
                                        .addControl(textInput)
                                        .addHelperText(helperText)))))
                .addFooter(modalFooter()
                        .addButton(button(statisticsMsg().ok()).primary().ouiaId(OuiaIds.EXPRESSION_OK_BTN),
                                (e, m) -> validate(textInput.value()))
                        .addButton(button(resourceMsg().cancel()).link().ouiaId(OuiaIds.EXPRESSION_CANCEL_BTN),
                                (e, m) -> m.close()))
                .appendToBody()
                .open();
        textInput.input().element().focus();
    }

    private void validate(String value) {
        boolean expression = Expression.isExpression(value);
        setVisible(helperText, !expression);
        if (expression) {
            textInput.resetValidation();
            modal.close();
            callback.accept(value);
        } else {
            textInput.validated(ValidationStatus.error);
        }
    }

    private HTMLElement exampleDescription() {
        HTMLElement description = span().html(statisticsMsg().enterValidExpression(EXAMPLE_EXPRESSION)).element();
        // The message wraps the example in <code>. Replace it with the rendered expression.
        Element code = description.querySelector("code");
        if (code != null) {
            code.replaceWith(renderExpression(EXAMPLE_EXPRESSION));
        }
        return description;
    }
}
