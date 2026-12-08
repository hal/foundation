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

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.processing.Filer;
import javax.lang.model.element.Modifier;

import org.jboss.hal.i18n.processor.MessageModel.ParamModel;
import org.jboss.hal.i18n.processor.MessageModel.ReturnKind;

import com.palantir.javapoet.ClassName;
import com.palantir.javapoet.CodeBlock;
import com.palantir.javapoet.FieldSpec;
import com.palantir.javapoet.JavaFile;
import com.palantir.javapoet.MethodSpec;
import com.palantir.javapoet.ParameterSpec;
import com.palantir.javapoet.TypeName;
import com.palantir.javapoet.TypeSpec;

/**
 * Writes the generated {@code <Bundle>Impl} source file for a validated {@link BundleModel} with JavaPoet, using only
 * JRE APIs supported by J2CL ({@code java.util.Map}, no reflection, no {@code String.format}).
 */
final class ImplWriter {

    private static final int MAX_MAP_OF_ENTRIES = 10;
    private static final ClassName CATALOG = ClassName.get("org.jboss.hal.i18n", "Catalog");
    private static final ClassName RICH_TEXT = ClassName.get("org.jboss.hal.i18n", "RichText");
    private static final ClassName SAFE_HTML = ClassName.get("org.gwtproject.safehtml.shared", "SafeHtml");
    private static final ClassName SAFE_HTML_UTILS = ClassName.get("org.gwtproject.safehtml.shared", "SafeHtmlUtils");
    private static final ClassName MAP = ClassName.get(Map.class);

    private final Filer filer;

    ImplWriter(Filer filer) {
        this.filer = filer;
    }

    void write(BundleModel bundle) throws IOException {
        ClassName bundleName = ClassName.get(bundle.packageName(), bundle.simpleName());
        ClassName implName = bundleName.peerClass(bundle.simpleName() + "Impl");

        TypeSpec.Builder type = TypeSpec.classBuilder(implName)
                .addModifiers(Modifier.PUBLIC, Modifier.FINAL)
                .addSuperinterface(bundleName)
                .addField(FieldSpec.builder(bundleName, "INSTANCE", Modifier.PUBLIC, Modifier.STATIC, Modifier.FINAL)
                        .initializer("new $T()", implName)
                        .build())
                .addMethod(MethodSpec.constructorBuilder().addModifiers(Modifier.PRIVATE).build());

        for (MessageModel message : bundle.messages()) {
            type.addMethod(buildMethod(bundle, message));
        }

        JavaFile.builder(bundle.packageName(), type.build()).skipJavaLangImports(true).build().writeTo(filer);
    }

    private MethodSpec buildMethod(BundleModel bundle, MessageModel message) {
        TypeName returnType = message.returnKind() == ReturnKind.SAFE_HTML ? SAFE_HTML : ClassName.get(String.class);
        MethodSpec.Builder method = MethodSpec.methodBuilder(message.methodName())
                .addAnnotation(Override.class)
                .addModifiers(Modifier.PUBLIC)
                .returns(returnType);
        for (ParamModel parameter : message.parameters()) {
            method.addParameter(ParameterSpec.builder(parameter.typeName(), parameter.name()).build());
        }
        method.addStatement(returnStatement(bundle, message));
        return method.build();
    }

    private CodeBlock returnStatement(BundleModel bundle, MessageModel message) {
        String key = bundle.simpleName() + "." + message.methodName();
        CodeBlock args = argsExpression(message);
        CodeBlock catalogCall = CodeBlock.of("$T.format($S, $S, $L)", CATALOG, key, message.english(), args);
        if (message.returnKind() == ReturnKind.SAFE_HTML) {
            return CodeBlock.of("return $T.sanitize($L)", RICH_TEXT, catalogCall);
        }
        return CodeBlock.of("return $L", catalogCall);
    }

    private CodeBlock argsExpression(MessageModel message) {
        List<ParamModel> parameters = message.parameters();
        if (parameters.isEmpty()) {
            return CodeBlock.of("$T.of()", MAP);
        }

        boolean escape = message.returnKind() == ReturnKind.SAFE_HTML;
        boolean asEntries = parameters.size() > MAX_MAP_OF_ENTRIES;
        List<CodeBlock> entries = new ArrayList<>();
        for (ParamModel parameter : parameters) {
            CodeBlock value = valueExpression(parameter, escape);
            entries.add(asEntries
                    ? CodeBlock.of("$T.entry($S, $L)", MAP, parameter.name(), value)
                    : CodeBlock.of("$S, $L", parameter.name(), value));
        }
        return CodeBlock.of("$T.$L($L)", MAP, asEntries ? "ofEntries" : "of", CodeBlock.join(entries, ", "));
    }

    private CodeBlock valueExpression(ParamModel parameter, boolean escape) {
        return switch (parameter.kind()) {
            case INT, LONG -> CodeBlock.of("(double) $N", parameter.name());
            case DOUBLE -> CodeBlock.of("$N", parameter.name());
            case ENUM -> CodeBlock.of("$N.name()", parameter.name());
            case STRING -> escape
                    ? CodeBlock.of("$T.htmlEscape($N)", SAFE_HTML_UTILS, parameter.name())
                    : CodeBlock.of("$N", parameter.name());
        };
    }
}
