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
package org.jboss.hal.i18n.tool;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Merges every {@code META-INF/hal-i18n/<Bundle>.json} fragment found on the class path into a single English message
 * catalog, sorted by key, and writes it to the file given as the first command line argument. Run during the build via
 * {@code exec-maven-plugin}.
 */
public final class MergeEnglish {

    private MergeEnglish() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            throw new IllegalArgumentException("Usage: " + MergeEnglish.class.getName() + " <output-file>");
        }

        Map<String, Fragment> fragments = Fragments.load(Thread.currentThread().getContextClassLoader());
        Map<String, String> catalog = new TreeMap<>();
        for (Fragment fragment : fragments.values()) {
            catalog.put(fragment.key(), fragment.text());
        }

        Path output = Path.of(args[0]);
        if (output.getParent() != null) {
            Files.createDirectories(output.getParent());
        }
        Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
        try (Writer writer = Files.newBufferedWriter(output, StandardCharsets.UTF_8)) {
            gson.toJson(catalog, writer);
        }
    }
}
