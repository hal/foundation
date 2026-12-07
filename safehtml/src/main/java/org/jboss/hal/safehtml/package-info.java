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
 * Provides HTML sanitization shared by all HAL Foundation UI code.
 * <dl>
 * <dt>{@link org.jboss.hal.safehtml.Sanitizer}</dt>
 * <dd>Sanitizes untrusted HTML and returns {@link org.gwtproject.safehtml.shared.SafeHtml}. Delegates to DOMPurify in the
 * browser, and is a no-op on the JVM.</dd>
 * <dt>{@link org.jboss.hal.safehtml.DOMPurify} / {@link org.jboss.hal.safehtml.DOMPurifyConfig}</dt>
 * <dd>J2CL bindings for the DOMPurify HTML sanitizer library.</dd>
 * <dt>{@link org.jboss.hal.safehtml.GwtIncompatible}</dt>
 * <dd>Marks a type, method, field or constructor as JVM-only, so that J2CL strips it from the transpiled JavaScript
 * output.</dd>
 * </dl>
 */
package org.jboss.hal.safehtml;
