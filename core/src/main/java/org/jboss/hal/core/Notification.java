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
package org.jboss.hal.core;

import org.gwtproject.safehtml.shared.SafeHtmlUtils;
import org.patternfly.component.Severity;

import elemental2.core.JsArray;
import elemental2.core.JsDate;
import jsinterop.annotations.JsOverlay;
import jsinterop.annotations.JsPackage;
import jsinterop.annotations.JsType;

import static org.jboss.elemento.Id.uuid;
import static org.jboss.hal.core.CoreMessages.coreMsg;
import static org.jboss.hal.core.NotificationDetails.notificationDetails;
import static org.patternfly.component.Severity.danger;
import static org.patternfly.component.Severity.info;
import static org.patternfly.component.Severity.success;
import static org.patternfly.component.Severity.warning;

/**
 * A notification displayed in the console's notification drawer. Backed by a native JavaScript object via JsInterop for
 * compatibility with PouchDB storage. Use the static factory methods ({@link #info(String, String)},
 * {@link #success(String, String)}, {@link #warning(String, String)}, {@link #error(String, String)}) to create instances.
 *
 * <p>
 * Notifications can carry additional {@link #details(String) details} and track their {@link #read} and {@link #cleared} state.
 */
@JsType(isNative = true, namespace = JsPackage.GLOBAL, name = "Object")
public class Notification {

    // ------------------------------------------------------ factory

    /** Creates an informational notification with the given title and description. */
    @JsOverlay
    public static Notification info(String title, String description) {
        return notification(info, title, description);
    }

    /** Creates a success notification with the given title and description. */
    @JsOverlay
    public static Notification success(String title, String description) {
        return notification(success, title, description);
    }

    /** Creates a warning notification with the given title and description. */
    @JsOverlay
    public static Notification warning(String title, String description) {
        return notification(warning, title, description);
    }

    /** Creates an error notification with the given title and description. */
    @JsOverlay
    public static Notification error(String title, String description) {
        return notification(danger, title, description);
    }

    /** Creates a "not yet implemented" informational notification. */
    @JsOverlay
    public static Notification nyi() {
        return notification(info, coreMsg().notYetImplementedTitle(), coreMsg().notYetImplemented());
    }

    @JsOverlay
    static Notification notification(Severity severity, String title, String description) {
        Notification notification = new Notification();
        notification.id = uuid();
        notification.read = false;
        notification.cleared = false;
        notification.timestamp = JsDate.now();
        notification.details = new JsArray<>();
        notification.severity = severity.name();
        notification.title = SafeHtmlUtils.htmlEscape(title);
        notification.description = SafeHtmlUtils.htmlEscape(description);
        return notification;
    }

    // ------------------------------------------------------ instance

    /** Unique identifier for this notification. */
    public String id;
    /** Severity level stored as a string for native JavaScript compatibility. Use {@link #severity()} for the typed enum. */
    public String severity;
    /** Short headline displayed as the notification title. */
    public String title;
    /** Detailed description displayed below the title. */
    public String description;
    /** Additional detail entries attached to this notification. */
    public JsArray<NotificationDetails> details;
    /** Creation timestamp in milliseconds since the epoch. */
    public double timestamp;
    /** Whether this notification has been marked as read. */
    public boolean read;
    /** Whether this notification has been cleared from the notification drawer. */
    public boolean cleared;

    // ------------------------------------------------------ builder

    /** Appends plain-text details to this notification and returns {@code this} for chaining. */
    @JsOverlay
    public final Notification details(String details) {
        this.details.push(notificationDetails(details, false));
        return this;
    }

    /**
     * Appends details to this notification and returns {@code this} for chaining.
     *
     * @param details      the detail text to append
     * @param preformatted {@code true} to render the details as preformatted text
     */
    @JsOverlay
    public final Notification details(String details, boolean preformatted) {
        this.details.push(notificationDetails(details, preformatted));
        return this;
    }

    // ------------------------------------------------------ api

    /** Returns the notification severity as a typed {@link org.patternfly.component.Severity} enum value. */
    @JsOverlay
    public final Severity severity() {
        return Severity.of(severity);
    }

    /** Returns the age of this notification in milliseconds since it was created. */
    @JsOverlay
    public final double age() {
        return JsDate.now() - timestamp;
    }
}
