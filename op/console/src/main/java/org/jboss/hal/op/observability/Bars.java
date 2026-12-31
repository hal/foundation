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

import org.jboss.hal.model.observability.Bucket;
import org.jboss.hal.model.observability.MetricUnit;

/**
 * The bucket bars of a histogram: the recordings within a time range.
 *
 * @param buckets the merged and fitted buckets, empty if the meter has no buckets
 * @param unit    the unit of the bucket bounds
 * @param from    the time of the earliest sample with buckets
 * @param to      the time of the latest sample with buckets
 */
record Bars(List<Bucket> buckets, MetricUnit unit, long from, long to) {}
