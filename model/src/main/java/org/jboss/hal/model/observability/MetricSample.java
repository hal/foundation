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
package org.jboss.hal.model.observability;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.jboss.hal.dmr.ModelNode;
import org.jboss.hal.dmr.ModelNodeHelper;
import org.jboss.hal.dmr.Property;

/**
 * One metric sample of a {@code read-telemetry} reply. This is the only class that knows the field names of the reply;
 * the raw node stays available for showing all fields.
 */
public class MetricSample extends ModelNode {

    private static final String ATTRIBUTES = "attributes";
    private static final String BUCKET_UNIT = "bucket-unit";
    private static final String BUCKETS = "buckets";
    private static final String COUNT = "count";
    private static final String DISCRETE = "discrete";
    private static final String LOWER_BOUND = "lower-bound";
    private static final String METER_TYPE = "meter-type";
    private static final String NAME = "name";
    private static final String PERCENTILE_UNIT = "percentile-unit";
    private static final String PERCENTILES = "percentiles";
    private static final String RANK = "rank";
    private static final String SOURCE = "source";
    private static final String START_TIME = "start-time";
    private static final String STATISTIC = "statistic";
    private static final String TEMPORALITY = "temporality";
    private static final String TIMESTAMP = "timestamp";
    private static final String UNIT = "unit";
    private static final String UPPER_BOUND = "upper-bound";
    private static final String VALUE = "value";

    // parsed on first use and kept: the sample is read, not modified, once it's grouped into meters
    private List<Bucket> buckets;
    private List<Percentile> percentiles;

    public MetricSample(ModelNode node) {
        set(node);
    }

    public String name() {
        return text(NAME);
    }

    public MetricSource source() {
        return MetricSource.of(text(SOURCE));
    }

    /** Epoch milliseconds. */
    public long timestamp() {
        return hasDefined(TIMESTAMP) ? get(TIMESTAMP).asLong() : 0;
    }

    /** The tag set sorted by key, empty if there are no attributes. */
    public Map<String, String> attributes() {
        if (!hasDefined(ATTRIBUTES)) {
            return Collections.emptyMap();
        }
        Map<String, String> attributes = new TreeMap<>();
        for (Property property : get(ATTRIBUTES).asPropertyList()) {
            attributes.put(property.getName(), property.getValue().asString());
        }
        return Collections.unmodifiableMap(attributes);
    }

    public MeterType meterType() {
        return ModelNodeHelper.asEnumValue(this, METER_TYPE, MeterType::valueOf, MeterType.UNDEFINED);
    }

    public String statistic() {
        return text(STATISTIC);
    }

    /** Whether the sample has a defined, finite value. */
    public boolean hasValue() {
        return hasDefined(VALUE) && Double.isFinite(get(VALUE).asDouble());
    }

    /** The value, {@link Double#NaN} if undefined. */
    public double value() {
        return hasDefined(VALUE) ? get(VALUE).asDouble() : Double.NaN;
    }

    /** The unit as reported by the server, empty if undefined. */
    public String unit() {
        return text(UNIT);
    }

    public Temporality temporality() {
        return ModelNodeHelper.asEnumValue(this, TEMPORALITY, Temporality::valueOf, Temporality.UNDEFINED);
    }

    /** Start of the cumulative sequence (epoch milliseconds), -1 if undefined. */
    public long startTime() {
        return hasDefined(START_TIME) ? get(START_TIME).asLong() : -1;
    }

    /** The buckets. A missing lower bound is the previous bucket's upper bound; a missing bound is open. */
    public List<Bucket> buckets() {
        if (buckets == null) {
            buckets = parseBuckets();
        }
        return buckets;
    }

    private List<Bucket> parseBuckets() {
        if (!hasDefined(BUCKETS)) {
            return Collections.emptyList();
        }
        List<Bucket> buckets = new ArrayList<>();
        Double previous = null;
        for (ModelNode bucket : get(BUCKETS).asList()) {
            Double lower = bucket.hasDefined(LOWER_BOUND) ? Double.valueOf(bucket.get(LOWER_BOUND).asDouble()) : previous;
            Double upper = bucket.hasDefined(UPPER_BOUND) ? Double.valueOf(bucket.get(UPPER_BOUND).asDouble()) : null;
            long count = bucket.hasDefined(COUNT) ? bucket.get(COUNT).asLong() : 0;
            buckets.add(new Bucket(lower, upper, count));
            previous = upper;
        }
        return Collections.unmodifiableList(buckets);
    }

    public String bucketUnit() {
        return text(BUCKET_UNIT);
    }

    /** The published percentiles sorted by rank. */
    public List<Percentile> percentiles() {
        if (percentiles == null) {
            percentiles = parsePercentiles();
        }
        return percentiles;
    }

    private List<Percentile> parsePercentiles() {
        if (!hasDefined(PERCENTILES)) {
            return Collections.emptyList();
        }
        List<Percentile> percentiles = new ArrayList<>();
        for (ModelNode percentile : get(PERCENTILES).asList()) {
            if (percentile.hasDefined(RANK) && percentile.hasDefined(VALUE)) {
                percentiles.add(new Percentile(percentile.get(RANK).asDouble(), percentile.get(VALUE).asDouble()));
            }
        }
        percentiles.sort(Comparator.comparingDouble(Percentile::rank));
        return Collections.unmodifiableList(percentiles);
    }

    public String percentileUnit() {
        return text(PERCENTILE_UNIT);
    }

    /** Whether the gauge reports discrete values (drawn as steps). */
    public boolean discrete() {
        return hasDefined(DISCRETE) && get(DISCRETE).asBoolean();
    }

    private String text(String field) {
        return hasDefined(field) ? get(field).asString() : "";
    }
}
