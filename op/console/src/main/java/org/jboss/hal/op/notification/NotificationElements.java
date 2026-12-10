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
package org.jboss.hal.op.notification;

import org.jboss.hal.core.Notifications;
import org.jboss.hal.resources.Identifiers;
import org.jboss.hal.resources.Keys;
import org.jboss.hal.resources.OuiaIds;
import org.patternfly.component.notification.NotificationBadge;
import org.patternfly.component.notification.NotificationDrawer;
import org.patternfly.component.notification.NotificationDrawerBody;
import org.patternfly.component.notification.NotificationDrawerItem;
import org.patternfly.component.notification.NotificationDrawerList;

import static org.jboss.hal.op.skeleton.SkeletonMessages.skeletonMsg;
import static org.jboss.hal.ui.UIContext.uic;
import static org.patternfly.component.emptystate.EmptyState.emptyState;
import static org.patternfly.component.emptystate.EmptyStateBody.emptyStateBody;
import static org.patternfly.component.menu.Dropdown.dropdown;
import static org.patternfly.component.menu.DropdownMenu.dropdownMenu;
import static org.patternfly.component.menu.MenuContent.menuContent;
import static org.patternfly.component.menu.MenuItem.menuItem;
import static org.patternfly.component.menu.MenuList.menuList;
import static org.patternfly.component.notification.NotificationBadge.notificationBadge;
import static org.patternfly.component.notification.NotificationDrawer.notificationDrawer;
import static org.patternfly.component.notification.NotificationDrawerBody.notificationDrawerBody;
import static org.patternfly.component.notification.NotificationDrawerHeader.notificationDrawerHeader;
import static org.patternfly.component.notification.NotificationDrawerList.notificationDrawerList;
import static org.patternfly.icon.IconSets.fas.ellipsisVertical;
import static org.patternfly.icon.IconSets.fas.magnifyingGlass;

/**
 * Creates and wires the notification badge and notification drawer components. The badge toggles the drawer visibility
 * and reflects unread notification counts. The drawer displays notification items with actions for marking as read and
 * clearing.
 */
public class NotificationElements {

    /** Creates a new set of notification elements with a connected badge and drawer. */
    public static NotificationElements notificationElements() {
        return new NotificationElements();
    }

    private final NotificationBadge badge;
    private final NotificationDrawer drawer;

    NotificationElements() {
        this.badge = notificationBadge().registerComponent();
        this.drawer = notificationDrawer();

        Notifications notifications = uic().notifications();
        NotificationDrawerList notificationDrawerList = notificationDrawerList().registerSubComponent();
        NotificationDrawerBody notificationDrawerBody = notificationDrawerBody().registerSubComponent()
                .addList(notificationDrawerList)
                .addEmptyState(emptyState()
                        .icon(magnifyingGlass())
                        .text(skeletonMsg().noNotificationsTitle())
                        .addBody(emptyStateBody()
                                .text(skeletonMsg().noNotifications())));

        drawer.addHeader(notificationDrawerHeader().registerSubComponent()
                        .addAction(dropdown(ellipsisVertical(), skeletonMsg().notificationDrawerActions())
                                .addMenu(dropdownMenu()
                                        .addContent(menuContent()
                                                .addList(menuList()
                                                        .addItem(menuItem(Identifiers.MARK_ALL_READ, skeletonMsg().markAllRead())
                                                                .ouiaId(OuiaIds.NOTIFICATION_MARK_ALL_READ)
                                                                .onClick((e, c) -> notifications.markAllAsRead()))
                                                        .addItem(menuItem(Identifiers.CLEAR_ALL, skeletonMsg().clearAll())
                                                                .ouiaId(OuiaIds.NOTIFICATION_CLEAR_ALL)
                                                                .onClick((e, c) -> notifications.clearAll()))
                                                        .addItem(menuItem(Identifiers.UNCLEAR_LAST, skeletonMsg().unclearLast())
                                                                .ouiaId(OuiaIds.NOTIFICATION_UNCLEAR_LAST)
                                                                .onClick((e, c) -> notifications.unclearLast())))))))
                .addBody(notificationDrawerBody);
        notificationDrawerBody.markEmpty(true);

        badge.onToggle((event, component, expanded) -> {
            if (expanded) {
                for (NotificationDrawerItem item : notificationDrawerList.items()) {
                    org.jboss.hal.core.Notification notification = item.get(Keys.NOTIFICATION);
                    if (notification != null) {
                        if (notification.age() < Notifications.RELATIVE_TIME_THRESHOLD) {
                            item.timestamp(notifications.timestamp(notification.id));
                        }
                    }
                }
            }
        });
    }

    /** Returns the notification badge component. */
    public NotificationBadge badge() {
        return badge;
    }

    /** Returns the notification drawer component. */
    public NotificationDrawer drawer() {
        return drawer;
    }
}
