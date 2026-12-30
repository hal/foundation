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
package org.jboss.hal.op.observability;

import static elemental2.dom.DomGlobal.clearInterval;
import static elemental2.dom.DomGlobal.document;
import static elemental2.dom.DomGlobal.setInterval;

/** Runs a refresh every 5 seconds while live, the browser tab is visible and no request is in flight. */
final class TelemetryPoller {

    private static final int INTERVAL_MS = 5000;

    private double timer;
    private boolean running;
    private boolean live;
    private boolean busy;

    TelemetryPoller() {
        this.live = true;
    }

    void start(Runnable tick) {
        stop();
        running = true;
        timer = setInterval(__ -> {
            if (live && !busy && !document.hidden) {
                tick.run();
            }
        }, INTERVAL_MS);
    }

    void stop() {
        if (running) {
            clearInterval(timer);
            running = false;
        }
    }

    void live(boolean live) {
        this.live = live;
    }

    boolean busy() {
        return busy;
    }

    void busy(boolean busy) {
        this.busy = busy;
    }
}
