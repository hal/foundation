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

import org.junit.jupiter.api.Test;

import static java.util.Collections.emptyList;
import static java.util.List.of;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MessageValidatorTest {

    @Test
    void acceptsPlainText() {
        assertEquals(emptyList(), MessageValidator.validate("Save", of()));
    }

    @Test
    void acceptsPlural() {
        List<String> problems = MessageValidator.validate("{count, plural, one {# item} other {# items}}", of("count"));
        assertEquals(emptyList(), problems);
    }

    @Test
    void rejectsSyntaxError() {
        List<String> problems = MessageValidator.validate("{count, plural, one {", of("count"));
        assertEquals(1, problems.size());
        assertTrue(problems.get(0).toLowerCase().contains("syntax"));
    }

    @Test
    void rejectsNumberedArgument() {
        List<String> problems = MessageValidator.validate("Hi {0}", of());
        assertTrue(problems.stream().anyMatch(p -> p.toLowerCase().contains("numbered")));
    }

    @Test
    void rejectsUnknownArgument() {
        List<String> problems = MessageValidator.validate("Hi {name}", of());
        assertTrue(problems.stream().anyMatch(p -> p.contains("name")));
    }

    @Test
    void rejectsUnusedParameter() {
        List<String> problems = MessageValidator.validate("Hi", of("name"));
        assertTrue(problems.stream().anyMatch(p -> p.contains("name")));
    }

    @Test
    void rejectsApostropheBeforeBrace() {
        List<String> problems = MessageValidator.validate("Discard '{name}'?", of("name"));
        assertTrue(problems.stream().anyMatch(p -> p.toLowerCase().contains("apostrophe")));
    }

    @Test
    void acceptsDoubledApostrophe() {
        List<String> problems = MessageValidator.validate("Discard ''{name}''?", of("name"));
        assertEquals(emptyList(), problems);
    }

    @Test
    void acceptsNumberDateAndTimeArguments() {
        List<String> problems = MessageValidator.validate("{n, number} {d, date, short} {t, time}", of("n", "d", "t"));
        assertEquals(emptyList(), problems);
    }

    @Test
    void acceptsSelectAndSelectOrdinal() {
        List<String> problems = MessageValidator.validate(
                "{s, select, a {x} other {y}} {n, selectordinal, one {#st} other {#th}}", of("s", "n"));
        assertEquals(emptyList(), problems);
    }

    @Test
    void rejectsChoice() {
        List<String> problems = MessageValidator.validate("{n, choice, 0#none|1#one|1<many}", of("n"));
        assertTrue(problems.stream().anyMatch(p -> p.contains("choice")));
    }

    @Test
    void rejectsSpellout() {
        List<String> problems = MessageValidator.validate("{n, spellout}", of("n"));
        assertTrue(problems.stream().anyMatch(p -> p.contains("spellout")));
    }

    @Test
    void rejectsOrdinal() {
        List<String> problems = MessageValidator.validate("{n, ordinal}", of("n"));
        assertTrue(problems.stream().anyMatch(p -> p.contains("ordinal")));
    }

    @Test
    void rejectsDuration() {
        List<String> problems = MessageValidator.validate("{n, duration}", of("n"));
        assertTrue(problems.stream().anyMatch(p -> p.contains("duration")));
    }

    @Test
    void rejectsUnsupportedArgumentNestedInPlural() {
        List<String> problems = MessageValidator.validate("{c, plural, other {{n, spellout}}}", of("c", "n"));
        assertTrue(problems.stream().anyMatch(p -> p.contains("spellout")));
    }
}
