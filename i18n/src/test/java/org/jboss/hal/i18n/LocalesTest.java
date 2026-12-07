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
package org.jboss.hal.i18n;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LocalesTest {

    @Test
    void resolvesRegionToLanguageWhenRegionNotAvailable() {
        assertEquals(List.of("de"), Locales.resolve("de-AT", Set.of("de")));
    }

    @Test
    void resolvesRegionThenLanguageWhenBothAvailable() {
        assertEquals(List.of("de-AT", "de"), Locales.resolve("de-AT", Set.of("de-AT", "de")));
    }

    @Test
    void normalizesUnderscoreToDash() {
        assertEquals(List.of("de-AT"), Locales.resolve("de_AT", Set.of("de-AT")));
    }

    @Test
    void comparesCaseInsensitively() {
        assertEquals(List.of("de"), Locales.resolve("DE", Set.of("de")));
    }

    @Test
    void returnsEmptyWhenLanguageNotAvailable() {
        assertEquals(List.of(), Locales.resolve("fr", Set.of("de")));
    }

    @Test
    void returnsEmptyForEnglishVariant() {
        assertEquals(List.of(), Locales.resolve("en-US", Set.of("de")));
    }

    @Test
    void returnsEmptyForBlankRequest() {
        assertEquals(List.of(), Locales.resolve("", Set.of("de")));
    }

    @Test
    void returnsEmptyForNullRequest() {
        assertEquals(List.of(), Locales.resolve(null, Set.of("de")));
    }

    @Test
    void returnsEmptyWhenNothingAvailable() {
        assertEquals(List.of(), Locales.resolve("zz-ZZ", Set.of()));
    }
}
