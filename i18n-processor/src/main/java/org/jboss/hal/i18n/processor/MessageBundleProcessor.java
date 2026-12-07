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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.Messager;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.NestingKind;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Elements;
import javax.lang.model.util.Types;
import javax.tools.Diagnostic.Kind;

import org.jboss.hal.i18n.Message;
import org.jboss.hal.i18n.MessageBundle;
import org.jboss.hal.i18n.processor.MessageModel.ParamModel;
import org.jboss.hal.i18n.processor.MessageModel.ParamModel.ParamKind;
import org.jboss.hal.i18n.processor.MessageModel.ReturnKind;

import com.palantir.javapoet.TypeName;

/**
 * Generates a {@code <Bundle>Impl} implementation and a {@code META-INF/hal-i18n/<Bundle>.json} fragment for every
 * interface annotated with {@link MessageBundle}.
 * <p>
 * Validation errors (missing Javadoc, unsupported parameter or return types, invalid ICU message patterns, abstract
 * methods without {@link Message}) are reported through the {@link Messager} on the offending element; nothing is
 * generated for a bundle that fails validation.
 */
@SupportedAnnotationTypes("org.jboss.hal.i18n.MessageBundle")
public final class MessageBundleProcessor extends AbstractProcessor {

    private static final String SAFE_HTML = "org.gwtproject.safehtml.shared.SafeHtml";
    private static final String JAVA_LANG_STRING = "java.lang.String";

    @Override
    public SourceVersion getSupportedSourceVersion() {
        return SourceVersion.latestSupported();
    }

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        for (Element element : roundEnv.getElementsAnnotatedWith(MessageBundle.class)) {
            if (element instanceof TypeElement typeElement) {
                processBundle(typeElement);
            }
        }
        return true;
    }

    private void processBundle(TypeElement bundleElement) {
        Messager messager = processingEnv.getMessager();
        if (bundleElement.getKind() != ElementKind.INTERFACE) {
            messager.printMessage(Kind.ERROR, "@MessageBundle can only be applied to an interface", bundleElement);
            return;
        }
        if (!bundleElement.getInterfaces().isEmpty()) {
            messager.printMessage(Kind.ERROR,
                    "A @MessageBundle interface must not extend other interfaces", bundleElement);
            return;
        }
        if (bundleElement.getNestingKind() != NestingKind.TOP_LEVEL) {
            messager.printMessage(Kind.ERROR,
                    "@MessageBundle can only be applied to a top-level interface", bundleElement);
            return;
        }

        List<MessageModel> messages = new ArrayList<>();
        boolean hasError = false;
        for (Element enclosed : bundleElement.getEnclosedElements()) {
            if (enclosed.getKind() != ElementKind.METHOD) {
                continue;
            }
            ExecutableElement method = (ExecutableElement) enclosed;
            if (method.isDefault() || method.getModifiers().contains(Modifier.STATIC)) {
                continue;
            }

            MessageModel message = processMessage(method, messager);
            if (message == null) {
                hasError = true;
            } else {
                messages.add(message);
            }
        }

        if (hasError) {
            return;
        }

        String packageName = processingEnv.getElementUtils().getPackageOf(bundleElement).getQualifiedName().toString();
        String simpleName = bundleElement.getSimpleName().toString();
        BundleModel bundle = new BundleModel(packageName, simpleName, messages);
        try {
            new ImplWriter(processingEnv.getFiler()).write(bundle);
            new FragmentWriter(processingEnv.getFiler()).write(bundle);
        } catch (IOException e) {
            messager.printMessage(Kind.ERROR, "Failed to generate message bundle " + simpleName + ": " + e.getMessage(),
                    bundleElement);
        }
    }

    /** @return the validated message model, or {@code null} if the method failed validation (already reported). */
    private MessageModel processMessage(ExecutableElement method, Messager messager) {
        Message messageAnnotation = method.getAnnotation(Message.class);
        if (messageAnnotation == null) {
            messager.printMessage(Kind.ERROR,
                    "Abstract method in a @MessageBundle interface must be annotated with @Message", method);
            return null;
        }

        String javadoc = processingEnv.getElementUtils().getDocComment(method);
        if (javadoc == null || javadoc.isBlank()) {
            messager.printMessage(Kind.ERROR,
                    "Missing Javadoc on message method; it is used as the fragment description", method);
            return null;
        }

        List<ParamModel> parameters = new ArrayList<>();
        boolean parameterError = false;
        for (VariableElement parameter : method.getParameters()) {
            ParamModel paramModel = toParamModel(parameter, messager);
            if (paramModel == null) {
                parameterError = true;
            } else {
                parameters.add(paramModel);
            }
        }
        if (parameterError) {
            return null;
        }

        ReturnKind returnKind = toReturnKind(method.getReturnType());
        if (returnKind == null) {
            messager.printMessage(Kind.ERROR,
                    "Unsupported return type, expected String or SafeHtml: " + method.getReturnType(), method);
            return null;
        }

        String english = messageAnnotation.value();
        Set<String> expectedArguments = new LinkedHashSet<>();
        for (ParamModel parameter : parameters) {
            expectedArguments.add(parameter.name());
        }
        List<String> problems = MessageValidator.validate(english, expectedArguments);
        if (!problems.isEmpty()) {
            for (String problem : problems) {
                messager.printMessage(Kind.ERROR, problem, method);
            }
            return null;
        }

        return new MessageModel(method.getSimpleName().toString(), english, javadoc.trim(), parameters, returnKind);
    }

    private ParamModel toParamModel(VariableElement parameter, Messager messager) {
        TypeMirror type = parameter.asType();
        String name = parameter.getSimpleName().toString();
        TypeKind kind = type.getKind();
        if (kind == TypeKind.INT) {
            return new ParamModel(name, ParamKind.INT, TypeName.get(type));
        }
        if (kind == TypeKind.LONG) {
            return new ParamModel(name, ParamKind.LONG, TypeName.get(type));
        }
        if (kind == TypeKind.DOUBLE) {
            return new ParamModel(name, ParamKind.DOUBLE, TypeName.get(type));
        }
        if (isType(type, JAVA_LANG_STRING)) {
            return new ParamModel(name, ParamKind.STRING, TypeName.get(type));
        }
        if (type.getKind() == TypeKind.DECLARED) {
            Element element = processingEnv.getTypeUtils().asElement(type);
            if (element != null && element.getKind() == ElementKind.ENUM) {
                return new ParamModel(name, ParamKind.ENUM, TypeName.get(type));
            }
        }
        messager.printMessage(Kind.ERROR,
                "Unsupported parameter type: " + type + "; expected int, long, double, String or an enum type", parameter);
        return null;
    }

    private ReturnKind toReturnKind(TypeMirror returnType) {
        if (isType(returnType, JAVA_LANG_STRING)) {
            return ReturnKind.STRING;
        }
        if (isType(returnType, SAFE_HTML)) {
            return ReturnKind.SAFE_HTML;
        }
        return null;
    }

    private boolean isType(TypeMirror type, String qualifiedName) {
        if (type.getKind() != TypeKind.DECLARED) {
            return false;
        }
        Elements elements = processingEnv.getElementUtils();
        Types types = processingEnv.getTypeUtils();
        TypeElement expected = elements.getTypeElement(qualifiedName);
        return expected != null && types.isSameType(types.erasure(type), types.erasure(expected.asType()));
    }
}
