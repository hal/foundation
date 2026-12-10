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

import java.util.ArrayList;
import java.util.List;

import org.jboss.elemento.IsElement;
import org.jboss.elemento.flow.FlowContext;
import org.jboss.elemento.flow.Task;
import org.jboss.elemento.logger.Logger;
import org.jboss.hal.meta.AddressTemplate;
import org.jboss.hal.meta.Segment;
import org.jboss.hal.resources.HalClasses;
import org.jboss.hal.resources.Keys;
import org.jboss.hal.resources.OuiaIds;
import org.patternfly.component.button.Button;
import org.patternfly.component.tooltip.Tooltip;
import org.patternfly.component.tree.TreeView;
import org.patternfly.component.tree.TreeViewItem;
import org.patternfly.core.OuiaSupport;

import elemental2.dom.HTMLElement;

import static org.jboss.elemento.Elements.div;
import static org.jboss.elemento.Elements.failSafeRemoveFromParent;
import static org.jboss.elemento.Elements.insertAfter;
import static org.jboss.elemento.flow.Flow.sequential;
import static org.jboss.hal.resources.HalClasses.halComponent;
import static org.jboss.hal.resources.HalClasses.tree;
import static org.jboss.hal.resources.ResourceMessages.resourceMsg;
import static org.jboss.hal.ui.UIContext.uic;
import static org.jboss.hal.ui.modelbrowser.ModelBrowserEngine.mbn2tvi;
import static org.jboss.hal.ui.modelbrowser.ModelBrowserMessages.modelBrowserMsg;
import static org.patternfly.async.AsyncStatus.pending;
import static org.patternfly.component.button.Button.button;
import static org.patternfly.component.page.PageSection.pageSection;
import static org.patternfly.component.toolbar.Toolbar.toolbar;
import static org.patternfly.component.toolbar.ToolbarContent.toolbarContent;
import static org.patternfly.component.toolbar.ToolbarGroup.toolbarGroup;
import static org.patternfly.component.toolbar.ToolbarGroupType.actionGroupPlain;
import static org.patternfly.component.toolbar.ToolbarItem.toolbarItem;
import static org.patternfly.component.tooltip.Tooltip.tooltip;
import static org.patternfly.component.tree.TreeView.treeView;
import static org.patternfly.component.tree.TreeViewType.selectableItems;
import static org.patternfly.icon.IconSets.far.squareMinus;
import static org.patternfly.icon.IconSets.fas.arrowLeft;
import static org.patternfly.icon.IconSets.fas.arrowRight;
import static org.patternfly.icon.IconSets.fas.house;
import static org.patternfly.icon.IconSets.fas.magnifyingGlass;
import static org.patternfly.icon.IconSets.fas.rotateRight;
import static org.patternfly.style.Classes.modifier;
import static org.patternfly.style.Padding.noPadding;
import static org.patternfly.style.Size.sm;
import static org.patternfly.style.Sticky.top;

/**
 * Left-side tree view panel of the model browser displaying the WildFly management resource hierarchy.
 * <p>
 * The tree supports lazy loading of child resources, back/forward navigation history, searching, direct address navigation, and
 * collapsing. A toolbar above the tree provides buttons for all navigation actions.
 */
class ModelBrowserTree implements IsElement<HTMLElement>, OuiaSupport<HTMLElement, ModelBrowserTree> {

    // ------------------------------------------------------ instance

    private static final Logger logger = Logger.getLogger(ModelBrowserTree.class.getName());
    private final ModelBrowser modelBrowser;
    private final History<TreeViewItem> history;
    private final Button backButton;
    private final Button forwardButton;
    private final TreeView treeView;
    private final HTMLElement root;
    private Tooltip backTooltip;
    private Tooltip forwardTooltip;

    ModelBrowserTree(ModelBrowser modelBrowser) {
        this.modelBrowser = modelBrowser;
        this.history = new History<>();

        treeView = treeView(selectableItems).guides()
                .ouiaId(OuiaIds.MODEL_BROWSER_TREE)
                .onSelect((event, treeViewItem, selected) -> navigate(treeViewItem, true));
        backButton = button().plain().icon(arrowLeft()).disabled()
                .ouiaId(OuiaIds.MODEL_BROWSER_BACK_BTN)
                .onClick((event, component) -> back());
        forwardButton = button().plain().icon(arrowRight()).disabled()
                .ouiaId(OuiaIds.MODEL_BROWSER_FORWARD_BTN)
                .onClick((event, component) -> forward());
        Button refreshButton = button().plain().icon(rotateRight())
                .ouiaId(OuiaIds.MODEL_BROWSER_REFRESH_BTN)
                .onClick((e, b) -> reload());
        Button homeButton = button().plain().icon(house())
                .ouiaId(OuiaIds.MODEL_BROWSER_HOME_BTN)
                .onClick((e, b) -> modelBrowser.home());
        Button findResource = button().plain()
                .icon(magnifyingGlass())
                .ouiaId(OuiaIds.MODEL_BROWSER_FIND_BTN)
                .onClick((e, b) -> {
                    boolean scoped = !modelBrowser.root.isRoot();
                    String rootAddress = scoped ? modelBrowser.root.toString() : selectedAddress();
                    new FindResource(b.element(), rootAddress, scoped).open();
                });
        GotoResource gotoResource = new GotoResource();
        Button collapseButton = button().plain().icon(squareMinus())
                .ouiaId(OuiaIds.MODEL_BROWSER_COLLAPSE_BTN)
                .onClick((e, b) -> treeView.collapse());

        root = div().css(halComponent(HalClasses.modelBrowser, tree))
                .add(pageSection().sticky(top).padding(noPadding)
                        .add(toolbar()
                                .addContent(toolbarContent()
                                        .addGroup(toolbarGroup(actionGroupPlain).css(modifier("wrap"))
                                                .addItem(toolbarItem().css(modifier("gap", sm))
                                                        .add(backButton))
                                                .addItem(toolbarItem().css(modifier("gap", sm))
                                                        .add(forwardButton))
                                                .addItem(toolbarItem().css(modifier("gap", sm))
                                                        .add(homeButton)
                                                        .add(tooltip(homeButton.element(), modelBrowserMsg().home())))
                                                .addItem(toolbarItem().css(modifier("gap", sm))
                                                        .add(refreshButton)
                                                        .add(tooltip(refreshButton.element(), resourceMsg().refresh())))
                                                .addItem(toolbarItem().css(modifier("gap", sm))
                                                        .add(findResource)
                                                        .add(tooltip(findResource.element(), modelBrowserMsg().findResourceTooltip())))
                                                .addItem(toolbarItem().css(modifier("gap", sm))
                                                        .add(gotoResource)
                                                        .add(tooltip(gotoResource.element(), modelBrowserMsg().gotoResourceTooltip())))
                                                .addItem(toolbarItem().css(modifier("gap", sm))
                                                        .add(collapseButton)
                                                        .add(tooltip(collapseButton.element(), modelBrowserMsg().collapseAll())))))))
                .add(pageSection().padding(noPadding).add(treeView))
                .element();
        initOuia();
    }

    @Override
    public String ouiaComponentType() {
        return "halOP/ModelBrowserTree";
    }

    @Override
    public ModelBrowserTree that() {
        return this;
    }

    @Override
    public HTMLElement element() {
        return root;
    }

    // ------------------------------------------------------ load

    void load(List<ModelBrowserNode> nodes) {
        treeView.clear();
        treeView.addItems(nodes, mbn2tvi(uic().dispatcher(), null));
    }

    void reload() {
        if (!treeView.selectedItems().isEmpty()) {
            treeView.selectedItems().get(0).refresh();
        } else {
            // no selection → load root
            modelBrowser.load();
        }
    }

    // ------------------------------------------------------ select

    void select(String identifier) {
        treeView.select(identifier);
    }

    void select(String parentIdentifier, String childIdentifier) {
        TreeViewItem parentItem = treeView.findItem(parentIdentifier);
        if (parentItem != null) {
            if (!parentItem.expanded() && parentItem.status() == pending) {
                parentItem.load().then(__ -> {
                    treeView.select(childIdentifier);
                    return null;
                });
            } else if (!parentItem.contains(childIdentifier)) {
                // child might have been added externally in CLI or other management tools
                parentItem.refresh().then(__ -> {
                    treeView.select(childIdentifier);
                    return null;
                });
            } else {
                treeView.select(childIdentifier);
            }
        } else {
            treeView.select(childIdentifier);
        }
    }

    void select(AddressTemplate template) {
        if (template.equals(modelBrowser.root)) {
            modelBrowser.home();
        } else {
            TreeViewItem item = treeView.findItem(template.identifier());
            if (item != null) {
                treeView.select(item);
            } else {
                sequential(new FlowContext(), loadItems(template)).subscribe(context -> {
                    if (context.isSuccessful()) {
                        // The template might contain invalid segments or no longer exist.
                        // Build a template up to the last valid segment.
                        AddressTemplate current = modelBrowser.root;
                        for (Segment segment : relativeSegments(current, template)) {
                            if (treeView.findItem(current.append(segment.key, segment.value).identifier()) == null) {
                                break;
                            }
                            current = current.append(segment.key, segment.value);
                        }
                        treeView.select(current.identifier());
                    } else {
                        logger.error("Unable to select template %s: %s", template, context.failure());
                    }
                });
            }
        }
    }

    void unselect() {
        treeView.unselect(false);
    }

    String selectedAddress() {
        if (!treeView.selectedItems().isEmpty()) {
            TreeViewItem tvi = treeView.selectedItems().get(0);
            ModelBrowserNode mbn = tvi.get(Keys.MODEL_BROWSER_NODE);
            if (mbn != null) {
                return mbn.template.toString();
            }
        }
        return "";
    }

    private List<Task<FlowContext>> loadItems(AddressTemplate template) {
        /*
         Relation between the template and the tree view item IDs:

         # Template with 3 segments → 6 item IDs
         subsystem=infinispan/cache-container=web/local-cache=sso
         s-subsystem-e-w
         s-subsystem-e-infinispan
         s-subsystem-e-infinispan-s-cache-container-e-w
         s-subsystem-e-infinispan-s-cache-container-e-web
         s-subsystem-e-infinispan-s-cache-container-e-web-s-local-cache-e-w
         s-subsystem-e-infinispan-s-cache-container-e-web-s-local-cache-e-sso

         # Template with 5 segments → 10 item IDs
         /core-service=management/access=authorization/constraint=application-classification/type=core/classification=deployment
         s-core-service-e-w
         s-core-service-e-management
         s-core-service-e-management-s-access-e-w
         s-core-service-e-management-s-access-e-authorization
         s-core-service-e-management-s-access-e-authorization-s-constraint-e-w
         s-core-service-e-management-s-access-e-authorization-s-constraint-e-application-classification
         s-core-service-e-management-s-access-e-authorization-s-constraint-e-application-classification-s-type-e-w
         s-core-service-e-management-s-access-e-authorization-s-constraint-e-application-classification-s-type-e-core
         s-core-service-e-management-s-access-e-authorization-s-constraint-e-application-classification-s-type-e-core-s-classification-e-w
         s-core-service-e-management-s-access-e-authorization-s-constraint-e-application-classification-s-type-e-core-s-classification-e-deployment
         */
        List<Task<FlowContext>> tasks = new ArrayList<>();
        AddressTemplate current = modelBrowser.root;
        for (Segment segment : relativeSegments(current, template)) {
            String wildcardItemId = current.append(segment.key, "*").identifier();
            String valueItemId = current.append(segment.key, segment.value).identifier();
            tasks.add(context -> treeView.load(wildcardItemId).then(items -> context.resolve()));
            tasks.add(context -> treeView.load(valueItemId).then(items -> context.resolve()));
            current = current.append(segment.key, segment.value);
        }
        return tasks;
    }

    private Iterable<Segment> relativeSegments(AddressTemplate root, AddressTemplate template) {
        return template.subTemplate(root.size(), template.size());
    }

    // ------------------------------------------------------ navigation

    private void back() {
        if (history.canGoBack()) {
            TreeViewItem treeViewItem = history.back();
            treeView.select(treeViewItem, true, false);
            navigate(treeViewItem, false);
        }
    }

    private void forward() {
        if (history.canGoForward()) {
            TreeViewItem treeViewItem = history.forward();
            treeView.select(treeViewItem, true, false);
            navigate(treeViewItem, false);
        }
    }

    private void navigate(TreeViewItem treeViewItem, boolean updateHistory) {
        if (updateHistory) {
            history.navigate(treeViewItem);
        }
        updateNavigationButtons();
        ModelBrowserNode node = treeViewItem.get(Keys.MODEL_BROWSER_NODE);
        if (node != null) {
            modelBrowser.detail.show(node);
        }
    }

    private void updateNavigationButtons() {
        backButton.disabled(!history.canGoBack());
        forwardButton.disabled(!history.canGoForward());

        if (history.canGoBack()) {
            ModelBrowserNode node = null;
            TreeViewItem treeViewItem = history.peekBack();
            if (treeViewItem != null) {
                node = treeViewItem.get(Keys.MODEL_BROWSER_NODE);
            }
            if (backTooltip == null) {
                backTooltip = tooltip(backButton.element(), "");
                insertAfter(backTooltip, backButton.element());
            }
            if (node != null) {
                backTooltip.text(modelBrowserMsg().goBackTo(node.template.toString()));
            }
        } else {
            failSafeRemoveFromParent(backTooltip);
            backTooltip = null;
        }

        if (history.canGoForward()) {
            ModelBrowserNode node = null;
            TreeViewItem treeViewItem = history.peekForward();
            if (treeViewItem != null) {
                node = treeViewItem.get(Keys.MODEL_BROWSER_NODE);
            }
            if (forwardTooltip == null) {
                forwardTooltip = tooltip(forwardButton.element(), "");
                insertAfter(forwardTooltip, forwardButton.element());
            }
            if (node != null) {
                forwardTooltip.text(modelBrowserMsg().goForwardTo(node.template.toString()));
            }
        } else {
            failSafeRemoveFromParent(forwardTooltip);
            forwardTooltip = null;
        }
    }
}
