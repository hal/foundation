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
package org.jboss.hal.mgt;

import java.util.List;

import org.jboss.hal.env.Version;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModelGraphPortsTest {

    @Test
    void portFromMajorAndMinor() {
        assertEquals(7410, ModelGraphPorts.port(new Version(41, 0, 0)));
        assertEquals(7421, ModelGraphPorts.port(new Version(42, 1, 3)));
    }

    @Test
    void finalVersionHasOnlyExactCandidate() {
        assertEquals(List.of(7420), ModelGraphPorts.candidates(new Version("42.0.0.Final"), 0));
    }

    @Test
    void versionWithoutQualifierHasOnlyExactCandidate() {
        assertEquals(List.of(7420), ModelGraphPorts.candidates(new Version(42, 0, 0), 0));
    }

    @Test
    void snapshotFallsBackToPreviousMajor() {
        assertEquals(List.of(7430, 7420), ModelGraphPorts.candidates(new Version("43.0.0-SNAPSHOT"), 0));
    }

    @Test
    void snapshotWithMinorFallsBackToPreviousMajorWithMinorZero() {
        assertEquals(List.of(7432, 7420), ModelGraphPorts.candidates(new Version("43.2.0-SNAPSHOT"), 0));
    }

    @Test
    void preReleaseSnapshotIsDetected() {
        assertEquals(List.of(7430, 7420), ModelGraphPorts.candidates(new Version("43.0.0.Beta1-SNAPSHOT"), 0));
    }

    @Test
    void snapshotOfMajorOneHasNoFallback() {
        assertEquals(List.of(7010), ModelGraphPorts.candidates(new Version("1.0.0-SNAPSHOT"), 0));
    }

    @Test
    void servesMatchingVersion() {
        assertTrue(ModelGraphPorts.serves(7420, "42.0.0"));
        assertTrue(ModelGraphPorts.serves(7420, "42.0.1.Final"));
    }

    @Test
    void doesNotServeOtherVersion() {
        assertFalse(ModelGraphPorts.serves(7420, "41.0.0"));
        assertFalse(ModelGraphPorts.serves(7430, "42.0.0"));
    }

    @Test
    void doesNotServeInvalidVersion() {
        assertFalse(ModelGraphPorts.serves(7420, null));
        assertFalse(ModelGraphPorts.serves(7420, ""));
        assertFalse(ModelGraphPorts.serves(7420, "not-a-version"));
    }

    @Test
    void overridePortWins() {
        assertEquals(List.of(7999), ModelGraphPorts.candidates(new Version("43.0.0-SNAPSHOT"), 7999));
    }

    @Test
    void invalidOverridePortIsIgnored() {
        assertEquals(List.of(7420), ModelGraphPorts.candidates(new Version(42, 0, 0), -1));
        assertEquals(List.of(7420), ModelGraphPorts.candidates(new Version(42, 0, 0), 70000));
    }
}
