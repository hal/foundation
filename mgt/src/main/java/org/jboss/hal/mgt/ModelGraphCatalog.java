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

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.jboss.elemento.logger.Logger;

import elemental2.core.Global;
import elemental2.promise.Promise;
import jsinterop.base.Js;
import jsinterop.base.JsPropertyMap;


/**
 * Queries the MGT catalog API for faceted search across resources, attributes, operations, and capabilities.
 */
@ApplicationScoped
public class ModelGraphCatalog {

    private static final Logger logger = Logger.getLogger(ModelGraphCatalog.class.getName());

    private final ModelGraphEndpoint endpoint;

    @Inject
    public ModelGraphCatalog(ModelGraphEndpoint endpoint) {
        this.endpoint = endpoint;
    }

    /** Queries the MGT catalog API with the given filter. Returns a promise that resolves to the catalog response. */
    public Promise<CatalogResponse> search(CatalogQuery query) {
        StringBuilder url = endpoint.api().append("catalog");
        String queryString = query.toQueryString(Global::encodeURIComponent);
        if (!queryString.isEmpty()) {
            url.append("?").append(queryString);
        }
        return ModelGraphHttp.get(url.toString(), "Model graph catalog search", json -> {
            CatalogResponse catalogResponse = (CatalogResponse) json;
            logger.debug("Model graph catalog returned %d of %d results",
                    catalogResponse.results != null ? catalogResponse.results.length : 0, catalogResponse.total);
            return catalogResponse;
        }, emptyCatalogResponse());
    }

    private CatalogResponse emptyCatalogResponse() {
        JsPropertyMap<Object> map = JsPropertyMap.of();
        map.set("results", new CatalogResult[0]);
        map.set("total", 0);
        map.set("limit", 0);
        map.set("offset", 0);
        return Js.uncheckedCast(map);
    }
}
