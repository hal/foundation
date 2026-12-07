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
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.JarURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Loads the {@code META-INF/hal-i18n/<Bundle>.json} fragments written by the annotation processor ({@code
 * FragmentWriter}) from the class path, merging them into a single lookup keyed by {@code <Bundle>.<key>}.
 */
public final class Fragments {

    private static final String RESOURCE_DIRECTORY = "META-INF/hal-i18n";

    private Fragments() {
    }

    /**
     * @param loader the class loader to scan for fragment resources
     * @return all fragments found on the class path, keyed by {@code <Bundle>.<key>}
     * @throws IllegalStateException if two fragments declare the same bundle simple name
     */
    public static Map<String, Fragment> load(ClassLoader loader) {
        Map<String, Fragment> fragments = new HashMap<>();
        Set<String> bundles = new HashSet<>();
        try {
            Enumeration<URL> roots = loader.getResources(RESOURCE_DIRECTORY);
            while (roots.hasMoreElements()) {
                URL root = roots.nextElement();
                for (String json : readFragmentFiles(root)) {
                    addFragments(json, bundles, fragments);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to load i18n fragments from the class path", e);
        }
        return Map.copyOf(fragments);
    }

    private static List<String> readFragmentFiles(URL root) throws IOException {
        List<String> contents = new ArrayList<>();
        switch (root.getProtocol()) {
            case "file":
                readFromDirectory(root, contents);
                break;
            case "jar":
                readFromJar(root, contents);
                break;
            default:
                throw new IllegalStateException("Unsupported URL protocol for i18n fragment resource: " + root);
        }
        return contents;
    }

    private static void readFromDirectory(URL root, List<String> contents) throws IOException {
        Path dir = toPath(root);
        if (!Files.isDirectory(dir)) {
            return;
        }
        try (DirectoryStream<Path> files = Files.newDirectoryStream(dir, "*.json")) {
            for (Path file : files) {
                contents.add(Files.readString(file, StandardCharsets.UTF_8));
            }
        }
    }

    private static void readFromJar(URL root, List<String> contents) throws IOException {
        JarURLConnection connection = (JarURLConnection) root.openConnection();
        connection.setUseCaches(false);
        String prefix = connection.getEntryName();
        if (prefix == null) {
            prefix = "";
        }
        String entryPrefix = prefix.endsWith("/") ? prefix : prefix + "/";
        try (JarFile jarFile = connection.getJarFile()) {
            Enumeration<JarEntry> entries = jarFile.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();
                if (!entry.isDirectory() && name.startsWith(entryPrefix) && name.endsWith(".json")) {
                    try (InputStream in = jarFile.getInputStream(entry)) {
                        contents.add(new String(in.readAllBytes(), StandardCharsets.UTF_8));
                    }
                }
            }
        }
    }

    private static Path toPath(URL url) {
        try {
            return Path.of(url.toURI());
        } catch (URISyntaxException e) {
            throw new IllegalStateException("Invalid file URL for i18n fragment resource: " + url, e);
        }
    }

    private static void addFragments(String json, Set<String> bundles, Map<String, Fragment> fragments) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        String bundle = root.get("bundle").getAsString();
        if (!bundles.add(bundle)) {
            throw new IllegalStateException(
                    "Duplicate i18n fragment for bundle '" + bundle + "' found on the class path");
        }

        JsonObject messages = root.getAsJsonObject("messages");
        for (Map.Entry<String, JsonElement> entry : messages.entrySet()) {
            String key = bundle + "." + entry.getKey();
            JsonObject message = entry.getValue().getAsJsonObject();
            String text = message.get("text").getAsString();
            String description = message.has("description") && !message.get("description").isJsonNull()
                    ? message.get("description").getAsString()
                    : "";
            List<String> arguments = new ArrayList<>();
            if (message.has("arguments")) {
                for (JsonElement argument : message.getAsJsonArray("arguments")) {
                    arguments.add(argument.getAsString());
                }
            }
            fragments.put(key, new Fragment(key, text, description, List.copyOf(arguments)));
        }
    }
}
