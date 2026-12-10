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
package org.jboss.hal.op.search;

import elemental2.dom.KeyboardEvent;

import static elemental2.dom.DomGlobal.document;
import static org.jboss.elemento.EventType.keydown;
import static org.jboss.hal.op.search.UniversalSearchBox.universalSearchBox;

public class UniversalSearch {

    public static void registerShortcut() {
        document.addEventListener(keydown.name, event -> {
            KeyboardEvent ke = (KeyboardEvent) event;
            if ("k".equals(ke.key) && (ke.metaKey || ke.ctrlKey)) {
                String tagName = document.activeElement != null ? document.activeElement.tagName : "";
                if (!"INPUT".equals(tagName) && !"TEXTAREA".equals(tagName)) {
                    ke.preventDefault();
                    universalSearchBox().show();
                }
            }
        });
    }
}
