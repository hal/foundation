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

/**
 * Runtime message catalog for HAL Foundation, based on the ICU message format.
 * <dl>
 * <dt>{@link org.jboss.hal.i18n.MessageBundle} / {@link org.jboss.hal.i18n.Message}</dt>
 * <dd>Annotations marking an interface and its methods as a translatable message bundle. An annotation processor (added
 * in a later task) generates the implementation.</dd>
 * <dt>{@link org.jboss.hal.i18n.Translations}</dt>
 * <dd>A single locale's set of translated messages.</dd>
 * <dt>{@link org.jboss.hal.i18n.Catalog}</dt>
 * <dd>Holds the installed chain of {@link org.jboss.hal.i18n.Translations} and formats messages, falling back to English
 * when no translation applies.</dd>
 * <dt>{@link org.jboss.hal.i18n.Formatter}</dt>
 * <dd>Formats an ICU message format pattern for a locale. Implemented by an intl-messageformat-backed formatter in the
 * browser, and by an ICU4J-backed formatter on the JVM.</dd>
 * <dt>{@link org.jboss.hal.i18n.Locales}</dt>
 * <dd>Resolves which translation files to load for a requested locale.</dd>
 * <dt>{@link org.jboss.hal.i18n.RichText}</dt>
 * <dd>Sanitizes rich text contained in translated messages with a small, fixed allow-list of tags and attributes.</dd>
 * </dl>
 */
package org.jboss.hal.i18n;
