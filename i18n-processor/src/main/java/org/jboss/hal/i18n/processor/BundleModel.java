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

import java.util.List;

/**
 * A validated {@code @MessageBundle} interface, ready to be turned into a generated implementation and a fragment.
 *
 * @param packageName the package of the bundle interface
 * @param simpleName  the simple name of the bundle interface
 * @param messages    the bundle's validated message methods, in declaration order
 */
public record BundleModel(String packageName, String simpleName, List<MessageModel> messages) {
}
