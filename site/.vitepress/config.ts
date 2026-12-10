///
///  Copyright 2024 Red Hat
///
///  Licensed under the Apache License, Version 2.0 (the "License");
///  you may not use this file except in compliance with the License.
///  You may obtain a copy of the License at
///
///      https://www.apache.org/licenses/LICENSE-2.0
///
///  Unless required by applicable law or agreed to in writing, software
///  distributed under the License is distributed on an "AS IS" BASIS,
///  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
///  See the License for the specific language governing permissions and
///  limitations under the License.
///

import { defineConfig } from "vitepress";

export default defineConfig({
    title: "HAL Foundation",
    description: "Documentation for the HAL management console (halOP & halOS)",
    base: "/foundation/",

    ignoreDeadLinks: [/^http:\/\/localhost/],

    themeConfig: {
        nav: [
            { text: "Features", link: "/features/overview" },
            { text: "Architecture", link: "/architecture/overview" },
            { text: "Model Graph Tools", link: "/model-graph-tools/" },
            { text: "Editions", link: "/editions/halop" },
            { text: "Development", link: "/development/building" },
            { text: "HAL Console", link: "https://hal.github.io/" },
        ],

        sidebar: [
            {
                text: "Features",
                items: [
                    { text: "Overview", link: "/features/overview" },
                    { text: "Dashboard", link: "/features/dashboard" },
                    { text: "Finder Navigation", link: "/features/finder" },
                    { text: "Model Browser", link: "/features/model-browser" },
                    {
                        text: "Resource Management",
                        link: "/features/resource-management",
                    },
                    { text: "Model Catalog", link: "/features/model-catalog" },
                    { text: "Universal Search", link: "/features/universal-search" },
                    { text: "Tasks", link: "/features/tasks" },
                    {
                        text: "Stability Level Highlighting",
                        link: "/features/stability",
                    },
                ],
            },
            {
                text: "Architecture",
                items: [
                    { text: "Overview", link: "/architecture/overview" },
                    { text: "Dashboard", link: "/architecture/dashboard-architecture" },
                    { text: "Task Framework", link: "/architecture/task-framework" },
                    {
                        text: "Resource Shell & SPI",
                        link: "/architecture/resource-shell-spi",
                    },
                    {
                        text: "Attribute Pipeline",
                        link: "/architecture/attribute-pipeline",
                    },
                    {
                        text: "Attribute Pipeline Coverage",
                        link: "/architecture/attribute-pipeline-coverage",
                    },
                    {
                        text: "Stability Highlighting",
                        link: "/architecture/stability-highlighting",
                    },
                ],
            },
            {
                text: "Model Graph Tools",
                items: [{ text: "Overview", link: "/model-graph-tools/" }],
            },
            {
                text: "Editions",
                items: [
                    { text: "halOP", link: "/editions/halop" },
                    { text: "halOS", link: "/editions/halos" },
                ],
            },
            {
                text: "Development",
                items: [
                    { text: "Building", link: "/development/building" },
                    { text: "Development Mode", link: "/development/dev-mode" },
                    { text: "Annotation Processors", link: "/development/annotation-processors" },
                    { text: "Internationalization", link: "/development/i18n" },
                    { text: "Test Automation", link: "/development/test-automation" },
                ],
            },
        ],

        socialLinks: [{ icon: "github", link: "https://github.com/hal/foundation" }],

        editLink: {
            pattern: "https://github.com/hal/foundation/edit/main/site/:path",
        },

        search: {
            provider: "local",
        },

        footer: {
            message: "Documentation for the HAL management console (halOP & halOS)",
        },
    },
});
