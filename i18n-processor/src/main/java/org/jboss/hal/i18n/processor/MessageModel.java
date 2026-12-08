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
package org.jboss.hal.i18n.processor;

import java.util.List;

import com.palantir.javapoet.TypeName;

/**
 * A single {@code @Message}-annotated method of a {@link org.jboss.hal.i18n.MessageBundle} interface.
 *
 * @param methodName the method name, used both as the fragment key and as the generated implementation's method name
 * @param english    the English ICU message format pattern, used as the English fallback; the
 *                   {@code Catalog} key is {@code <Bundle>.<method>}
 * @param javadoc    the trimmed Javadoc comment, used as the fragment description
 * @param parameters the method's parameters, in declaration order
 * @param returnKind whether the method returns {@code String} or {@code SafeHtml}
 */
public record MessageModel(String methodName, String english, String javadoc, List<ParamModel> parameters,
        ReturnKind returnKind) {

    /** The supported return types of a message method. */
    public enum ReturnKind {
        STRING,
        SAFE_HTML
    }

    /**
     * A single parameter of a message method.
     *
     * @param name     the parameter name
     * @param kind     the supported parameter kind, determining how the value is turned into the {@code Catalog} argument
     * @param typeName the type as it must appear in the generated method signature, derived from the parameter's
     *                 {@code TypeMirror} via {@code TypeName.get(...)}
     */
    public record ParamModel(String name, ParamKind kind, TypeName typeName) {

        /** The supported parameter kinds. */
        public enum ParamKind {
            INT,
            LONG,
            DOUBLE,
            STRING,
            ENUM
        }
    }
}
