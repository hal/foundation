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
package org.jboss.hal.op.configuration;

import jakarta.enterprise.context.Dependent;

import org.jboss.hal.meta.AddressTemplate;
import org.jboss.hal.resources.Identifiers;
import org.jboss.hal.ui.finder.ColumnProvider;
import org.patternfly.extension.finder.FinderColumn;

import static java.util.Collections.singletonList;
import static org.jboss.hal.op.configuration.ConfigurationMessages.configurationMsg;
import static org.jboss.hal.ui.finder.FinderBricks.crudColumn;

/** Finder column listing the system properties defined in the WildFly configuration. */
@Dependent
public class SystemPropertyColumn implements ColumnProvider {

    /** Column identifier used for registration and test IDs. */
    public static final String ID = Identifiers.SYSTEM_PROPERTY_COLUMN;
    private static final AddressTemplate TEMPLATE = AddressTemplate.ofTrusted("system-property=*");

    @Override
    public String identifier() {
        return ID;
    }

    @Override
    public FinderColumn get() {
        return crudColumn(ID, configurationMsg().systemPropertyColumn(), singletonList("value"),
                __ -> TEMPLATE, null);
    }
}
