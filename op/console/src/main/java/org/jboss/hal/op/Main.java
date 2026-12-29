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
package org.jboss.hal.op;

import jakarta.annotation.PostConstruct;
import jakarta.inject.Inject;

import org.jboss.elemento.flow.FlowContext;
import org.jboss.elemento.logger.Logger;
import org.jboss.elemento.router.PlaceManager;
import org.jboss.hal.core.ActivityTracker;
import org.jboss.hal.core.Notification;
import org.jboss.hal.core.Notifications;
import org.jboss.hal.mgt.ModelGraphConnection;
import org.jboss.hal.op.bootstrap.Bootstrap;
import org.jboss.hal.op.bootstrap.BootstrapError;
import org.jboss.hal.op.endpoint.EndpointStorage;
import org.jboss.hal.op.search.UniversalSearch;
import org.jboss.hal.ui.navigation.spi.NavigationItemRegistry;
import org.patternfly.component.navigation.Navigation;
import org.treblereel.j2cl.processors.annotations.GWT3EntryPoint;

import io.crysknife.annotation.Application;

import static elemental2.dom.DomGlobal.document;
import static org.jboss.elemento.Elements.insertFirst;
import static org.jboss.hal.op.bootstrap.BootstrapErrorElement.bootstrapError;
import static org.jboss.hal.op.bootstrap.BootstrapMessages.bootstrapMsg;
import static org.jboss.hal.op.bootstrap.LoadMessages.FAILED_LOCALE;
import static org.jboss.hal.op.skeleton.ErrorSkeleton.errorSkeleton;
import static org.jboss.hal.op.skeleton.Skeleton.skeleton;

/**
 * Entry point of the halOP console application. Initializes CDI, runs the bootstrap sequence, and either sets up the main
 * skeleton with navigation or shows an error page if the bootstrap fails.
 */
@Application(packages = {"org.jboss.hal"})
public class Main {

    private static final Logger logger = Logger.getLogger(Main.class.getName());

    @Inject Bootstrap bootstrap;
    @Inject EndpointStorage endpointStorage;
    @Inject Navigation navigation;
    @Inject NavigationItemRegistry navigationItemRegistry;
    @Inject Notifications notifications;
    @Inject PlaceManager placeManager;
    @Inject ModelGraphConnection modelGraphConnection;

    @GWT3EntryPoint
    public void onModuleLoad() {
        new MainBootstrap(this).initialize();
    }

    @PostConstruct
    void init() {
        bootstrap.run().subscribe(context -> {
            if (context.isSuccessful()) {
                afterBootstrap(context);
            } else {
                logger.debug("Bootstrap failed");
                BootstrapError error = context.pop(BootstrapError.UNKNOWN);
                insertFirst(document.body, errorSkeleton().add(bootstrapError(error)));
            }
        });
    }

    private void afterBootstrap(FlowContext context) {
        logger.debug("Bootstrap completed");
        insertFirst(document.body, skeleton(endpointStorage, navigation));
        String failedLocale = context.get(FAILED_LOCALE);
        if (failedLocale != null) {
            notifications.send(Notification.warning(bootstrapMsg().translationsUnavailable(),
                    bootstrapMsg().translationsUnavailableDescription(failedLocale)));
        }
        // start evaluating the navigation items before the first place; the registry re-highlights once items arrive
        navigationItemRegistry.start();
        placeManager.start();
        UniversalSearch.registerShortcut();
        modelGraphConnection.ping();

        new ActivityTracker(
                modelGraphConnection::ping,
                () -> {
                    // pause any polling intervals
                }).start();
    }
}
