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
package org.jboss.hal.resources;

import org.jboss.elemento.Id;

/**
 * OUIA IDs used for QA element identification. All IDs follow the {@code hal-op-<segment>-<segment>-...} naming convention and
 * are synchronized with the dave test suite.
 *
 * <p>
 * There are two kinds of OUIA IDs:
 *
 * <ol>
 * <li><strong>Static IDs</strong> — string constants defined in this interface (e.g. {@link #MASTHEAD}, {@link #ADD_BTN}).
 * Use these for singleton components where only one instance is visible at a time.</li>
 * <li><strong>Dynamic IDs</strong> — composed at runtime via {@link #ouia(String, String...)} (e.g.
 * {@code ouia("operation", op.name(), "execute", "btn")}). Use these for multi-instance components where several instances
 * coexist on the same page and need distinguishing IDs.</li>
 * </ol>
 *
 * <p>
 * <strong>Known limitation:</strong> When creating dependent resources on the fly (via capability references), multiple add
 * modals can stack on top of each other — all sharing the same static {@link #ADD_MODAL}, {@link #ADD_BTN}, and
 * {@link #CANCEL_BTN} IDs. Tests should target the topmost (last-in-DOM) modal to interact with the active one.
 */
public interface OuiaIds {

    String ADD_BTN = "hal-op-add-btn";
    String ADD_MODAL = "hal-op-add-modal";
    String BOOTSTRAP_SELECT_BTN = "hal-op-bootstrap-select-btn";
    String CANCEL_BTN = "hal-op-cancel-btn";
    String CLOSE_BTN = "hal-op-close-btn";
    String DASHBOARD_DEPLOYMENT_CARD = "hal-op-dashboard-deployment-card";
    String DASHBOARD_DOCUMENTATION_CARD = "hal-op-dashboard-documentation-card";
    String DASHBOARD_HEALTH_CARD = "hal-op-dashboard-health-card";
    String DASHBOARD_HOST_CARD = "hal-op-dashboard-host-card";
    String DASHBOARD_JVM_CARD = "hal-op-dashboard-jvm-card";
    String DASHBOARD_LOG_CARD = "hal-op-dashboard-log-card";
    String DASHBOARD_MEMORY_CARD = "hal-op-dashboard-memory-card";
    String DASHBOARD_OVERVIEW_CARD = "hal-op-dashboard-overview-card";
    String DASHBOARD_STATUS_CARD = "hal-op-dashboard-status-card";
    String DELETE_BTN = "hal-op-delete-btn";
    String DELETE_MODAL = "hal-op-delete-modal";
    String EDIT_BTN = "hal-op-edit-btn";
    String ENDPOINT_ADD_BTN = "hal-op-endpoint-add-btn";
    String ENDPOINT_SELECTOR = "hal-op-endpoint-selector";
    String ENDPOINT_CANCEL_BTN = "hal-op-endpoint-cancel-btn";
    String ENDPOINT_CONNECT_BTN = "hal-op-endpoint-connect-btn";
    String ENDPOINT_MODAL = "hal-op-endpoint-modal";
    String ENDPOINT_PING_BTN = "hal-op-endpoint-ping-btn";
    String ENDPOINT_SELECT_BTN = "hal-op-endpoint-select-btn";
    String ENDPOINT_TABLE = "hal-op-endpoint-table";
    String ENDPOINT_TABLE_ADD_BTN = "hal-op-endpoint-table-add-btn";
    String EXECUTE_BTN = "hal-op-execute-btn";
    String EXECUTE_MODAL = "hal-op-execute-modal";
    String EXPRESSION_CANCEL_BTN = "hal-op-expression-cancel-btn";
    String EXPRESSION_MODAL = "hal-op-expression-modal";
    String EXPRESSION_OK_BTN = "hal-op-expression-ok-btn";
    String FIND_RESOURCE_CANCEL_BTN = "hal-op-find-resource-cancel-btn";
    String FIND_RESOURCE_MODAL = "hal-op-find-resource-modal";
    String FIND_RESOURCE_SEARCH_BTN = "hal-op-find-resource-search-btn";
    String ITEM_COUNT = "hal-op-item-count";
    String LOG_CHOOSE_BTN = "hal-op-log-choose-btn";
    String LOG_SHOW_BTN = "hal-op-log-show-btn";
    String MAIN = "hal-op-main";
    String MASTHEAD = "hal-op-masthead";
    String MODEL_GRAPH_INDICATOR = "hal-op-model-graph-indicator";
    String MASTHEAD_LOGO = "hal-op-masthead-logo";
    String MASTHEAD_TOOLBAR = "hal-op-masthead-toolbar";
    String MODEL_BROWSER_ATTRIBUTES_FILTER = "hal-op-model-browser-attributes-filter";
    String MODEL_BROWSER_BACK_BTN = "hal-op-model-browser-back-btn";
    String MODEL_BROWSER_COLLAPSE_BTN = "hal-op-model-browser-collapse-btn";
    String MODEL_BROWSER_FIND_BTN = "hal-op-model-browser-find-btn";
    String MODEL_BROWSER_FORWARD_BTN = "hal-op-model-browser-forward-btn";
    String MODEL_BROWSER_GLOBAL_OPS_SWITCH = "hal-op-model-browser-global-ops-switch";
    String MODEL_BROWSER_HOME_BTN = "hal-op-model-browser-home-btn";
    String MODEL_BROWSER_OPERATIONS_FILTER = "hal-op-model-browser-operations-filter";
    String MODEL_BROWSER_REFRESH_BTN = "hal-op-model-browser-refresh-btn";
    String MODEL_BROWSER_TREE = "hal-op-model-browser-tree";
    String NAV = "hal-op-nav";
    String NOTIFICATION_BADGE = "hal-op-notification-badge";
    String NAV_CONFIGURATION = "hal-op-nav-configuration";
    String NAV_DASHBOARD = "hal-op-nav-dashboard";
    String NAV_DEPLOYMENTS = "hal-op-nav-deployments";
    String NAV_MODEL_BROWSER = "hal-op-nav-model-browser";
    String NAV_OBSERVABILITY = "hal-op-nav-observability";
    String NAV_MODEL_CATALOG = "hal-op-nav-model-catalog";
    String NAV_RUNTIME = "hal-op-nav-runtime";
    String NAV_TASKS = "hal-op-nav-tasks";
    String NOTIFICATION_CLEAR_ALL = "hal-op-notification-clear-all";
    String NOTIFICATION_MARK_ALL_READ = "hal-op-notification-mark-all-read";
    String NOTIFICATION_UNCLEAR_LAST = "hal-op-notification-unclear-last";
    String PAGE_CONFIGURATION = "hal-op-page-configuration";
    String PAGE_CATALOG = "hal-op-page-catalog";
    String PAGE_CATALOG_SIDEBAR = "hal-op-page-catalog-sidebar";
    String PAGE_CATALOG_TABLE = "hal-op-page-catalog-table";
    String PAGE_CATALOG_TOOLBAR = "hal-op-page-catalog-toolbar";
    String PAGE_DASHBOARD = "hal-op-page-dashboard";
    String PAGE_DASHBOARD_HEADER = "hal-op-page-dashboard-header";
    String PAGE_DEPLOYMENTS = "hal-op-page-deployments";
    String PAGE_ERROR = "hal-op-page-error";
    String PAGE_MODEL_BROWSER = "hal-op-page-model-browser";
    String PAGE_NO_DATA = "hal-op-page-no-data";
    String PAGE_NOT_FOUND = "hal-op-page-not-found";
    String PAGE_OBSERVABILITY = "hal-op-page-observability";
    String PAGE_OBSERVABILITY_HEADER = "hal-op-page-observability-header";
    String PAGE_OBSERVABILITY_TOOLBAR = "hal-op-page-observability-toolbar";
    String PAGE_RUNTIME = "hal-op-page-runtime";
    String PAGE_TASKS = "hal-op-page-tasks";
    String PAGE_TASKS_HEADER = "hal-op-page-tasks-header";
    String REFRESH_BTN = "hal-op-refresh-btn";
    String RESET_BTN = "hal-op-reset-btn";
    String RESOURCE_BREADCRUMB = "hal-op-resource-breadcrumb";
    String RESOURCE_HEADER = "hal-op-resource-header";
    String RESOURCE_LIST_ADD_BTN = "hal-op-resource-list-add-btn";
    String RESOURCE_LIST_EMPTY = "hal-op-resource-list-empty";
    String RESOURCE_LIST_REFRESH_BTN = "hal-op-resource-list-refresh-btn";
    String RESOURCE_TABS = "hal-op-resource-tabs";
    String SAVE_BTN = "hal-op-save-btn";
    String SEARCH_BTN = "hal-op-search-btn";
    String SEARCH_FILTER = "hal-op-search-filter";
    String STABILITY_DISMISS_BTN = "hal-op-stability-dismiss-btn";
    String THEME_SELECTOR = "hal-op-theme-selector";

    /**
     * Composes an OUIA ID with the {@code hal-op} prefix.
     *
     * @param first the first segment after the prefix
     * @param rest  additional segments
     * @return a composite OUIA ID like {@code hal-op-<first>-<rest[0]>-<rest[1]>-...}
     */
    static String ouia(String first, String... rest) {
        String[] parts = new String[1 + rest.length];
        parts[0] = first;
        System.arraycopy(rest, 0, parts, 1, rest.length);
        return Id.build("hal-op", parts);
    }
}
