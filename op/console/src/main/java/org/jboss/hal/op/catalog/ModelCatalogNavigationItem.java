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
package org.jboss.hal.op.catalog;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.jboss.hal.mgt.ModelGraphAvailabilityEvent;
import org.jboss.hal.mgt.ModelGraphConnection;
import org.jboss.hal.resources.Identifiers;
import org.jboss.hal.resources.OuiaIds;
import org.jboss.hal.ui.navigation.spi.NavigationItemProvider;
import org.jboss.hal.ui.navigation.spi.NavigationOrder;

import elemental2.promise.Promise;

import static org.jboss.hal.op.ConsoleMessages.consoleMsg;

/** Navigation item for the model catalog page. Shown only while the model graph (MGT) is available. */
@ApplicationScoped
public class ModelCatalogNavigationItem implements NavigationItemProvider {

    private final ModelGraphConnection modelGraphConnection;

    @Inject
    public ModelCatalogNavigationItem(ModelGraphConnection modelGraphConnection) {
        this.modelGraphConnection = modelGraphConnection;
    }

    @Override
    public String path() {
        return Identifiers.NAV_MODEL_CATALOG;
    }

    @Override
    public String label() {
        return consoleMsg().navModelCatalog();
    }

    @Override
    public int order() {
        return NavigationOrder.MODEL_CATALOG;
    }

    @Override
    public String ouiaId() {
        return OuiaIds.NAV_MODEL_CATALOG;
    }

    @Override
    public Promise<Boolean> available() {
        return Promise.resolve(modelGraphConnection.available());
    }

    @Override
    public void reevaluateOn(Runnable reevaluate) {
        ModelGraphAvailabilityEvent.listen(details -> reevaluate.run());
    }
}
