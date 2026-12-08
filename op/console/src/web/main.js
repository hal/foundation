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

// External first
import { IntlMessageFormat } from "intl-messageformat";
import "dompurify";
import "@patternfly/patternfly/patternfly.css";
import "@patternfly/patternfly/patternfly-addons.css";
import "@patternfly/patternfly/patternfly-charts.css";
import "@patternfly/react-catalog-view-extension/dist/css/react-catalog-view-extension.css";
import "@patternfly-java/core";
import "@patternfly-java/finder";
import "@patternfly-java/codeeditor/dist/codeeditor";
import "@patternfly-java/charts/dist/charts";

// Variables second
import "./variables.css";

// Remaining (a-z)
import "./catalog.css";
import "./credential-reference.css";
import "./dashboard.css";
import "./expression.css";
import "./finder.css";
import "./jndi.css";
import "./model-browser.css";
import "./model-catalog.css";
import "./pick-list.css";
import "./record-table.css";
import "./resource.css";
import "./stability.css";
import "./tree-view.css";
import "./ui.css";
import "./universal-search.css";
import "./vertical-tabs.css";

// Message catalogs, loaded on demand by the compiled console app
const catalogs = import.meta.glob("../i18n/*.json", { import: "default" });
window.IntlMessageFormat = IntlMessageFormat;
window.halI18n = {
    locales: Object.keys(catalogs).map((path) => path.slice("../i18n/".length, -".json".length)),
    load: (locale) => catalogs[`../i18n/${locale}.json`](),
};

// Load J2CL-compiled console app
const script = document.createElement("script");
script.src = `${import.meta.env.BASE_URL}console.js`;
script.defer = true;
document.body.appendChild(script);