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
package org.jboss.hal.op.task;

import jakarta.enterprise.context.Dependent;

import org.jboss.hal.task.Task;

import elemental2.dom.Element;
import elemental2.dom.HTMLElement;

import static org.jboss.hal.core.Notification.nyi;
import static org.jboss.hal.op.task.TaskMessages.taskMsg;
import static org.jboss.hal.ui.UIContext.uic;
import static org.patternfly.component.content.Content.content;
import static org.patternfly.component.content.ContentType.p;
import static org.patternfly.icon.IconSets.far.clipboard;

/**
 * Task for configuring the logging subsystem, including changing log levels for the {@code ROOT} logger and other
 * categories, and applying changes to handlers. Not yet implemented.
 */
@Dependent
public class LoggingTask implements Task {

    /** Unique identifier for this task. */
    public static final String TASK_ID = "logging";

    // Names of a log category and a log handler, passed as message arguments so that they're never translated
    private static final String ROOT_CATEGORY = "ROOT";
    private static final String CONSOLE_HANDLER = "CONSOLE";

    @Override
    public String id() {
        return TASK_ID;
    }

    @Override
    public String title() {
        return taskMsg().loggingTitle();
    }

    @Override
    public Element icon() {
        return clipboard().element();
    }

    @Override
    public HTMLElement summary() {
        return content(p)
                .html(taskMsg().loggingSummary(ROOT_CATEGORY, CONSOLE_HANDLER))
                .element();
    }

    @Override
    public Iterable<HTMLElement> elements() {
        return null;
    }

    @Override
    public void run() {
        // 1. Read the current handlers of the ROOT logger:
        //    /subsystem=logging/root-logger=ROOT:read-attribute(name=handlers)
        // 2. Find the referenced handlers in the list of resources returned by
        //    /core-service=capability-registry:get-provider-points(name=org.wildfly.logging.handler)
        // 3. Adjust the level attribute in
        //    /subsystem=logging/root-logger=ROOT:write-attribute(name=level,value=<LEVEL>)
        //    /subsystem=logging/<abc>-handler=<handler-name>:write-attribute(name=level,value=<LEVEL>)
        uic().notifications().send(nyi());
    }

    @Override
    public boolean enabled() {
        return false;
    }
}
