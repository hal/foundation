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

import javax.annotation.processing.Filer;
import javax.tools.FileObject;
import javax.tools.StandardLocation;

import org.jboss.hal.i18n.processor.MessageModel.ParamModel;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/**
 * Writes the {@code META-INF/hal-i18n/<Bundle>.json} fragment resource for a validated {@link BundleModel}, consumed by
 * later tasks (translation extraction, duplicate bundle checks).
 */
final class FragmentWriter {

    private final Filer filer;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    FragmentWriter(Filer filer) {
        this.filer = filer;
    }

    void write(BundleModel bundle) throws IOException {
        JsonObject root = new JsonObject();
        root.addProperty("bundle", bundle.simpleName());

        JsonObject messages = new JsonObject();
        for (MessageModel message : bundle.messages()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("text", message.english());
            entry.addProperty("description", message.javadoc());
            JsonArray arguments = new JsonArray();
            for (ParamModel parameter : message.parameters()) {
                arguments.add(parameter.name());
            }
            entry.add("arguments", arguments);
            messages.add(message.methodName(), entry);
        }
        root.add("messages", messages);

        FileObject file = filer.createResource(StandardLocation.CLASS_OUTPUT, "",
                "META-INF/hal-i18n/" + bundle.simpleName() + ".json");
        try (Writer writer = file.openWriter()) {
            gson.toJson(root, writer);
        }
    }
}
