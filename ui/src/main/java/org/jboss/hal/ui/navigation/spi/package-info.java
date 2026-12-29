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
/**
 * SPI for the primary (masthead) navigation. Pages contribute top-level navigation items by implementing
 * {@link org.jboss.hal.ui.navigation.spi.NavigationItemProvider} as CDI beans. The
 * {@link org.jboss.hal.ui.navigation.spi.NavigationItemRegistry} collects all providers, orders their items by
 * {@link org.jboss.hal.ui.navigation.spi.NavigationItemProvider#order() order} (see
 * {@link org.jboss.hal.ui.navigation.spi.NavigationOrder}) and shows each item only while its asynchronous
 * {@link org.jboss.hal.ui.navigation.spi.NavigationItemProvider#available() condition} holds.
 * {@link org.jboss.hal.ui.navigation.spi.NavigationConditions} provides common conditions.
 * <p>
 * The SPI controls the navigation items only and does not guard routes: pages with a condition must handle their own
 * unavailable state when reached by a deep link.
 */
package org.jboss.hal.ui.navigation.spi;
