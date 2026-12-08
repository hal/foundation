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

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.ibm.icu.text.MessagePattern;

import static java.util.Locale.ROOT;

/**
 * Validates ICU message format patterns used as {@code @Message} values: syntax errors, arguments referenced in the
 * pattern but missing from the method signature, parameters declared on the method but not referenced in the pattern, and
 * the classic apostrophe-before-brace pitfall of ICU message format.
 * <p>
 * Messages are formatted with {@code intl-messageformat} in the browser, which supports only a subset of ICU4J's syntax.
 * Plural, select and selectordinal arguments are allowed, as are simple arguments of type {@code number}, {@code date}
 * and {@code time}. Choice arguments and other simple argument types (e.g. {@code spellout}, {@code ordinal},
 * {@code duration}) are rejected.
 */
public final class MessageValidator {

    private static final Set<String> SUPPORTED_SIMPLE_TYPES = Set.of("number", "date", "time");

    private MessageValidator() {
    }

    /**
     * Validates the given ICU message pattern against the expected argument names.
     *
     * @param text                the ICU message format pattern
     * @param expectedArguments   the names of the parameters declared on the message method
     * @return an empty list if the pattern is valid, otherwise a list of human-readable problems
     */
    public static List<String> validate(String text, Collection<String> expectedArguments) {
        List<String> problems = new ArrayList<>();
        Set<String> expected = expectedArguments == null ? Set.of() : new LinkedHashSet<>(expectedArguments);

        if (hasApostropheBeforeBrace(text)) {
            problems.add("Message contains an apostrophe immediately before '{', which ICU message format treats as "
                    + "the start of a quoted literal; escape a literal apostrophe by doubling it (''): " + text);
        }

        Set<String> used;
        boolean hasNumberedArgument;
        List<String> unsupportedTypes;
        try {
            MessagePattern pattern = new MessagePattern(text);
            used = argumentNames(pattern);
            hasNumberedArgument = hasNumberedArgument(pattern);
            unsupportedTypes = unsupportedArgumentTypes(pattern);
        } catch (RuntimeException e) {
            problems.add("ICU message syntax error: " + e.getMessage());
            return problems;
        }

        for (String type : unsupportedTypes) {
            problems.add("Argument type '" + type + "' is not supported by intl-messageformat; use plural, select, "
                    + "selectordinal, number, date or time instead: " + text);
        }

        if (hasNumberedArgument) {
            problems.add("Message uses a numbered argument (e.g. {0}), but arguments are passed by name; use a named "
                    + "argument instead: " + text);
        }

        for (String argument : used) {
            if (!expected.contains(argument)) {
                problems.add("Unknown argument '" + argument + "' is referenced in the message text but is not a "
                        + "parameter of the message method");
            }
        }
        for (String argument : expected) {
            if (!used.contains(argument)) {
                problems.add("Unused parameter '" + argument + "' is declared on the message method but is not "
                        + "referenced in the message text");
            }
        }
        return problems;
    }

    /**
     * @param text the ICU message format pattern
     * @return the named arguments referenced in the pattern
     * @throws RuntimeException if the pattern has a syntax error
     */
    public static Set<String> arguments(String text) {
        return argumentNames(new MessagePattern(text));
    }

    private static Set<String> argumentNames(MessagePattern pattern) {
        Set<String> arguments = new LinkedHashSet<>();
        int count = pattern.countParts();
        for (int i = 0; i < count; i++) {
            MessagePattern.Part part = pattern.getPart(i);
            if (part.getType() == MessagePattern.Part.Type.ARG_NAME) {
                arguments.add(pattern.getSubstring(part));
            }
        }
        return arguments;
    }

    private static boolean hasNumberedArgument(MessagePattern pattern) {
        int count = pattern.countParts();
        for (int i = 0; i < count; i++) {
            if (pattern.getPart(i).getType() == MessagePattern.Part.Type.ARG_NUMBER) {
                return true;
            }
        }
        return false;
    }

    private static List<String> unsupportedArgumentTypes(MessagePattern pattern) {
        List<String> unsupported = new ArrayList<>();
        int count = pattern.countParts();
        for (int i = 0; i < count; i++) {
            MessagePattern.Part part = pattern.getPart(i);
            if (part.getType() == MessagePattern.Part.Type.ARG_START) {
                MessagePattern.ArgType argType = part.getArgType();
                if (argType == MessagePattern.ArgType.CHOICE) {
                    unsupported.add("choice");
                } else if (argType == MessagePattern.ArgType.SIMPLE) {
                    // A simple argument is ARG_START, ARG_NAME|ARG_NUMBER, ARG_TYPE, ...
                    String type = pattern.getSubstring(pattern.getPart(i + 2)).toLowerCase(ROOT);
                    if (!SUPPORTED_SIMPLE_TYPES.contains(type)) {
                        unsupported.add(type);
                    }
                }
            }
        }
        return unsupported;
    }

    private static boolean hasApostropheBeforeBrace(String text) {
        // A doubled apostrophe ('') is the ICU escape for a literal apostrophe and does not start a quoted literal.
        // Remove doubled apostrophes first, then check whether a (now lone) apostrophe directly precedes a brace.
        String withoutEscapes = text.replace("''", "");
        return withoutEscapes.contains("'{");
    }
}
