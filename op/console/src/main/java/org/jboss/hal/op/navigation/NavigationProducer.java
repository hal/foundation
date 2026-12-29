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

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

import org.jboss.hal.resources.OuiaIds;
import org.patternfly.component.navigation.Navigation;
import org.patternfly.component.navigation.NavigationType.Horizontal;

/**
 * CDI producer for the primary horizontal {@link Navigation} component used in the masthead. The navigation is produced empty;
 * its items are contributed by {@link org.jboss.hal.ui.navigation.spi.NavigationItemProvider}s and managed by
 * {@link org.jboss.hal.ui.navigation.spi.NavigationItemRegistry}.
 */
public class NavigationProducer {

    /** Produces an empty, application-scoped horizontal navigation bar. */
    @Produces
    @ApplicationScoped
    public Navigation navigation() {
        return Navigation.navigation(Horizontal.primary).ouiaId(OuiaIds.NAV);
    }
}
