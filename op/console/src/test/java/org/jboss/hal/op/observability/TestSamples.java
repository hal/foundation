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

import java.util.List;

import org.jboss.hal.dmr.ModelNode;
import org.jboss.hal.model.observability.Meter;
import org.jboss.hal.model.observability.Meters;
import org.jboss.hal.model.observability.MetricSample;

/** Builds {@code read-telemetry} samples and meters for tests (mirrors the helper in the model module). */
final class TestSamples {

    static ModelNode sample(String name, String source, String type, String statistic, long timestamp, double value,
            String... attributeKeyValues) {
        ModelNode node = new ModelNode();
        node.get("name").set(name);
        node.get("source").set(source);
        node.get("timestamp").set(timestamp);
        ModelNode attributes = node.get("attributes").setEmptyObject();
        for (int i = 0; i + 1 < attributeKeyValues.length; i += 2) {
            attributes.get(attributeKeyValues[i]).set(attributeKeyValues[i + 1]);
        }
        node.get("meter-type").set(type);
        node.get("statistic").set(statistic);
        node.get("value").set(value);
        return node;
    }

    static ModelNode withBuckets(ModelNode node, double[] upperBounds, long[] counts) {
        ModelNode buckets = node.get("buckets").setEmptyList();
        for (int i = 0; i < counts.length; i++) {
            ModelNode bucket = new ModelNode();
            bucket.get("count").set(counts[i]);
            if (i < upperBounds.length) {
                bucket.get("upper-bound").set(upperBounds[i]);
            }
            buckets.add(bucket);
        }
        return node;
    }

    static ModelNode withPercentiles(ModelNode node, double... rankValuePairs) {
        ModelNode percentiles = node.get("percentiles").setEmptyList();
        for (int i = 0; i + 1 < rankValuePairs.length; i += 2) {
            ModelNode percentile = new ModelNode();
            percentile.get("rank").set(rankValuePairs[i]);
            percentile.get("value").set(rankValuePairs[i + 1]);
            percentiles.add(percentile);
        }
        return node;
    }

    static ModelNode with(ModelNode node, String field, String value) {
        node.get(field).set(value);
        return node;
    }

    static ModelNode with(ModelNode node, String field, boolean value) {
        node.get(field).set(value);
        return node;
    }

    /** Groups the samples and returns the only meter. */
    static Meter meter(ModelNode... samples) {
        List<Meter> meters = Meters.of(java.util.Arrays.stream(samples).map(MetricSample::new).toList());
        if (meters.size() != 1) {
            throw new IllegalArgumentException("Expected one meter, got " + meters);
        }
        return meters.get(0);
    }

    private TestSamples() {
    }
}
