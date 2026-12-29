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

import org.jboss.hal.model.observability.Reading;

/**
 * One plotted line.
 *
 * @param label    the legend label
 * @param readings the time-ordered points
 * @param dashed   whether to draw the line dashed (maximum)
 * @param step     whether to draw the line as steps (discrete values)
 */
record Line(String label, List<Reading> readings, boolean dashed, boolean step) {}
