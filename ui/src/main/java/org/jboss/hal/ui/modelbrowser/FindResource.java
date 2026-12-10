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
package org.jboss.hal.ui.modelbrowser;

import java.util.EnumSet;

import org.jboss.elemento.Id;
import org.jboss.elemento.Key;
import org.jboss.hal.meta.AddressTemplate;
import org.jboss.hal.meta.tree.TraverseContext;
import org.jboss.hal.meta.tree.TraverseContinuation;
import org.jboss.hal.meta.tree.TraverseOperation;
import org.jboss.hal.meta.tree.TraverseType;
import org.jboss.hal.resources.OuiaIds;
import org.jboss.hal.ui.component.ResourceAddressTypeahead;
import org.jboss.hal.ui.modelbrowser.ModelBrowserEvents.SelectInTree;
import org.patternfly.component.button.Button;
import org.patternfly.component.form.FormGroupControl;
import org.patternfly.component.form.Radio;
import org.patternfly.component.form.TextArea;
import org.patternfly.component.form.TextInput;
import org.patternfly.component.list.List;
import org.patternfly.component.list.ListItem;
import org.patternfly.component.modal.Modal;
import org.patternfly.core.Timeouts;
import org.patternfly.layout.flex.FlexItem;
import org.patternfly.layout.flex.Gap;

import elemental2.dom.HTMLElement;

import static elemental2.dom.DomGlobal.clearTimeout;
import static elemental2.dom.DomGlobal.setTimeout;
import static java.util.Arrays.stream;
import static java.util.stream.Collectors.toSet;
import static org.jboss.elemento.Elements.div;
import static org.jboss.elemento.Elements.removeChildrenFrom;
import static org.jboss.elemento.Elements.setVisible;
import static org.jboss.elemento.Elements.span;
import static org.jboss.elemento.Elements.strong;
import static org.jboss.elemento.EventType.keydown;
import static org.jboss.hal.resources.HalClasses.halComponent;
import static org.jboss.hal.resources.HalClasses.modelBrowser;
import static org.jboss.hal.resources.HalClasses.results;
import static org.jboss.hal.resources.ResourceMessages.resourceMsg;
import static org.jboss.hal.ui.UIContext.uic;
import static org.jboss.hal.ui.brick.EmptyStateBricks.noResults;
import static org.jboss.hal.ui.component.ResourceAddressTypeahead.resourceAddressTypeahead;
import static org.jboss.hal.ui.modelbrowser.ModelBrowserMessages.modelBrowserMsg;
import static org.patternfly.component.ValidationStatus.error;
import static org.patternfly.component.button.Button.button;
import static org.patternfly.component.divider.Divider.divider;
import static org.patternfly.component.divider.DividerType.hr;
import static org.patternfly.component.form.Form.form;
import static org.patternfly.component.form.FormGroup.formGroup;
import static org.patternfly.component.form.FormGroupControl.formGroupControl;
import static org.patternfly.component.form.FormGroupLabel.formGroupLabel;
import static org.patternfly.component.form.FormGroupRole.radiogroup;
import static org.patternfly.component.form.Radio.radio;
import static org.patternfly.component.form.TextArea.textArea;
import static org.patternfly.component.form.TextAreaResize.vertical;
import static org.patternfly.component.form.TextInput.textInput;
import static org.patternfly.component.help.HelperText.helperText;
import static org.patternfly.component.list.DescriptionList.descriptionList;
import static org.patternfly.component.list.DescriptionListDescription.descriptionListDescription;
import static org.patternfly.component.list.DescriptionListGroup.descriptionListGroup;
import static org.patternfly.component.list.DescriptionListTerm.descriptionListTerm;
import static org.patternfly.component.list.List.list;
import static org.patternfly.component.list.ListItem.listItem;
import static org.patternfly.component.modal.Modal.modal;
import static org.patternfly.component.modal.ModalBody.modalBody;
import static org.patternfly.component.modal.ModalFooter.modalFooter;
import static org.patternfly.component.popover.Popover.popover;
import static org.patternfly.component.popover.PopoverBody.popoverBody;
import static org.patternfly.component.popover.PopoverHeader.popoverHeader;
import static org.patternfly.layout.flex.Direction.column;
import static org.patternfly.layout.flex.Display.inlineFlex;
import static org.patternfly.layout.flex.Flex.flex;
import static org.patternfly.layout.flex.FlexItem.flexItem;
import static org.patternfly.layout.flex.Gap.sm;
import static org.patternfly.layout.grid.Grid.grid;
import static org.patternfly.layout.grid.GridItem.gridItem;
import static org.patternfly.style.Breakpoint.md;
import static org.patternfly.style.Breakpoints.breakpoints;
import static org.patternfly.style.Classes.search;
import static org.patternfly.style.Classes.util;
import static org.patternfly.style.Size.lg;
import static org.patternfly.token.Token.globalTextColorDisabled;

/**
 * Modal dialog to search for resources in the management model tree.
 * <p>
 * Users can search by name within a configurable scope (address, type, or name) using either contains or equals comparison. The
 * search traverses the model tree starting from an optional root address and can exclude specified subtrees. Matching resources
 * are displayed as clickable links that navigate to the resource in the tree.
 */
class FindResource {

    private final HTMLElement trigger;
    private final TraverseContinuation continuation;
    private final Modal searchModal;
    private final FlexItem searchResults;
    private final FlexItem status;
    private final FlexItem noResults;
    private final List matchingResources;
    private final FormGroupControl nameControl;
    private final TextInput nameInput;
    private final ResourceAddressTypeahead rootInput;
    private final TextArea excludeTextArea;
    private final Radio scopeAddressRadio;
    private final Radio scopeTypeRadio;
    private final Radio scopeNameRadio;
    private final Radio comparisonContainsRadio;
    private final Button searchButton;
    private double timeout;

    // ------------------------------------------------------ ui

    FindResource(HTMLElement trigger, String rootAddress, boolean scoped) {
        this.trigger = trigger;
        this.continuation = new TraverseContinuation();

        var baseId = "search-resource";
        var nameId = Id.build(baseId, "name");
        var rootId = Id.build(baseId, "root");
        var excludeId = Id.build(baseId, "exclude");
        var scopeId = Id.build(baseId, "scope");
        var comparisonId = Id.build(baseId, "comparison");

        // The examples (search term → resource address) are technical and not translated.
        var scopeDescription = descriptionList().horizontal().compact()
                .addItem(descriptionListGroup(Id.build(scopeId, "address-help"))
                        .addTerm(descriptionListTerm(modelBrowserMsg().scopeAddress()))
                        .addDescription(descriptionListDescription()
                                .add(div().text(modelBrowserMsg().scopeAddressDescription()))
                                .add(flex().display(inlineFlex).columnGap(sm)
                                        .add(span().add(strong().text("data")))
                                        .add(span().text("→"))
                                        .add(span()
                                                .add("/subsystem=")
                                                .add(strong().text("data"))
                                                .add("sources/")
                                                .add(strong().text("data"))
                                                .add("-source=ExampleDS")))))
                .addItem(descriptionListGroup(Id.build(scopeId, "type-help"))
                        .addTerm(descriptionListTerm(modelBrowserMsg().scopeType()))
                        .addDescription(descriptionListDescription()
                                .add(div().text(modelBrowserMsg().scopeTypeDescription()))
                                .add(flex().display(inlineFlex).columnGap(sm)
                                        .add(span().add(strong().text("data")))
                                        .add(span().text("→"))
                                        .add(span()
                                                .add("/subsystem=datasources/")
                                                .add(strong().text("data"))
                                                .add("-source=ExampleDS")))))
                .addItem(descriptionListGroup(Id.build(scopeId, "name-help"))
                        .addTerm(descriptionListTerm(modelBrowserMsg().scopeName()))
                        .addDescription(descriptionListDescription()
                                .add(div().text(modelBrowserMsg().scopeNameDescription()))
                                .add(flex().display(inlineFlex).columnGap(sm)
                                        .add(span().add(strong().text("example")))
                                        .add(span().text("→"))
                                        .add(span()
                                                .add("/subsystem=datasources/data-source=")
                                                .add(strong().text("Example"))
                                                .add("DS")))));

        var comparisonDescription = descriptionList().horizontal().compact()
                .addItem(descriptionListGroup(Id.build(comparisonId, "contains-help"))
                        .addTerm(descriptionListTerm(modelBrowserMsg().comparisonContains()))
                        .addDescription(descriptionListDescription()
                                .add(div()
                                        .text(modelBrowserMsg().comparisonContainsDescription()))
                                .add(flex().display(inlineFlex).columnGap(sm)
                                        .add(span().add(strong().text("example")))
                                        .add(span().text("→"))
                                        .add(span()
                                                .add("/subsystem=datasources/data-source=")
                                                .add(strong().text("Example"))
                                                .add("DS")))))
                .addItem(descriptionListGroup(Id.build(comparisonId, "equals-help"))
                        .addTerm(descriptionListTerm(modelBrowserMsg().comparisonEquals()))
                        .addDescription(descriptionListDescription()
                                .add(div().text(modelBrowserMsg().comparisonEqualsDescription()))
                                .add(flex().display(inlineFlex).columnGap(sm)
                                        .add(span().add(strong().text("exampleds")))
                                        .add(span().text("→"))
                                        .add(span()
                                                .add("/subsystem=datasources/data-source=")
                                                .add(strong().text("ExampleDS"))))));

        var scopeInfo = popover()
                .autoWidth()
                .addHeader(popoverHeader().text(modelBrowserMsg().scopeHelp()))
                .addBody(popoverBody()
                        .add(flex().direction(column).rowGap(Gap.md)
                                .addItem(flexItem().add(div().text(modelBrowserMsg().scopeHelpIntro())))
                                .addItem(flexItem().add(scopeDescription))
                                .addItem(flexItem().add(div().text(modelBrowserMsg().caseInsensitive())))));

        var comparisonInfo = popover()
                .autoWidth()
                .addHeader(popoverHeader().text(modelBrowserMsg().comparisonHelp()))
                .addBody(popoverBody()
                        .add(flex().direction(column).rowGap(Gap.md)
                                .addItem(flexItem().add(div().text(modelBrowserMsg().comparisonHelpIntro())))
                                .addItem(flexItem().add(comparisonDescription))
                                .addItem(flexItem().add(div().text(modelBrowserMsg().caseInsensitive())))));

        var nameFormGroup = formGroup(nameId).required()
                .addLabel(formGroupLabel(modelBrowserMsg().nameLabel()))
                .addControl(nameControl = formGroupControl()
                        .addControl(nameInput = textInput(nameId)
                                .applyTo(input -> input.autocomplete("off"))
                                .on(keydown, e -> {
                                    if (Key.Enter.match(e)) {
                                        search();
                                    }
                                })));

        rootInput = resourceAddressTypeahead(rootId).value(rootAddress);
        if (scoped) {
            rootInput.disabled(true);
        }
        rootInput.on(keydown, e -> {
            if (Key.Escape.match(e)) {
                if (rootInput.expanded()) {
                    e.stopPropagation();
                    rootInput.searchInput().collapse(false);
                }
            }
            if (Key.Enter.match(e)) {
                if (!rootInput.expanded()) {
                    search();
                }
            }
        });
        var rootFormGroup = formGroup(rootId)
                .addLabel(formGroupLabel(modelBrowserMsg().rootLabel()))
                .addControl(formGroupControl()
                        .add(rootInput)
                        .addHelperText(helperText(scoped
                                ? modelBrowserMsg().rootScoped()
                                : modelBrowserMsg().rootUnscoped())));

        var excludeFormGroup = formGroup(excludeId)
                .addLabel(formGroupLabel(modelBrowserMsg().excludeLabel()))
                .addControl(formGroupControl()
                        .addControl(excludeTextArea = textArea(excludeId)
                                .autoResize()
                                .resize(vertical)
                                .value("/core-service"))
                        .addHelperText(helperText(modelBrowserMsg().excludeHelp())));

        var scopeFormGroup = formGroup(scopeId).role(radiogroup)
                .addLabel(formGroupLabel(modelBrowserMsg().scopeLabel()).noPaddingTop()
                        .help(modelBrowserMsg().scopeHelp(), scopeInfo))
                .addControl(formGroupControl().inline()
                        .addRadio(scopeAddressRadio = radio(Id.build(scopeId, "address"), scopeId, modelBrowserMsg().scopeAddress()))
                        .addRadio(scopeTypeRadio = radio(Id.build(scopeId, "type"), scopeId, modelBrowserMsg().scopeType()))
                        .addRadio(scopeNameRadio = radio(Id.build(scopeId, "name"), scopeId, modelBrowserMsg().scopeName())
                                .value(true, false)));

        var comparisonFormGroup = formGroup(comparisonId).role(radiogroup)
                .addLabel(formGroupLabel(modelBrowserMsg().comparisonLabel()).noPaddingTop()
                        .help(modelBrowserMsg().comparisonHelp(), comparisonInfo))
                .addControl(formGroupControl().inline()
                        .addRadio(comparisonContainsRadio = radio(Id.build(comparisonId, "contains"),
                                comparisonId,
                                modelBrowserMsg().comparisonContains())
                                .value(true, false))
                        .addRadio(radio(Id.build(comparisonId, "equals"), comparisonId,
                                modelBrowserMsg().comparisonEquals())));

        var searchForm = form().horizontal()
                .add(grid().gutter().columns(breakpoints(md, 6))
                        .addItem(gridItem().span(12).add(nameFormGroup))
                        .addItem(gridItem().span(12).add(rootFormGroup))
                        .addItem(gridItem().span(12).add(excludeFormGroup))
                        .addItem(gridItem().span(6).add(scopeFormGroup))
                        .addItem(gridItem().span(6).add(comparisonFormGroup)));

        searchResults = flexItem()
                .add(flex().direction(column).rowGap(Gap.md)
                        .addItem(status = flexItem().css(util("text-truncate")))
                        .addItem(flexItem()
                                .add(matchingResources = list().css(halComponent(modelBrowser, search, results))
                                        .plain())));

        noResults = flexItem()
                .add(noResults(modelBrowserMsg().noMatchingResources()));

        searchModal = modal().css(halComponent(modelBrowser, search))
                .top()
                .size(lg)
                .ouiaId(OuiaIds.FIND_RESOURCE_MODAL)
                .addHeader(modelBrowserMsg().findResourceTitle())
                .addBody(modalBody()
                        .add(flex().direction(column).rowGap(Gap.md)
                                .addItem(flexItem().add(searchForm))
                                .addItem(flexItem().add(divider(hr)))
                                .addItem(searchResults)
                                .addItem(noResults)))
                .addFooter(modalFooter()
                        .addButton(searchButton = button(modelBrowserMsg().search()).primary()
                                .ouiaId(OuiaIds.FIND_RESOURCE_SEARCH_BTN)
                                .progress(false, modelBrowserMsg().searchInProgress())
                                .onClick((e, b) -> search()))
                        .addButton(button(resourceMsg().cancel()).link()
                                .ouiaId(OuiaIds.FIND_RESOURCE_CANCEL_BTN)
                                .onClick((e, b) -> close())))
                .appendToBody();
        setVisible(searchResults, false);
        setVisible(noResults, false);
    }

    // ------------------------------------------------------ state

    void open() {
        searchModal.open();
        nameInput.input().element().focus();
    }

    private void close() {
        endSearch();
        searchModal.close();
    }

    private void search() {
        if (continuation.running()) {
            continuation.stop();
        } else {
            if (nameInput.value().isEmpty()) {
                nameControl.addHelperText(helperText(modelBrowserMsg().mustNotBeEmpty(), error));
                nameInput.validated(error);
                // TODO Validate rootInput
            } else {
                nameControl.removeHelperText();
                nameInput.resetValidation();
                matchingResources.clear();
                removeChildrenFrom(status);
                status.style("color", globalTextColorDisabled.var);
                setVisible(searchResults, true);
                setVisible(noResults, false);

                var name = nameInput.value();
                var exclude = stream(excludeTextArea.value().split("\\r?\\n"))
                        .filter(s -> !s.trim().isEmpty())
                        .collect(toSet());
                var contains = comparisonContainsRadio.value();
                var rootTemplate = rootInput.addressTemplate() == null ? AddressTemplate.root() : rootInput.addressTemplate();
                timeout = setTimeout(__ -> searchButton.text(modelBrowserMsg().stop()).startProgress(), Timeouts.LOADING_TIMEOUT);
                uic().modelTree().traverse(continuation, rootTemplate, exclude, EnumSet.noneOf(TraverseType.class),
                                TraverseOperation.NOOP,
                                (template, undefined, traverseContext) -> {
                                    status.text(modelBrowserMsg().processing(template.toString()));
                                    var argument = "";
                                    if (scopeAddressRadio.value()) {
                                        argument = template.template;
                                    } else if (scopeTypeRadio.value()) {
                                        argument = template.last().key;
                                    } else if (scopeNameRadio.value()) {
                                        argument = template.last().value;
                                    }
                                    argument = argument == null ? "" : argument;
                                    var match = contains
                                            ? argument.toLowerCase().contains(name.toLowerCase())
                                            : argument.equalsIgnoreCase(name);
                                    if (match) {
                                        ListItem listItem = listItem()
                                                .add(button().link().inline().text(template.toString())
                                                        .onClick((e, b) -> {
                                                            SelectInTree.dispatch(trigger, template);
                                                            close();
                                                        }));
                                        matchingResources.addItem(listItem);
                                        listItem.element().scrollIntoView();
                                    }
                                })
                        .then(context -> {
                            results(context);
                            return null;
                        })
                        .catch_(error -> {
                            error(String.valueOf(error));
                            return null;
                        });
            }
        }
    }

    private void results(TraverseContext context) {
        if (matchingResources.isEmpty()) {
            setVisible(searchResults, false);
            setVisible(noResults, true);
        } else {
            removeChildrenFrom(status);
            status.style("color", "inherit")
                    .apply(e -> e.innerHTML = modelBrowserMsg().searchResult(matchingResources.size(),
                            context.processed()).asString());
        }
        endSearch();
    }

    private void error(String reason) {
        String failSafeReason = reason != null && !reason.isEmpty() ? reason : modelBrowserMsg().unknownError();
        status.text(modelBrowserMsg().searchError(failSafeReason));
        endSearch();
    }

    private void endSearch() {
        clearTimeout(timeout);
        searchButton.text(modelBrowserMsg().search()).stopProgress();
    }
}
