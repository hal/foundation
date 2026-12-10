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
package org.jboss.hal.ui.brick;

import org.jboss.hal.core.Humanize;
import org.jboss.hal.mgt.ModelGraphType;
import org.patternfly.component.label.Label;
import org.patternfly.style.Color;

import static org.patternfly.component.label.Label.label;

public final class ModelBricks {

    public static Label typeLabel(String type) {
        return typeLabel(type, false);
    }

    public static Label typeLabel(String type, boolean compact) {
        return label(type, typeText(type), typeColor(type)).compact(compact);
    }

    /** The localized label of a result type, or the humanized type if it isn't a known model graph type. */
    private static String typeText(String type) {
        ModelGraphType modelGraphType = ModelGraphType.of(type);
        return modelGraphType != null ? modelGraphType.singularLabel() : Humanize.capitalCase(type);
    }

    private static Color typeColor(String type) {
        return switch (type) {
            case "attribute" -> Color.blue;
            case "resource" -> Color.green;
            case "operation" -> Color.purple;
            case "capability" -> Color.teal;
            default -> Color.grey;
        };
    }
}
