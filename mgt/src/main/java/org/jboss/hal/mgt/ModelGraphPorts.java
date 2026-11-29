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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.jboss.hal.env.Version;

import static java.util.Collections.singletonList;

/**
 * Computes the ports of MGT containers to probe for a given WildFly version.
 *
 * <p>The port of an MGT container is derived from the WildFly version: {@code 7000 + major * 10 + minor}. Released versions
 * only use the exact port. Snapshot versions usually have no MGT container yet, so the previous major version (with minor
 * version 0) is added as a single fallback candidate. Minor versions {@code >= 10} would collide with the next major version,
 * but WildFly does not use such minor versions.
 */
final class ModelGraphPorts {

    static final int HTTP_PORT_BASE = 7000;
    private static final int MAX_PORT = 65535;
    private static final String SNAPSHOT = "SNAPSHOT";

    private ModelGraphPorts() {
    }

    /** Returns the MGT port for the given version. */
    static int port(Version version) {
        return port(version.major(), version.minor());
    }

    /**
     * Returns the ports to probe in order of preference. A valid override port (1..65535) is returned as the only candidate.
     * Otherwise the exact port comes first, followed by the port of the previous major version if the version is a snapshot.
     */
    static List<Integer> candidates(Version version, int overridePort) {
        if (validPort(overridePort)) {
            return singletonList(overridePort);
        }
        int exact = port(version);
        if (snapshot(version) && version.major() > 1) {
            return List.of(exact, port(version.major() - 1, 0));
        }
        return singletonList(exact);
    }

    /**
     * Returns whether an MGT container reporting the given WildFly version (as returned by {@code /api/identity}) belongs to
     * the given port. Returns {@code false} if the version is missing or invalid.
     */
    static boolean serves(int port, String version) {
        if (version == null || version.isEmpty()) {
            return false;
        }
        try {
            return port(Version.parseVersion(version)) == port;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    static boolean validPort(int port) {
        return port > 0 && port <= MAX_PORT;
    }

    static boolean snapshot(Version version) {
        return version.qualifier().contains(SNAPSHOT);
    }

    private static int port(int major, int minor) {
        return HTTP_PORT_BASE + major * 10 + minor;
    }
}
