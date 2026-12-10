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
package org.jboss.hal.mgt;

import static org.jboss.hal.mgt.MgtMessages.mgtMsg;

/** The result types of the model graph, as used by the search and catalog APIs. */
public enum ModelGraphType {

    ALL("all"),
    RESOURCE("resource"),
    ATTRIBUTE("attribute"),
    OPERATION("operation"),
    CAPABILITY("capability");

    /** The type as used by the MGT REST API. */
    public final String type;

    ModelGraphType(String type) {
        this.type = type;
    }

    public static ModelGraphType of(String type) {
        for (ModelGraphType resultType : values()) {
            if (resultType.type.equalsIgnoreCase(type)) {
                return resultType;
            }
        }
        return null;
    }

    /** Returns the localized label of this type, e.g. "Resources". */
    public String label() {
        switch (this) {
            case RESOURCE:
                return mgtMsg().typeResources();
            case ATTRIBUTE:
                return mgtMsg().typeAttributes();
            case OPERATION:
                return mgtMsg().typeOperations();
            case CAPABILITY:
                return mgtMsg().typeCapabilities();
            case ALL:
            default:
                return mgtMsg().typeAll();
        }
    }


    /** Returns the localized label of a single result of this type, e.g. "Resource". */
    public String singularLabel() {
        switch (this) {
            case RESOURCE:
                return mgtMsg().typeResource();
            case ATTRIBUTE:
                return mgtMsg().typeAttribute();
            case OPERATION:
                return mgtMsg().typeOperation();
            case CAPABILITY:
                return mgtMsg().typeCapability();
            case ALL:
            default:
                return mgtMsg().typeAll();
        }
    }
}
