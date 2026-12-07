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
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javax.tools.JavaFileObject;

import com.google.testing.compile.Compilation;

/**
 * Test helper that loads the {@code .class} files produced by a compile-testing {@link Compilation} (both the original
 * sources and the processor-generated implementations) into their own classloader, so the generated {@code <Bundle>Impl}
 * can actually be instantiated and called on the JVM. The parent classloader (the test classloader) resolves everything
 * else: {@code Catalog}, {@code RichText}, {@code SafeHtml}, ICU4J.
 */
final class GeneratedClassLoader extends ClassLoader {

    private final Map<String, byte[]> classes;

    private GeneratedClassLoader(ClassLoader parent, Map<String, byte[]> classes) {
        super(parent);
        this.classes = classes;
    }

    static GeneratedClassLoader forCompilation(Compilation compilation) throws IOException {
        Map<String, byte[]> classes = new HashMap<>();
        for (JavaFileObject file : compilation.generatedFiles()) {
            if (file.getKind() != JavaFileObject.Kind.CLASS) {
                continue;
            }
            String binaryName = toBinaryName(file.toUri().getPath());
            try (InputStream in = file.openInputStream()) {
                classes.put(binaryName, in.readAllBytes());
            }
        }
        return new GeneratedClassLoader(GeneratedClassLoader.class.getClassLoader(), classes);
    }

    private static String toBinaryName(String path) {
        String name = path;
        int marker = name.indexOf("CLASS_OUTPUT/");
        if (marker >= 0) {
            name = name.substring(marker + "CLASS_OUTPUT/".length());
        }
        if (name.endsWith(".class")) {
            name = name.substring(0, name.length() - ".class".length());
        }
        return name.replace('/', '.');
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        synchronized (getClassLoadingLock(name)) {
            Class<?> loaded = findLoadedClass(name);
            if (loaded == null) {
                byte[] bytes = classes.get(name);
                loaded = bytes != null ? defineClass(name, bytes, 0, bytes.length) : super.loadClass(name, false);
            }
            if (resolve) {
                resolveClass(loaded);
            }
            return loaded;
        }
    }
}
