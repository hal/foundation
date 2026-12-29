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

/**
 * One histogram bucket with the number of recordings in its range.
 *
 * @param lower the lower bound or {@code null} if the bucket is open towards negative infinity
 * @param upper the upper bound or {@code null} if the bucket is open towards positive infinity
 * @param count the number of recordings in this bucket (not cumulative)
 */
public record Bucket(Double lower, Double upper, long count) {}
