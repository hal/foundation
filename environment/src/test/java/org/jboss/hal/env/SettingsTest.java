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
package org.jboss.hal.env;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class SettingsTest {

    @Test
    void triesSettingThenBrowserThenEnglish() {
        assertEquals(List.of("de-AT", "fr", "en"), Settings.localeCandidates("de-AT", "fr"));
    }

    @Test
    void normalizesUnderscoreToDash() {
        assertEquals(List.of("de-AT", "fr", "en"), Settings.localeCandidates("de_AT", "fr"));
    }

    @Test
    void skipsBlankAndNullValues() {
        assertEquals(List.of("fr", "en"), Settings.localeCandidates("  ", "fr"));
        assertEquals(List.of("en"), Settings.localeCandidates(null, null));
    }

    @Test
    void keepsMalformedValuesForTheCallerToReject() {
        assertEquals(List.of("!!", "fr", "en"), Settings.localeCandidates("!!", "fr"));
    }

    @Test
    void removesDuplicates() {
        assertEquals(List.of("en"), Settings.localeCandidates("en", "en"));
    }

    // ------------------------------------------------------ unset values

    @Test
    void unsetValueIsAnEmptySet() {
        Settings.Value value = new Settings().get(Settings.Key.RUN_AS);

        assertFalse(value.defined());
        assertEquals(Set.of(), value.asSet());
    }

    @Test
    void unsetValueFallsBackForOtherConversions() {
        Settings.Value value = new Settings().get(Settings.Key.MODEL_GRAPH_PORT);

        assertFalse(value.asBoolean());
        assertEquals(42, value.asInt(42));
    }
}
