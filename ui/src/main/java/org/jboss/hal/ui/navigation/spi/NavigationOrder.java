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
package org.jboss.hal.ui.navigation.spi;

/**
 * Order values of the built-in navigation items, in steps of 100. Use a value in between to place a new item next to a built-in
 * one (e.g. {@code NavigationOrder.RUNTIME + 50}).
 */
public interface NavigationOrder {

    int DASHBOARD = 100;
    int DEPLOYMENTS = 200;
    int CONFIGURATION = 300;
    int RUNTIME = 400;
    int TASKS = 500;
    int MODEL_BROWSER = 600;
    int MODEL_CATALOG = 700;
}
