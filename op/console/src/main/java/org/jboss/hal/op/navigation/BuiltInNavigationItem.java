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
package org.jboss.hal.op.navigation;

import java.util.function.Supplier;

import org.jboss.hal.ui.navigation.spi.NavigationItemProvider;

/**
 * Base class for the unconditional, built-in navigation items of halOP. The label is resolved lazily, since providers may be
 * created before the message bundles are loaded.
 */
public abstract class BuiltInNavigationItem implements NavigationItemProvider {

    private final String path;
    private final Supplier<String> label;
    private final int order;
    private final String ouiaId;

    protected BuiltInNavigationItem(String path, Supplier<String> label, int order, String ouiaId) {
        this.path = path;
        this.label = label;
        this.order = order;
        this.ouiaId = ouiaId;
    }

    @Override
    public String path() {
        return path;
    }

    @Override
    public String label() {
        return label.get();
    }

    @Override
    public int order() {
        return order;
    }

    @Override
    public String ouiaId() {
        return ouiaId;
    }
}
