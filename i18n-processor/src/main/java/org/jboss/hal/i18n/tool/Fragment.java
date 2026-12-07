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

import java.util.List;

/**
 * A single message entry read from a {@code META-INF/hal-i18n/<Bundle>.json} fragment written by {@code
 * FragmentWriter}.
 *
 * @param key         the fully qualified message key, {@code <Bundle>.<method>}
 * @param text        the English source text
 * @param description the Javadoc comment of the message method, used as translator guidance
 * @param arguments   the names of the arguments referenced by the message text
 */
public record Fragment(String key, String text, String description, List<String> arguments) {
}
