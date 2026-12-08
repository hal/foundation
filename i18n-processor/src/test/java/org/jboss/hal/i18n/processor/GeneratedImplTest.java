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

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

import javax.tools.JavaFileObject;

import org.gwtproject.safehtml.shared.SafeHtml;
import org.jboss.hal.i18n.Catalog;
import org.jboss.hal.i18n.Translations;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.google.testing.compile.Compilation;

import static com.google.testing.compile.CompilationSubject.assertThat;
import static com.google.testing.compile.Compiler.javac;
import static com.google.testing.compile.JavaFileObjects.forSourceString;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Compiles a test bundle with compile-testing and actually runs the generated implementation on the JVM, loading the
 * generated {@code .class} files through {@link GeneratedClassLoader}.
 */
class GeneratedImplTest {

    private static final String SOURCE = """
            package test;

            import org.jboss.hal.i18n.Message;
            import org.jboss.hal.i18n.MessageBundle;
            import org.gwtproject.safehtml.shared.SafeHtml;

            @MessageBundle
            public interface TestMessages {

                enum State {
                    RUNNING, STOPPED
                }

                /** Saves the current state. */
                @Message("Save")
                String save();

                /** Shows the number of items. */
                @Message("{count, plural, one {# item} other {# items}}")
                String count(int count);

                /** Shows whether the server is running. */
                @Message("{state, select, RUNNING {up} other {down}}")
                String state(State state);

                /** Asks the user to confirm removal of an item. */
                @Message("Remove <b>{name}</b>?")
                SafeHtml remove(String name);

                /** Uses more arguments than Map.of supports, so the generated code falls back to Map.ofEntries. */
                @Message("<b>{a}</b> {b} {c} {d} {e} {f} {g} {h} {i} {j} {k}")
                SafeHtml eleven(String a, int b, int c, int d, int e, int f, int g, int h, int i, int j, int k);
            }
            """;

    private GeneratedClassLoader compile() throws Exception {
        JavaFileObject source = forSourceString("test.TestMessages", SOURCE);
        Compilation compilation = javac().withProcessors(new MessageBundleProcessor()).compile(source);
        assertThat(compilation).succeededWithoutWarnings();
        return GeneratedClassLoader.forCompilation(compilation);
    }

    private Object instance(GeneratedClassLoader loader) throws Exception {
        Class<?> implClass = Class.forName("test.TestMessagesImpl", true, loader);
        return implClass.getField("INSTANCE").get(null);
    }

    @AfterEach
    void resetCatalog() {
        Catalog.reset();
    }

    @Test
    void looksUpTranslationByBundleQualifiedKey() throws Exception {
        GeneratedClassLoader loader = compile();
        Object bundle = instance(loader);

        Catalog.install(List.of(new Translations("de", Map.of("TestMessages.save", "Speichern"))));

        Method save = bundle.getClass().getMethod("save");
        assertEquals("Speichern", save.invoke(bundle));
    }

    @Test
    void formatsPluralWithIntParameter() throws Exception {
        GeneratedClassLoader loader = compile();
        Object bundle = instance(loader);
        Method count = bundle.getClass().getMethod("count", int.class);
        assertEquals("1 item", count.invoke(bundle, 1));
    }

    @Test
    void passesEnumAsName() throws Exception {
        GeneratedClassLoader loader = compile();
        Object bundle = instance(loader);
        Class<?> stateClass = Class.forName("test.TestMessages$State", true, loader);
        Object running = enumValueOf(stateClass, "RUNNING");
        Method state = bundle.getClass().getMethod("state", stateClass);
        assertEquals("up", state.invoke(bundle, running));
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static Object enumValueOf(Class<?> enumClass, String name) {
        return Enum.valueOf((Class<Enum>) enumClass.asSubclass(Enum.class), name);
    }

    @Test
    void escapesArgumentsOfRichTextMessages() throws Exception {
        GeneratedClassLoader loader = compile();
        Object bundle = instance(loader);
        Method remove = bundle.getClass().getMethod("remove", String.class);
        SafeHtml html = (SafeHtml) remove.invoke(bundle, "<img src=x onerror=alert(1)>");
        assertEquals("Remove <b>&lt;img src=x onerror=alert(1)&gt;</b>?", html.asString());
    }

    @Test
    void formatsMessagesWithMoreThanTenArguments() throws Exception {
        GeneratedClassLoader loader = compile();
        Object bundle = instance(loader);
        Class<?>[] types = { String.class, int.class, int.class, int.class, int.class, int.class, int.class, int.class,
                int.class, int.class, int.class };
        Method eleven = bundle.getClass().getMethod("eleven", types);
        SafeHtml html = (SafeHtml) eleven.invoke(bundle, "<i>x</i>", 2, 3, 4, 5, 6, 7, 8, 9, 10, 11);
        assertEquals("<b>&lt;i&gt;x&lt;/i&gt;</b> 2 3 4 5 6 7 8 9 10 11", html.asString());
    }
}
