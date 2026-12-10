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
package org.jboss.hal.op.search;

import org.jboss.elemento.i18n.Message;
import org.jboss.elemento.i18n.MessageBundle;

/** Messages of the universal search in the masthead. */
@MessageBundle(namespace = "hal")
public interface UniversalSearchMessages {

    /** @return the singleton instance of this bundle. */
    static UniversalSearchMessages searchMsg() {
        return UniversalSearchMessagesImpl.INSTANCE;
    }

    /** Placeholder of the search input if the model graph is not available and only addresses can be entered. */
    @Message("Go to a resource…")
    String placeholderAddressOnly();

    /**
     * Placeholder of the search input if the model graph is available. {attribute}, {resource}, {operation} and
     * {capability} are the prefixes that filter by attribute, resource, operation and capability ("a:", "r:", "o:",
     * "c:"). {address} is the character that starts a resource address ("/").
     */
    @Message("Search or filter by {attribute} {resource} {operation} {capability} — start with {address} for addresses…")
    String placeholder(String attribute, String resource, String operation, String capability, String address);

    /** Error shown if the entered value is not a valid resource address. {value} is the entered value. */
    @Message("\"{value}\" is not a valid resource address")
    String invalidAddress(String value);

    /** Error shown if a wildcard address does not resolve to any resource. */
    @Message("No matching resources found")
    String noMatchingResources();

    /** Error shown if a search result does not resolve to any resource. */
    @Message("No matching resources found.")
    String noMatchingResourcesForResult();

    /** Error shown if no resources were found for a search result. {name} is the name of the search result. */
    @Message("No resources found for {name}.")
    String noResourcesFoundFor(String name);

    /** Error shown if a resource does not exist. {address} is the address of the resource. */
    @Message("The resource {address} does not exist.")
    String resourceNotFound(String address);

    /**
     * Header of the pick list if a resource address with wildcards resolves to several resources. {name} is the resource
     * address, {count} the number of resources.
     */
    @Message("The resource \"{name}\" can be resolved to {count, plural, one {# resource} other {# resources}}. "
            + "Please select one.")
    String pickResource(String name, int count);

    /**
     * Header of the pick list if an attribute is defined in several resources. {name} is the attribute name, {count} the
     * number of resources.
     */
    @Message("The attribute \"{name}\" is defined in {count, plural, one {# resource} other {# resources}}. "
            + "Please select one.")
    String pickAttribute(String name, int count);

    /**
     * Header of the pick list if an operation is defined in several resources. {name} is the operation name, {count} the
     * number of resources.
     */
    @Message("The operation \"{name}\" is defined in {count, plural, one {# resource} other {# resources}}. "
            + "Please select one.")
    String pickOperation(String name, int count);

    /**
     * Header of the pick list if a capability is declared in several resources. {name} is the capability name, {count}
     * the number of resources.
     */
    @Message("The capability \"{name}\" is declared in {count, plural, one {# resource} other {# resources}}. "
            + "Please select one.")
    String pickCapability(String name, int count);

    /** Header of the pick list for any other search. {count} is the number of matching resources. */
    @Message("Found {count, plural, one {# matching resource} other {# matching resources}}. Please select one.")
    String pickMatching(int count);
}
