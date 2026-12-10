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
package org.jboss.hal.ui.filter;

import java.util.ArrayList;
import java.util.List;

import org.jboss.hal.model.filter.AccessTypeAttribute;
import org.jboss.hal.model.filter.AccessTypeValue;
import org.jboss.hal.model.filter.DefinedAttribute;
import org.jboss.hal.model.filter.DeprecatedAttribute;
import org.jboss.hal.model.filter.ExpressionAttribute;
import org.jboss.hal.model.filter.ParametersAttribute;
import org.jboss.hal.model.filter.RequiredAttribute;
import org.jboss.hal.model.filter.ReturnValueAttribute;
import org.jboss.hal.model.filter.StorageAttribute;
import org.jboss.hal.model.filter.StorageValue;
import org.jboss.hal.model.filter.TypeValues;
import org.jboss.hal.model.filter.TypesAttribute;
import org.patternfly.component.label.Label;
import org.patternfly.filter.Filter;

import static org.jboss.hal.ui.filter.FilterMessages.filterMsg;
import static org.patternfly.component.label.Label.label;
import static org.patternfly.filter.FilterAttributeModifier.collectionRemove;

/**
 * Displays active filter selections as removable PatternFly labels.
 * <p>
 * Provides factory methods to create label groups for common filter attributes such as deprecation status, required
 * status, expression support, storage type, access type, and value types. Each label is closeable, allowing users to
 * remove individual filter criteria.
 */
public class FilterLabels {

    /** Creates labels for defined, required, deprecated, and expression filter attributes. */
    public static <T> List<Label> deReDeExLabels(Filter<T> filter) {
        List<Label> labels = new ArrayList<>();
        labels.addAll(booleanLabels(filter, DefinedAttribute.NAME, filterMsg().defined(), filterMsg().undefined()));
        labels.addAll(requiredLabels(filter));
        labels.addAll(deprecatedLabels(filter));
        labels.addAll(expressionLabels(filter));
        return labels;
    }

    /** Creates labels for required, deprecated, and expression filter attributes. */
    public static <T> List<Label> reDeExLabels(Filter<T> filter) {
        List<Label> labels = new ArrayList<>();
        labels.addAll(requiredLabels(filter));
        labels.addAll(deprecatedLabels(filter));
        labels.addAll(expressionLabels(filter));
        return labels;
    }

    /** Creates labels for the required/optional filter attribute. */
    public static <T> List<Label> requiredLabels(Filter<T> filter) {
        return booleanLabels(filter, RequiredAttribute.NAME, filterMsg().required(), filterMsg().optional());
    }

    /** Creates labels for the deprecated/not deprecated filter attribute. */
    public static <T> List<Label> deprecatedLabels(Filter<T> filter) {
        return booleanLabels(filter, DeprecatedAttribute.NAME, filterMsg().deprecated(), filterMsg().notDeprecated());
    }

    /** Creates labels for the expression allowed/not allowed filter attribute. */
    public static <T> List<Label> expressionLabels(Filter<T> filter) {
        return booleanLabels(filter, ExpressionAttribute.NAME, filterMsg().expressionsAllowed(),
                filterMsg().noExpressionsAllowed());
    }

    /** Creates labels for the storage and access type filter attributes. */
    public static <T> List<Label> storageAccessTypeLabels(Filter<T> filter) {
        List<Label> labels = new ArrayList<>();
        labels.addAll(storageLabels(filter));
        labels.addAll(accessTypeLabels(filter));
        return labels;
    }

    /** Creates labels for the storage (configuration/runtime) filter attribute. */
    public static <T> List<Label> storageLabels(Filter<T> filter) {
        List<Label> labels = new ArrayList<>();
        if (filter.defined(StorageAttribute.NAME)) {
            StorageValue storageValue = filter.<StorageValue>get(StorageAttribute.NAME).value();
            labels.add(label(storageValue.text)
                    .onClose((e, c) -> filter.reset(StorageAttribute.NAME)));
        }
        return labels;
    }

    /** Creates labels for the access type (read-write/read-only/metric) filter attribute. */
    public static <T> List<Label> accessTypeLabels(Filter<T> filter) {
        List<Label> labels = new ArrayList<>();
        if (filter.defined(AccessTypeAttribute.NAME)) {
            AccessTypeValue accessTypeValue = filter.<AccessTypeValue>get(AccessTypeAttribute.NAME).value();
            labels.add(label(accessTypeValue.text)
                    .onClose((e, c) -> filter.reset(AccessTypeAttribute.NAME)));
        }
        return labels;
    }

    /** Creates labels for the selected value type filter attributes. */
    public static <T> List<Label> typeLabels(Filter<T> filter) {
        List<Label> labels = new ArrayList<>();
        if (filter.defined(TypesAttribute.NAME)) {
            List<TypeValues> value = filter.<List<TypeValues>>get(TypesAttribute.NAME).value();
            for (TypeValues type : value) {
                labels.add(label(type.name).onClose((event, label) ->
                        filter.set(TypesAttribute.NAME, List.of(type), collectionRemove(ArrayList::new))));
            }
        }
        return labels;
    }

    /** Creates labels for the parameters and return value filter attributes. */
    public static <T> List<Label> parametersReturnValueLabels(Filter<T> filter) {
        List<Label> labels = new ArrayList<>();
        labels.addAll(booleanLabels(filter, ParametersAttribute.NAME, filterMsg().parameters(),
                filterMsg().noParameters()));
        labels.addAll(booleanLabels(filter, ReturnValueAttribute.NAME, filterMsg().returnValue(),
                filterMsg().noReturnValue()));
        return labels;
    }

    // ------------------------------------------------------ internal

    private static <T> List<Label> booleanLabels(Filter<T> filter, String filterAttribute, String true_, String false_) {
        List<Label> labels = new ArrayList<>();
        if (filter.defined(filterAttribute)) {
            Boolean value = filter.<Boolean>get(filterAttribute).value();
            labels.add(label(value ? true_ : false_).onClose((e, c) -> filter.reset(filterAttribute)));
        }
        return labels;
    }
}
