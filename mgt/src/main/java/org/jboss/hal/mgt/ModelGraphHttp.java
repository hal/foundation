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

import java.util.function.Function;

import org.jboss.elemento.logger.Logger;

import elemental2.dom.RequestInit;
import elemental2.promise.Promise;

import static elemental2.dom.DomGlobal.fetch;

/**
 * Sends GET requests to the MGT REST API. Shared by all ModelGraph service classes. The returned promises never reject: on
 * any error (network error, non-2xx status, invalid JSON, or an exception in the mapper) the given fallback is returned.
 */
final class ModelGraphHttp {

    private static final Logger logger = Logger.getLogger(ModelGraphHttp.class.getName());

    /**
     * Fetches the given URL, maps the JSON response using {@code mapper}, and logs failures as errors. {@code what} describes
     * the request in log messages.
     */
    static <T> Promise<T> get(String url, String what, Function<Object, T> mapper, T fallback) {
        return get(url, what, mapper, fallback, false);
    }

    /**
     * Like {@link #get(String, String, Function, Object)}, but logs failures at debug level only. Use this if failures are
     * expected, e.g. when probing for MGT containers.
     */
    static <T> Promise<T> probe(String url, String what, Function<Object, T> mapper, T fallback) {
        return get(url, what, mapper, fallback, true);
    }

    private static <T> Promise<T> get(String url, String what, Function<Object, T> mapper, T fallback,
            boolean failureExpected) {
        RequestInit init = RequestInit.create();
        init.setMethod("GET");
        init.setMode("cors");

        logger.debug("GET %s (%s)", url, what);
        return fetch(url, init)
                .then(response -> {
                    if (response.ok) {
                        return response.json().then(json -> Promise.resolve(mapper.apply(json)));
                    }
                    fail(failureExpected, "%s failed with status %d: %s", what, response.status, url);
                    return Promise.resolve(fallback);
                })
                .catch_(error -> {
                    fail(failureExpected, "%s failed: %s (%s)", what, String.valueOf(error), url);
                    return Promise.resolve(fallback);
                });
    }

    private static void fail(boolean failureExpected, String format, Object... params) {
        if (failureExpected) {
            logger.debug(format, params);
        } else {
            logger.error(format, params);
        }
    }
}
