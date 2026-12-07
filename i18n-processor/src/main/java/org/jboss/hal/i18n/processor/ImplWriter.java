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
import java.io.Writer;
import java.util.List;

import javax.annotation.processing.Filer;
import javax.tools.JavaFileObject;

import org.jboss.hal.i18n.processor.MessageModel.ParamModel;
import org.jboss.hal.i18n.processor.MessageModel.ReturnKind;

/**
 * Writes the generated {@code <Bundle>Impl} source file for a validated {@link BundleModel}, using only JRE APIs
 * supported by J2CL ({@code java.util.Map}, no reflection, no {@code String.format}).
 */
final class ImplWriter {

    private static final int MAX_MAP_OF_ENTRIES = 10;

    private final Filer filer;

    ImplWriter(Filer filer) {
        this.filer = filer;
    }

    void write(BundleModel bundle) throws IOException {
        String implSimpleName = bundle.simpleName() + "Impl";
        String qualifiedName = bundle.packageName().isEmpty()
                ? implSimpleName
                : bundle.packageName() + "." + implSimpleName;
        boolean usesSafeHtml = bundle.messages().stream().anyMatch(m -> m.returnKind() == ReturnKind.SAFE_HTML);

        StringBuilder source = new StringBuilder();
        if (!bundle.packageName().isEmpty()) {
            source.append("package ").append(bundle.packageName()).append(";\n\n");
        }
        source.append("import java.util.Map;\n\n");
        source.append("import org.jboss.hal.i18n.Catalog;\n");
        if (usesSafeHtml) {
            source.append("import org.jboss.hal.i18n.RichText;\n");
            source.append("import org.gwtproject.safehtml.shared.SafeHtml;\n");
            source.append("import org.gwtproject.safehtml.shared.SafeHtmlUtils;\n");
        }
        source.append("\n");
        source.append("public final class ").append(implSimpleName)
                .append(" implements ").append(bundle.simpleName()).append(" {\n\n");
        source.append("    public static final ").append(bundle.simpleName()).append(" INSTANCE = new ")
                .append(implSimpleName).append("();\n\n");
        source.append("    private ").append(implSimpleName).append("() {\n    }\n");
        for (MessageModel message : bundle.messages()) {
            source.append("\n");
            appendMethod(source, bundle, message);
        }
        source.append("}\n");

        JavaFileObject file = filer.createSourceFile(qualifiedName);
        try (Writer writer = file.openWriter()) {
            writer.write(source.toString());
        }
    }

    private void appendMethod(StringBuilder source, BundleModel bundle, MessageModel message) {
        String returnType = message.returnKind() == ReturnKind.SAFE_HTML ? "SafeHtml" : "String";
        source.append("    @Override\n");
        source.append("    public ").append(returnType).append(" ").append(message.methodName()).append("(");
        List<ParamModel> parameters = message.parameters();
        for (int i = 0; i < parameters.size(); i++) {
            if (i > 0) {
                source.append(", ");
            }
            ParamModel parameter = parameters.get(i);
            source.append(parameter.typeName()).append(" ").append(parameter.name());
        }
        source.append(") {\n");
        source.append("        ").append(returnStatement(bundle, message)).append("\n");
        source.append("    }\n");
    }

    private String returnStatement(BundleModel bundle, MessageModel message) {
        String key = javaStringLiteral(bundle.simpleName() + "." + message.methodName());
        String english = javaStringLiteral(message.english());
        String args = argsExpression(message);
        String catalogCall = "Catalog.format(" + key + ", " + english + ", " + args + ")";
        if (message.returnKind() == ReturnKind.SAFE_HTML) {
            return "return RichText.sanitize(" + catalogCall + ");";
        }
        return "return " + catalogCall + ";";
    }

    private String argsExpression(MessageModel message) {
        List<ParamModel> parameters = message.parameters();
        boolean escape = message.returnKind() == ReturnKind.SAFE_HTML;
        if (parameters.isEmpty()) {
            return "Map.of()";
        }
        StringBuilder expression = new StringBuilder();
        if (parameters.size() <= MAX_MAP_OF_ENTRIES) {
            expression.append("Map.of(");
            for (int i = 0; i < parameters.size(); i++) {
                if (i > 0) {
                    expression.append(", ");
                }
                ParamModel parameter = parameters.get(i);
                expression.append(javaStringLiteral(parameter.name())).append(", ").append(valueExpression(parameter, escape));
            }
            expression.append(")");
        } else {
            expression.append("Map.ofEntries(");
            for (int i = 0; i < parameters.size(); i++) {
                if (i > 0) {
                    expression.append(", ");
                }
                ParamModel parameter = parameters.get(i);
                expression.append("Map.entry(").append(javaStringLiteral(parameter.name())).append(", ")
                        .append(valueExpression(parameter, escape)).append(")");
            }
            expression.append(")");
        }
        return expression.toString();
    }

    private String valueExpression(ParamModel parameter, boolean escape) {
        return switch (parameter.kind()) {
            case INT, LONG -> "(double) " + parameter.name();
            case DOUBLE -> parameter.name();
            case ENUM -> parameter.name() + ".name()";
            case STRING -> escape ? "SafeHtmlUtils.htmlEscape(" + parameter.name() + ")" : parameter.name();
        };
    }

    /**
     * Emits a Java string literal with escapes for non-ASCII characters, so source file encoding never matters.
     */
    static String javaStringLiteral(String value) {
        StringBuilder literal = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"':
                    literal.append("\\\"");
                    break;
                case '\\':
                    literal.append("\\\\");
                    break;
                case '\n':
                    literal.append("\\n");
                    break;
                case '\r':
                    literal.append("\\r");
                    break;
                case '\t':
                    literal.append("\\t");
                    break;
                default:
                    if (c < 0x20 || c > 0x7E) {
                        // Avoid writing a literal backslash immediately followed by 'u' in this source file: javac's
                        // unicode-escape pre-processing would misinterpret it. Append the backslash and 'u' separately.
                        literal.append('\\').append('u').append(String.format("%04x", (int) c));
                    } else {
                        literal.append(c);
                    }
            }
        }
        literal.append("\"");
        return literal.toString();
    }
}
