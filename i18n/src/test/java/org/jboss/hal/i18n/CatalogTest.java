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
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CatalogTest {

    @BeforeEach
    void resetCatalog() {
        Catalog.reset();
    }

    @Test
    void formatsEnglishWithoutTranslations() {
        String result = Catalog.format("B.count", "{count, plural, one {# item} other {# items}}", Map.of("count", 3d));
        assertEquals("3 items", result);
    }

    @Test
    void usesMostSpecificTranslation() {
        Catalog.install(List.of(
                new Translations("de-AT", Map.of("B.x", "Servus")),
                new Translations("de", Map.of("B.x", "Hallo"))));

        assertEquals("Servus", Catalog.format("B.x", "Hi", Map.of()));
    }

    @Test
    void fallsBackToParentLocale() {
        Catalog.install(List.of(
                new Translations("de-AT", Map.of()),
                new Translations("de", Map.of("B.x", "Hallo"))));

        assertEquals("Hallo", Catalog.format("B.x", "Hi", Map.of()));
    }

    @Test
    void fallsBackToEnglishWhenMissing() {
        Catalog.install(List.of(new Translations("de", Map.of())));

        assertEquals("Hi", Catalog.format("B.x", "Hi", Map.of()));
    }

    @Test
    void fallsBackToEnglishWhenTranslationIsBroken() {
        Catalog.install(List.of(new Translations("de", Map.of("B.x", "{count, plural, one {"))));

        assertEquals("Hi", Catalog.format("B.x", "Hi", Map.of()));
    }

    @Test
    void returnsKeyWhenEnglishIsBroken() {
        assertEquals("B.x", Catalog.format("B.x", "{oops", Map.of()));
    }

    @Test
    void usesLocaleRulesForPlurals() {
        Catalog.install(List.of(new Translations("pl",
                Map.of("B.n", "{n, plural, one {# plik} few {# pliki} many {# plików} other {# pliku}}"))));

        assertEquals("22 pliki", Catalog.format("B.n", "{n} files", Map.of("n", 22d)));
    }

    @Test
    void localeIsEnglishByDefault() {
        assertEquals("en", Catalog.locale());
    }
}
