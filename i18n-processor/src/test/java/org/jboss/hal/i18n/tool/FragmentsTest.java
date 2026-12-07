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
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FragmentsTest {

    private static final String FRAGMENT_JSON = """
            {
              "bundle": "TestMessages",
              "messages": {
                "save": {
                  "text": "Save",
                  "description": "Saves the current state.",
                  "arguments": []
                }
              }
            }
            """;

    @Test
    void loadsFragmentsFromClasspath() {
        Map<String, Fragment> fragments = Fragments.load(getClass().getClassLoader());

        Fragment fragment = fragments.get("TestMessages.save");
        assertEquals("Save", fragment.text());
    }

    @Test
    void rejectsDuplicateBundleNames(@TempDir Path tempDir) throws IOException {
        URL first = writeFragment(tempDir.resolve("first")).toUri().toURL();
        URL second = writeFragment(tempDir.resolve("second")).toUri().toURL();

        try (URLClassLoader loader = new URLClassLoader(new URL[] { first, second }, null)) {
            assertThrows(IllegalStateException.class, () -> Fragments.load(loader));
        }
    }

    private Path writeFragment(Path root) throws IOException {
        Path dir = root.resolve("META-INF/hal-i18n");
        Files.createDirectories(dir);
        Files.writeString(dir.resolve("TestMessages.json"), FRAGMENT_JSON);
        return root;
    }
}
