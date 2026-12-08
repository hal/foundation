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

import javax.tools.JavaFileObject;
import javax.tools.StandardLocation;

import org.junit.jupiter.api.Test;

import com.google.testing.compile.Compilation;

import static com.google.common.truth.Truth.assertThat;
import static com.google.testing.compile.CompilationSubject.assertThat;
import static com.google.testing.compile.Compiler.javac;
import static com.google.testing.compile.JavaFileObjects.forSourceString;

class MessageBundleProcessorTest {

    @Test
    void generatesImplAndFragment() throws Exception {
        JavaFileObject source = forSourceString("test.TestMessages", """
                package test;

                import org.jboss.hal.i18n.Message;
                import org.jboss.hal.i18n.MessageBundle;
                import org.gwtproject.safehtml.shared.SafeHtml;

                @MessageBundle
                public interface TestMessages {

                    /** Saves the current state. */
                    @Message("Save")
                    String save();

                    /** Asks the user to confirm removal of an item. */
                    @Message("Remove <b>{name}</b>?")
                    SafeHtml remove(String name);
                }
                """);

        Compilation compilation = javac().withProcessors(new MessageBundleProcessor()).compile(source);
        assertThat(compilation).succeededWithoutWarnings();
        JavaFileObject impl = compilation.generatedSourceFile("test.TestMessagesImpl").orElseThrow();
        String implSource = impl.getCharContent(true).toString();
        // The Catalog key must be "<Bundle>.<method>", not the English text, so translations can be looked up.
        assertThat(implSource).contains("Catalog.format(\"TestMessages.save\", \"Save\", Map.of())");

        JavaFileObject fragment = compilation.generatedFile(StandardLocation.CLASS_OUTPUT, "",
                "META-INF/hal-i18n/TestMessages.json").orElseThrow();
        String json = fragment.getCharContent(true).toString();
        assertThat(json).contains("\"save\"");
        assertThat(json).contains("\"Save\"");
        assertThat(json).contains("Saves the current state.");
    }

    @Test
    void failsOnSuperInterface() {
        JavaFileObject source = forSourceString("test.TestMessages", """
                package test;

                import org.jboss.hal.i18n.Message;
                import org.jboss.hal.i18n.MessageBundle;

                interface SuperMessages {
                }

                @MessageBundle
                public interface TestMessages extends SuperMessages {

                    /** Saves the current state. */
                    @Message("Save")
                    String save();
                }
                """);

        Compilation compilation = javac().withProcessors(new MessageBundleProcessor()).compile(source);
        assertThat(compilation).failed();
        assertThat(compilation).hadErrorContaining("extend");
    }

    @Test
    void failsWithoutJavadoc() {
        JavaFileObject source = forSourceString("test.TestMessages", """
                package test;

                import org.jboss.hal.i18n.Message;
                import org.jboss.hal.i18n.MessageBundle;

                @MessageBundle
                public interface TestMessages {

                    @Message("Save")
                    String save();
                }
                """);

        Compilation compilation = javac().withProcessors(new MessageBundleProcessor()).compile(source);
        assertThat(compilation).failed();
        assertThat(compilation).hadErrorContaining("Javadoc");
    }

    @Test
    void failsOnUnsupportedParameterType() {
        JavaFileObject source = forSourceString("test.TestMessages", """
                package test;

                import java.util.Date;

                import org.jboss.hal.i18n.Message;
                import org.jboss.hal.i18n.MessageBundle;

                @MessageBundle
                public interface TestMessages {

                    /** Shows the given date. */
                    @Message("Date: {when}")
                    String show(Date when);
                }
                """);

        Compilation compilation = javac().withProcessors(new MessageBundleProcessor()).compile(source);
        assertThat(compilation).failed();
        assertThat(compilation).hadErrorContaining("parameter type");
    }

    @Test
    void failsOnUnsupportedReturnType() {
        JavaFileObject source = forSourceString("test.TestMessages", """
                package test;

                import org.jboss.hal.i18n.Message;
                import org.jboss.hal.i18n.MessageBundle;

                @MessageBundle
                public interface TestMessages {

                    /** Returns a count. */
                    @Message("Count")
                    int count();
                }
                """);

        Compilation compilation = javac().withProcessors(new MessageBundleProcessor()).compile(source);
        assertThat(compilation).failed();
        assertThat(compilation).hadErrorContaining("return type");
    }

    @Test
    void failsOnInvalidIcu() {
        JavaFileObject source = forSourceString("test.TestMessages", """
                package test;

                import org.jboss.hal.i18n.Message;
                import org.jboss.hal.i18n.MessageBundle;

                @MessageBundle
                public interface TestMessages {

                    /** Broken plural. */
                    @Message("{count, plural, one {")
                    String broken();
                }
                """);

        Compilation compilation = javac().withProcessors(new MessageBundleProcessor()).compile(source);
        assertThat(compilation).failed();
        assertThat(compilation).hadErrorContaining("syntax");
    }

    @Test
    void failsOnMethodWithoutMessage() {
        JavaFileObject source = forSourceString("test.TestMessages", """
                package test;

                import org.jboss.hal.i18n.MessageBundle;

                @MessageBundle
                public interface TestMessages {

                    /** Saves the current state. */
                    String save();
                }
                """);

        Compilation compilation = javac().withProcessors(new MessageBundleProcessor()).compile(source);
        assertThat(compilation).failed();
        assertThat(compilation).hadErrorContaining("@Message");
    }

    @Test
    void ignoresStaticAccessor() {
        JavaFileObject source = forSourceString("test.TestMessages", """
                package test;

                import org.jboss.hal.i18n.Message;
                import org.jboss.hal.i18n.MessageBundle;

                @MessageBundle
                public interface TestMessages {

                    /** Saves the current state. */
                    @Message("Save")
                    String save();

                    static TestMessages testMsg() {
                        return TestMessagesImpl.INSTANCE;
                    }
                }
                """);

        Compilation compilation = javac().withProcessors(new MessageBundleProcessor()).compile(source);
        assertThat(compilation).succeededWithoutWarnings();
    }

    @Test
    void failsOnNonInterface() {
        JavaFileObject source = forSourceString("test.TestMessages", """
                package test;

                import org.jboss.hal.i18n.MessageBundle;

                @MessageBundle
                public class TestMessages {
                }
                """);

        Compilation compilation = javac().withProcessors(new MessageBundleProcessor()).compile(source);
        assertThat(compilation).failed();
        assertThat(compilation).hadErrorContaining("interface");
    }

    @Test
    void failsOnNestedInterface() {
        JavaFileObject source = forSourceString("test.Outer", """
                package test;

                import org.jboss.hal.i18n.Message;
                import org.jboss.hal.i18n.MessageBundle;

                public class Outer {

                    @MessageBundle
                    public interface TestMessages {

                        /** Saves the current state. */
                        @Message("Save")
                        String save();
                    }
                }
                """);

        Compilation compilation = javac().withProcessors(new MessageBundleProcessor()).compile(source);
        assertThat(compilation).failed();
        assertThat(compilation).hadErrorContaining("top-level");
    }
}
