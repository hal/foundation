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

import org.jboss.hal.dmr.ModelNode;

/** Builds {@code read-telemetry} metric samples for tests, using the field names of the server's reply. */
final class Samples {

    static TestSample sample(String name, String source, String type, String statistic, long timestamp, double value,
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
        return new TestSample(node);
    }

    /** A sample without a {@code value} field. */
    static TestSample sampleWithoutValue(String name, String source, String type, String statistic, long timestamp) {
        TestSample sample = sample(name, source, type, statistic, timestamp, 0);
        sample.remove("value");
        return sample;
    }

    private Samples() {
    }

    /** Test-only sample with fluent setters for the optional fields. */
    static final class TestSample extends MetricSample {

        TestSample(ModelNode node) {
            super(node);
        }

        TestSample withUnit(String unit) {
            get("unit").set(unit);
            return this;
        }

        TestSample withTemporality(String temporality, long startTime) {
            get("temporality").set(temporality);
            get("start-time").set(startTime);
            return this;
        }

        /** The last count gets no {@code upper-bound} (open end), so {@code counts} has one element more than the bounds. */
        TestSample withBuckets(double[] upperBounds, long[] counts) {
            ModelNode buckets = get("buckets").setEmptyList();
            for (int i = 0; i < counts.length; i++) {
                ModelNode bucket = new ModelNode();
                bucket.get("count").set(counts[i]);
                if (i < upperBounds.length) {
                    bucket.get("upper-bound").set(upperBounds[i]);
                }
                buckets.add(bucket);
            }
            return this;
        }

        TestSample withPercentiles(String unit, double... rankValuePairs) {
            ModelNode percentiles = get("percentiles").setEmptyList();
            for (int i = 0; i + 1 < rankValuePairs.length; i += 2) {
                ModelNode percentile = new ModelNode();
                percentile.get("rank").set(rankValuePairs[i]);
                percentile.get("value").set(rankValuePairs[i + 1]);
                percentiles.add(percentile);
            }
            get("percentile-unit").set(unit);
            return this;
        }

        TestSample withDiscrete(boolean discrete) {
            get("discrete").set(discrete);
            return this;
        }
    }
}
