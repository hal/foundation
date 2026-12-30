# Observability Metrics Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or
> superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** A halOP "Observability" page that shows one live card per metric meter (sparkline + current value) with a
detail modal, for standalone servers with the `local-observability` subsystem (issue #568).

**Architecture:** A JVM-testable model in `model` (`org.jboss.hal.model.observability`) wraps `read-telemetry` samples
and groups them into meters, series and readings, including rate/mean/histogram math. `op/console`
(`org.jboss.hal.op.observability`) adds the navigation item, a client, a plain-Java chart classification and line
builder, and the PatternFly UI (toolbar, gallery of cards, modal) built from PFJ 0.19 charts updated in place.

**Tech Stack:** Java 21 → J2CL, Crysknife CDI, Elemento (router, i18n), PatternFly Java 0.19 (components + charts),
HAL DMR, JUnit 5.

**Spec:** `docs/superpowers/specs/2026-12-29-observability-page-design.md` (read it first; it holds the data
contract, the layout sketch, the states table and the spike results).

## Global Constraints

- Apache 2.0 license header on every new file (copy from an existing file), 4-space indent, max line length 128,
  LF; validate with `./check.sh` / format with `./format.sh` before the final commit.
- Standalone only; metrics only. No traces, no domain mode, no used-vs-max dials, no time-range picker.
- Field names of `read-telemetry` replies appear **only** in `MetricSample` (and the request parameters only in
  `TelemetryClient`).
- PF/PFJ components only: no raw `<select>`, `<input>`, `<table>`, no canvas, no custom focus trap.
- UI text goes into `@MessageBundle(namespace = "hal")` bundles. Meter names, attribute names/values and server unit
  strings are data and are **never** translated.
- No `console.log`/debug output in committed code.
- Refresh interval 5000 ms; `limit` 8192; operation `read-telemetry` on `/subsystem=local-observability`.
- Ignore the reply's `dropped` field (no notice on the page).
- Builds: Maven needs to run outside the sandbox (it writes `~/.m2` locks). Use `-Dquickly` only for compile-only
  checks, never when running tests.
- Commits: conventional commits (`feat:`, `test:`, `docs:`), on branch `feat/568-observability-metrics`.

## Review Focus

1. **Empty reply** (fresh server, deployment without metrics, source filter with no data): the page shows the
   no-results/empty state and throws nothing → `MetersTest.emptyReplyYieldsNoMeters`.
2. **Missing or non-finite values** (undefined `value`, NaN gauges): samples are skipped, never plotted as 0 →
   `MetersTest.skipsSamplesWithoutFiniteValue`.
3. **Counter reset / server restart inside the window, and a series with a single reading**: no negative spikes, no
   division by zero, no rate for the first reading → `MetricMathTest.cumulativeRateSkipsResets`,
   `MetricMathTest.singleReadingHasNoRate`.
4. **URL with an unknown deployment or source** (bookmark after undeploy, hand-edited URL): falls back to Server /
   All sources → `ObservabilityFilterTest.unknownSourceFallsBackToAll`, and the page's deployment fallback (Task 6,
   manual check).
5. **Series appearing or disappearing between polls** (new GC cause, deployment metrics): cards add/remove lines and
   keep stable order → `MeterLinesTest.linesAreSortedByLabel` plus the manual check in Task 5.

---

### Task 1: Sample wrapper and unit normalisation (model)

**Files:**
- Create: `model/src/main/java/org/jboss/hal/model/observability/MetricSample.java`
- Create: `model/src/main/java/org/jboss/hal/model/observability/MetricSource.java`
- Create: `model/src/main/java/org/jboss/hal/model/observability/MeterType.java`
- Create: `model/src/main/java/org/jboss/hal/model/observability/Temporality.java`
- Create: `model/src/main/java/org/jboss/hal/model/observability/Bucket.java`
- Create: `model/src/main/java/org/jboss/hal/model/observability/Percentile.java`
- Create: `model/src/main/java/org/jboss/hal/model/observability/MetricUnit.java`
- Create: `model/src/main/java/org/jboss/hal/model/observability/package-info.java`
- Test: `model/src/test/java/org/jboss/hal/model/observability/Samples.java` (test helper)
- Test: `model/src/test/java/org/jboss/hal/model/observability/MetricSampleTest.java`
- Test: `model/src/test/java/org/jboss/hal/model/observability/MetricUnitTest.java`

**Interfaces:**
- Produces:
  - `enum MetricSource { MICROMETER, OPENTELEMETRY, UNDEFINED; String id(); static MetricSource of(String id) }`
    (`id()` = `micrometer` / `opentelemetry`; unknown/empty → `UNDEFINED`)
  - `enum MeterType { GAUGE, COUNTER, TIMER, DISTRIBUTION_SUMMARY, UNDEFINED }`
  - `enum Temporality { CUMULATIVE, DELTA, UNDEFINED }`
  - `record Bucket(Double lower, Double upper, long count)` — `null` bound = open
  - `record Percentile(double rank, double value)`
  - `class MetricSample extends ModelNode` with `MetricSample(ModelNode node)` and:
    `String name()`, `MetricSource source()`, `long timestamp()`, `Map<String, String> attributes()` (sorted by key,
    empty if undefined), `MeterType meterType()`, `String statistic()`, `boolean hasValue()` (defined and finite),
    `double value()`, `String unit()` (`""` if undefined), `Temporality temporality()`, `long startTime()` (`-1` if
    undefined), `List<Bucket> buckets()` (lower bound = explicit `lower-bound`, else previous `upper-bound`),
    `String bucketUnit()`, `List<Percentile> percentiles()` (sorted by rank), `String percentileUnit()`,
    `boolean discrete()`
  - `record MetricUnit(Category category, String label, double factor)` with
    `enum Category { BYTES, DURATION, RATIO, COUNT, UNITLESS, OTHER }`, `static MetricUnit of(String raw)`,
    `static MetricUnit ratio()`. `factor` converts to the base unit (bytes, seconds); `label` is the count noun or
    the verbatim unknown unit.

- [ ] **Step 1: Write `Samples` test helper** — `static MetricSample sample(String name, String source, String type,
  String statistic, long timestamp, double value, String... attributeKeyValues)` building the `ModelNode` with the
  spec's field names; fluent extras `withUnit(String)`, `withTemporality(String, long startTime)`,
  `withBuckets(double[] upperBounds, long[] counts)` (last bucket without `upper-bound`), `withDiscrete(boolean)`.

- [ ] **Step 2: Write the failing tests**

```java
// MetricSampleTest
@Test void readsTypedFields() {
    MetricSample s = sample("jvm.memory.used", "micrometer", "GAUGE", "value", 1000L, 42.0, "area", "heap", "id", "G1 Eden")
            .withUnit("bytes");
    assertEquals("jvm.memory.used", s.name());
    assertEquals(MetricSource.MICROMETER, s.source());
    assertEquals(MeterType.GAUGE, s.meterType());
    assertEquals(Map.of("area", "heap", "id", "G1 Eden"), s.attributes());
    assertEquals(42.0, s.value());
    assertEquals("bytes", s.unit());
    assertEquals(-1L, s.startTime());
    assertEquals(Temporality.UNDEFINED, s.temporality());
}
@Test void bucketsDeriveLowerBoundsAndOpenEnd() {
    MetricSample s = sample("jvm.gc.duration", "opentelemetry", "DISTRIBUTION_SUMMARY", "count", 1000L, 31)
            .withBuckets(new double[]{0.01, 0.1}, new long[]{29, 2, 0});
    assertEquals(List.of(new Bucket(null, 0.01, 29), new Bucket(0.01, 0.1, 2), new Bucket(0.1, null, 0)), s.buckets());
}
@Test void unknownEnumsAreUndefined() { /* source "foo", meter-type "BAR" → UNDEFINED */ }
@Test void undefinedValueHasNoValue() { /* value undefined → hasValue() false; NaN → false */ }

// MetricUnitTest
@Test void normalisesNotations() {
    assertEquals(BYTES, MetricUnit.of("bytes").category());
    assertEquals(BYTES, MetricUnit.of("By").category());
    assertEquals(DURATION, MetricUnit.of("seconds").category());
    assertEquals(DURATION, MetricUnit.of("s").category());
    assertEquals(0.001, MetricUnit.of("ms").factor());
    assertEquals(new MetricUnit(COUNT, "thread", 1), MetricUnit.of("{thread}"));
    assertEquals(new MetricUnit(COUNT, "threads", 1), MetricUnit.of("threads"));
    assertEquals(UNITLESS, MetricUnit.of("1").category());
    assertEquals(UNITLESS, MetricUnit.of("").category());
    assertEquals(new MetricUnit(OTHER, "requests/min", 1), MetricUnit.of("requests/min"));
}
```

- [ ] **Step 3: Run tests to verify they fail**
  Run: `mvn test -pl model -Dtest='MetricSampleTest,MetricUnitTest'` → FAIL (classes missing).

- [ ] **Step 4: Implement the types listed under Interfaces.** Use `ModelNodeHelper.asEnumValue` for the enums.
  `MetricUnit.of`: `bytes`/`By` → BYTES; `s`/`seconds` → DURATION 1; `ms`/`milliseconds` → 0.001; `us`/`µs`/
  `microseconds` → 0.000001; `ns`/`nanoseconds` → 1e-9; `{x}` → COUNT label `x`; `threads`/`classes`/`buffers`
  → COUNT with that label; `1`/empty → UNITLESS; anything else → OTHER verbatim.

- [ ] **Step 5: Run tests to verify they pass** — same command → PASS.

- [ ] **Step 6: Commit** — `feat: add observability metric sample model`

---

### Task 2: Meters, series and grouping (model)

**Files:**
- Create: `model/src/main/java/org/jboss/hal/model/observability/Reading.java`
- Create: `model/src/main/java/org/jboss/hal/model/observability/Series.java`
- Create: `model/src/main/java/org/jboss/hal/model/observability/Meter.java`
- Create: `model/src/main/java/org/jboss/hal/model/observability/Meters.java`
- Test: `model/src/test/java/org/jboss/hal/model/observability/MetersTest.java`

**Interfaces:**
- Consumes: Task 1 types.
- Produces:
  - `record Reading(long time, double value, long startTime)` (`startTime` -1 if none)
  - `final class Series`: `Map<String, String> attributes()`, `String label()` (`"k: v · k2: v2"`, `""` if no
    attributes), `Set<String> statistics()`, `List<Reading> readings(String statistic)` (time-ordered, empty if
    absent), `List<Bucket> latestBuckets()`, `String bucketUnit()`, `List<Percentile> latestPercentiles()`,
    `String percentileUnit()`, `Map<Double, List<Reading>> percentileReadings()`, `boolean discrete()`,
    `List<MetricSample> samples()` (raw, for the data table)
  - `final class Meter`: `String key()` (`name|source|type|temporality`), `String name()`, `MetricSource source()`,
    `MeterType type()`, `Temporality temporality()`, `MetricUnit unit()` (from the first defined unit of statistic
    `value`, `sum`, `total` or `max`), `List<Series> series()` (sorted by `label()`)
  - `final class Meters`: `static List<Meter> of(List<MetricSample> samples)` — sorted by name (case-insensitive),
    then source. All three classes are immutable (unmodifiable collections).

- [ ] **Step 1: Write the failing tests**

```java
@Test void emptyReplyYieldsNoMeters() { assertEquals(List.of(), Meters.of(List.of())); }
@Test void groupsByIdentityAndTagSet() {
    List<Meter> meters = Meters.of(List.of(
            sample("jvm.memory.used", "micrometer", "GAUGE", "value", 1000, 1, "id", "Eden").withUnit("bytes"),
            sample("jvm.memory.used", "micrometer", "GAUGE", "value", 1000, 2, "id", "Old").withUnit("bytes"),
            sample("jvm.memory.used", "opentelemetry", "GAUGE", "value", 1000, 3, "id", "Eden").withUnit("By"),
            sample("jvm.memory.used", "micrometer", "GAUGE", "value", 2000, 4, "id", "Eden").withUnit("bytes")));
    assertEquals(2, meters.size());
    Meter micrometer = meters.get(0);
    assertEquals(MetricSource.MICROMETER, micrometer.source());
    assertEquals(List.of("id: Eden", "id: Old"), micrometer.series().stream().map(Series::label).toList());
    assertEquals(List.of(new Reading(1000, 1, -1), new Reading(2000, 4, -1)),
            micrometer.series().get(0).readings("value"));
    assertEquals(MetricUnit.Category.BYTES, micrometer.unit().category());
}
@Test void keepsStatisticsApartWithinASeries() { /* TIMER count/total/max → statistics() == {count,total,max} */ }
@Test void skipsSamplesWithoutFiniteValue() { /* undefined + NaN value → no reading, meter absent if nothing left */ }
@Test void readingsAreTimeOrderedEvenIfRepliesAreNot() { /* samples at 3000, 1000, 2000 → readings ordered */ }
@Test void sortsMetersByNameThenSource() { /* "b", "A", "a"(otel), "a"(micrometer) */ }
```

- [ ] **Step 2: Run tests to verify they fail** — `mvn test -pl model -Dtest=MetersTest` → FAIL.

- [ ] **Step 3: Implement.** Hot path (spike: naive grouping cost ~55 ms for 8,192 samples): one pass, a
  `HashMap` keyed by `Meter` identity, inner map keyed by the attributes map; append readings and sort a series'
  list only if a timestamp goes backwards (replies are grouped by timestamp). No string concatenation per sample
  except where unavoidable.

- [ ] **Step 4: Run tests to verify they pass** → PASS.

- [ ] **Step 5: Commit** — `feat: group observability samples into meters and series`

---

### Task 3: Rate, mean and histogram math (model)

**Files:**
- Create: `model/src/main/java/org/jboss/hal/model/observability/MetricMath.java`
- Test: `model/src/test/java/org/jboss/hal/model/observability/MetricMathTest.java`

**Interfaces:**
- Consumes: `Reading`, `Bucket`, `Temporality`.
- Produces (all static, pure):
  - `List<Reading> rates(List<Reading> counts, Temporality temporality)` — per second, stamped at the interval end
  - `List<Reading> means(List<Reading> counts, List<Reading> totals, Temporality temporality)` — matched by time
  - `List<Bucket> merge(List<List<Bucket>> layouts)` — sums layouts identical in bounds to the first; others ignored
  - `List<Bucket> fit(List<Bucket> buckets, int maxBars)` — trims zero-count ends, groups neighbours to ≤ `maxBars`
  - `OptionalDouble latest(List<Reading> readings)`
  - `int MAX_BARS = 14`

- [ ] **Step 1: Write the failing tests**

```java
@Test void cumulativeRate() {   // 10 → 20 over 2 s = 5/s
    assertEquals(List.of(new Reading(3000, 5.0, 0)),
            rates(List.of(new Reading(1000, 10, 0), new Reading(3000, 20, 0)), CUMULATIVE));
}
@Test void cumulativeRateSkipsResets() {  // new start-time or decreasing value → no reading for that interval
    List<Reading> r = rates(List.of(new Reading(1000, 10, 0), new Reading(2000, 2, 1500), new Reading(3000, 4, 1500)),
            CUMULATIVE);
    assertEquals(List.of(new Reading(3000, 2.0, 1500)), r);
}
@Test void deltaRateUsesStartTime() {  // 6 events between 1000 and 4000 → 2/s
    assertEquals(List.of(new Reading(4000, 2.0, 1000)), rates(List.of(new Reading(4000, 6, 1000)), DELTA));
}
@Test void singleReadingHasNoRate() { assertEquals(List.of(), rates(List.of(new Reading(1000, 10, 0)), CUMULATIVE)); }
@Test void cumulativeMean() {  // Δtotal 3 s / Δcount 2 = 1.5 s
    assertEquals(List.of(new Reading(2000, 1.5, 0)), means(
            List.of(new Reading(1000, 4, 0), new Reading(2000, 6, 0)),
            List.of(new Reading(1000, 10, 0), new Reading(2000, 13, 0)), CUMULATIVE));
}
@Test void meanSkipsIntervalsWithoutEvents() { /* Δcount 0 → no reading */ }
@Test void mergeIgnoresIncompatibleLayouts() { /* same bounds summed, different bounds dropped */ }
@Test void fitTrimsAndGroups() { /* 30 buckets with zero ends → ≤ 14 bars, first lower/last upper preserved */ }
```

- [ ] **Step 2: Run to fail** — `mvn test -pl model -Dtest=MetricMathTest` → FAIL.
- [ ] **Step 3: Implement.** Cumulative interval valid only if same `startTime`, later `time`, and value not
  decreasing. Delta rate needs `startTime >= 0 && time > startTime`. Durations in seconds (`/ 1000.0`).
- [ ] **Step 4: Run to pass** → PASS.
- [ ] **Step 5: Commit** — `feat: add rate, mean and histogram math for observability`

---

### Task 4: Chart classification, lines and filter (op/console, plain Java)

**Files:**
- Create: `op/console/src/main/java/org/jboss/hal/op/observability/ChartKind.java`
- Create: `op/console/src/main/java/org/jboss/hal/op/observability/Line.java`
- Create: `op/console/src/main/java/org/jboss/hal/op/observability/MeterLines.java`
- Create: `op/console/src/main/java/org/jboss/hal/op/observability/ObservabilityFilter.java`
- Test: `op/console/src/test/java/org/jboss/hal/op/observability/ChartKindTest.java`
- Test: `op/console/src/test/java/org/jboss/hal/op/observability/MeterLinesTest.java`
- Test: `op/console/src/test/java/org/jboss/hal/op/observability/ObservabilityFilterTest.java`
- Test helper: reuse sample building — copy the needed part of `Samples` into
  `op/console/src/test/java/org/jboss/hal/op/observability/TestSamples.java` (test sources aren't shared across
  modules).

**Interfaces:**
- Consumes: Tasks 1–3.
- Produces:
  - `enum ChartKind { GAUGE, COUNTER, DISTRIBUTION, HISTOGRAM; static ChartKind of(Meter meter) }` —
    HISTOGRAM if any series' `latestBuckets()` has a non-null bound; else COUNTER for `COUNTER`; DISTRIBUTION for
    `TIMER`/`DISTRIBUTION_SUMMARY`; else GAUGE.
  - `record Line(String label, List<Reading> readings, boolean dashed, boolean step)`
  - `final class MeterLines`:
    `static List<Line> sparkline(Meter meter)` — one line per series: gauge `value` (or `active`), counter rate of
    `count`/`value`, distribution mean (`count` + `sum`/`total`);
    `static List<Line> detail(Meter meter)` — sparkline lines plus, for distributions, a dashed `max` line and one
    line per percentile rank (label `p50`, `p99`, …), prefixed with the series label when there is more than one
    series; `step` true for gauges with `discrete()` or statistic `active`;
    `static boolean ratio(Meter meter)` — name in `RATIOS` = `system.cpu.usage`, `process.cpu.usage`,
    `jvm.gc.overhead`, `jvm.memory.usage.after.gc`;
    `static MetricUnit displayUnit(Meter meter)` — `MetricUnit.ratio()` for ratios, else `meter.unit()`.
  - `record ObservabilityFilter(String deployment, MetricSource source, String text)` — `""` deployment = Server,
    `UNDEFINED` source = All; `static ObservabilityFilter of(Map<String, String> query)` (keys `deployment`,
    `source`, `filter`), `Map<String, String> toQuery()` (omits defaults), `boolean matches(Meter meter)`
    (case-insensitive substring of the name), `ObservabilityFilter withDeployment(String)`,
    `withSource(MetricSource)`, `withText(String)`, `static ObservabilityFilter DEFAULT`.

- [ ] **Step 1: Write the failing tests**

```java
// ChartKindTest
@Test void classifiesByTypeAndBuckets() {
    assertEquals(GAUGE, ChartKind.of(meter(sample("jvm.threads.live", "micrometer", "GAUGE", "value", 1, 5))));
    assertEquals(COUNTER, ChartKind.of(meter(sample("jvm.gc.memory.allocated", "micrometer", "COUNTER", "count", 1, 5))));
    assertEquals(DISTRIBUTION, ChartKind.of(meter(sample("jvm.gc.pause", "micrometer", "TIMER", "count", 1, 5))));
    assertEquals(HISTOGRAM, ChartKind.of(meter(sample("jvm.gc.duration", "opentelemetry", "DISTRIBUTION_SUMMARY",
            "count", 1, 31).withBuckets(new double[]{0.01}, new long[]{29, 2}))));
}
// MeterLinesTest
@Test void linesAreSortedByLabel() { /* series "id: b", "id: a" → labels [id: a, id: b] */ }
@Test void counterSparklineIsRate() { /* cumulative 10→20 over 2 s → one reading 5.0 */ }
@Test void distributionDetailHasMeanAndDashedMax() { /* TIMER count/total/max → [mean (solid), max (dashed)] */ }
@Test void ratioMetersUseRatioUnit() { assertEquals(RATIO, MeterLines.displayUnit(meter(cpuUsage)).category()); }
// ObservabilityFilterTest
@Test void roundTripsQuery() {
    ObservabilityFilter f = new ObservabilityFilter("foo.war", MetricSource.MICROMETER, "jvm.mem");
    assertEquals(f, ObservabilityFilter.of(f.toQuery()));
    assertEquals(Map.of(), ObservabilityFilter.DEFAULT.toQuery());
}
@Test void unknownSourceFallsBackToAll() {
    assertEquals(MetricSource.UNDEFINED, ObservabilityFilter.of(Map.of("source", "bogus")).source());
}
@Test void matchesNameCaseInsensitively() { /* "JVM.Mem" matches jvm.memory.used */ }
```

- [ ] **Step 2: Run to fail** — `mvn test -P op -pl op/console -Dtest='ChartKindTest,MeterLinesTest,ObservabilityFilterTest'`
- [ ] **Step 3: Implement** the types above (no browser APIs: these classes must run on the JVM).
- [ ] **Step 4: Run to pass** → PASS.
- [ ] **Step 5: Commit** — `feat: classify observability meters and build chart lines`

---

### Task 5: Navigation item, client, page shell with states, card gallery

**Files:**
- Modify: `resources/src/main/java/org/jboss/hal/resources/Identifiers.java` — `NAV_OBSERVABILITY = "/observability"`
- Modify: `resources/src/main/java/org/jboss/hal/resources/OuiaIds.java` — `NAV_OBSERVABILITY =
  "hal-op-nav-observability"`, `PAGE_OBSERVABILITY = "hal-op-page-observability"`
- Modify: `op/console/src/main/java/org/jboss/hal/op/ConsoleMessages.java` — `@Message("Observability") String
  navObservability()`
- Create: `op/console/src/main/java/org/jboss/hal/op/observability/ObservabilityNavigationItem.java`
- Create: `op/console/src/main/java/org/jboss/hal/op/observability/ObservabilityMessages.java`
- Create: `op/console/src/main/java/org/jboss/hal/op/observability/TelemetryClient.java`
- Create: `op/console/src/main/java/org/jboss/hal/op/observability/ValueFormat.java`
- Create: `op/console/src/main/java/org/jboss/hal/op/observability/MeterCard.java`
- Create: `op/console/src/main/java/org/jboss/hal/op/observability/MeterGallery.java`
- Create: `op/console/src/main/java/org/jboss/hal/op/observability/TelemetryPoller.java`
- Create: `op/console/src/main/java/org/jboss/hal/op/observability/ObservabilityPage.java`
- Test: `op/console/src/test/java/org/jboss/hal/op/observability/ObservabilityMessagesTest.java`

**Interfaces:**
- Consumes: Tasks 1–4; `NavigationItemProvider`, `NavigationOrder`, `NavigationConditions.subsystem(String)`,
  `Environment.standalone()`, `MetadataRepository.lookup(AddressTemplate)`, `Metadata.securityContext()
  .executable(String)`, `Dispatcher.execute(Operation, boolean)`, `org.jboss.hal.ui.Format.humanReadableBytes`.
- Produces:
  - `ObservabilityNavigationItem implements NavigationItemProvider` (`@ApplicationScoped`): path
    `Identifiers.NAV_OBSERVABILITY`, label `consoleMsg().navObservability()`, order `NavigationOrder.RUNTIME + 50`,
    ouia `OuiaIds.NAV_OBSERVABILITY`, `available()` = `environment.standalone() ? conditions.subsystem(
    "local-observability") : Promise.resolve(false)`.
  - `TelemetryClient` (`@ApplicationScoped`): `Promise<Boolean> permitted()` (metadata of
    `/subsystem=local-observability`, `executable("read-telemetry")`), `Promise<List<String>> deployments()`
    (sorted `read-children-names(child-type=deployment)`), `Promise<List<Meter>> metrics(ObservabilityFilter)`
    (`signal=metrics`, `limit=8192`, optional `deployment`, optional `source`; wraps samples, `Meters.of`).
  - `ValueFormat`: `static String format(double value, MetricUnit unit)`, `static String rate(double perSecond,
    MetricUnit unit)` (appends `/s`; unitless → "events/s" via messages).
  - `MeterCard` (`IsElement<HTMLElement>`): `MeterCard(Meter, Consumer<String> onOpen)`, `void update(Meter)`,
    `String key()`. Compact PF `Card`; title = meter name, PF `Label` = source; large value = latest of the single
    sparkline line via `ValueFormat`, or `observabilityMsg().series(n)` if `n > 1`; body = PFJ sparkline
    (`chartGroup()` with one `chartLine()` per `Line`, `themeColor(multiUnordered)`, `padding(padding(4))`, no axes,
    `chartContainer(voronoi)` tooltip); histograms render a `chartBar()` of `MetricMath.fit(MetricMath.merge(...),
    MAX_BARS)`. `update` sets data on existing `ChartLine`s; if the set of line labels changed, rebuild the group.
  - `MeterGallery` (`IsElement<HTMLElement>`): PF `Gallery` (gutter); `void update(List<Meter>, ObservabilityFilter)`
    adds/updates/removes cards by `key()`, keeps name order, hides non-matching; `boolean isEmpty()`.
  - `TelemetryPoller`: `start(Runnable tick)`, `stop()`, `setLive(boolean)`; every 5000 ms runs `tick` unless not
    live, `document.hidden`, or a request is in flight (`markBusy()`/`markIdle()`).
  - `ObservabilityPage` (`@Route(Identifiers.NAV_OBSERVABILITY)`, `@Dependent`, `implements Page`): states per the
    spec's table (unavailable / no permission `EmptyState`, inline `Alert` on poll failure keeping data, loading
    state on first load, PF no-results). Stale replies dropped via a request counter. Uses
    `ObservabilityFilter.DEFAULT` until Task 6 adds the toolbar.
  - `ObservabilityMessages` (`@MessageBundle(namespace = "hal")`, accessor `observabilityMsg()`): start from the
    experiment's bundle (`git show 3bdf4742:op/console/src/main/java/org/jboss/hal/op/observability/ObservabilityMessages.java`),
    keep only keys used; add `series(int)` ("{0, plural, one {# series} other {# series}}") and state texts.

- [ ] **Step 1: Write the failing messages test** — `series(1)` = "1 series", `series(6)` = "6 series", and one
  assertion per parameterised message you keep.
- [ ] **Step 2: Run to fail** — `mvn test -P op -pl op/console -Dtest=ObservabilityMessagesTest` → FAIL.
- [ ] **Step 3: Implement** the files above.
- [ ] **Step 4: Run to pass** → PASS; then `mvn test -P op -pl op/console` → all PASS.
- [ ] **Step 5: Manual check in dev mode** (cazador server per spec "Test server and test data"; J2CL watch + Vite,
  `http://localhost:1234/observability?connect=http://localhost:9990`):
  nav item appears between Runtime and Tasks; ~75 cards with sparklines that update every 5 s without flicker;
  switching browser tabs pauses polling (Network panel); stopping the server shows the inline alert and keeps the
  cards; a domain-mode or subsystem-less server shows no nav item and the unavailable empty state on direct URL.
  Verify the RBAC pre-check: with RBAC enabled and a `Monitor` user, `executable("read-telemetry")` is false and the
  no-permission empty state shows (if metadata doesn't reflect the `telemetry` constraint, stop and report).
- [ ] **Step 6: Commit** — `feat: add observability page with live meter cards`

---

### Task 6: Toolbar, scope and URL state

**Files:**
- Create: `op/console/src/main/java/org/jboss/hal/op/observability/ObservabilityToolbar.java`
- Modify: `op/console/src/main/java/org/jboss/hal/op/observability/ObservabilityPage.java`

**Interfaces:**
- Consumes: `ObservabilityFilter`, `TelemetryClient.deployments()`, `TelemetryPoller.setLive(boolean)`.
- Produces: `ObservabilityToolbar(ObservabilityFilter initial, Consumer<ObservabilityFilter> onFilter,
  Consumer<Boolean> onLive, Runnable onRefresh)`, `void deployments(List<String> names)`,
  `void filter(ObservabilityFilter)`. PF `Toolbar`: `Select` scope (Server + deployments), `Select` source (All /
  OpenTelemetry / Micrometer), `SearchInput` name filter, `Switch` live (on), refresh `Button`.

- [ ] **Step 1: Implement the toolbar** and wire it into the page: on start read `new URLSearchParams(location.search)`
  into a map → `ObservabilityFilter.of`; on change `history.replaceState` with `toQuery()` (live is not in the URL).
  Scope/source change clears the gallery and refetches immediately; text change only re-filters. If the URL's
  deployment isn't in `deployments()`, fall back to Server and rewrite the URL. No-results state gets a
  "Clear all filters" link that resets to `ObservabilityFilter.DEFAULT` (keeping the scope).
- [ ] **Step 2: Manual check:** each filter works; reload keeps scope/source/filter; a URL with
  `?deployment=gone.war&source=bogus` lands on Server / All sources; turning live off stops requests; refresh
  fetches once.
- [ ] **Step 3: Commit** — `feat: add observability toolbar with URL-persistent filters`

---

### Task 7: Detail modal

**Files:**
- Create: `op/console/src/main/java/org/jboss/hal/op/observability/DetailChart.java`
- Create: `op/console/src/main/java/org/jboss/hal/op/observability/MeterModal.java`
- Modify: `op/console/src/main/java/org/jboss/hal/op/observability/ObservabilityPage.java`

**Interfaces:**
- Consumes: `MeterLines.detail(Meter)`, `MeterLines.displayUnit(Meter)`, `ValueFormat`, `MetricMath`,
  `Series.samples()`.
- Produces: `DetailChart(Meter)` with `void update(Meter)` — PFJ `chart()` with a time `chartAxis()` (`tickFormat`
  local `HH:mm:ss`), dependent `chartAxis()` with `ValueFormat` ticks, `chartGroup()` of `chartLine()`s
  (`interpolation(step)` when `Line.step()`, `strokeDasharray("3,3")` when `Line.dashed()`), `legendData` below
  when more than one line, `chartContainer(voronoiCursor)` with `legendTooltip`; histograms: `chartBar()` with
  range labels plus the latest percentiles as text. `MeterModal(Meter)` with `void update(Meter)`, `void open()`,
  `String key()`: PF `Modal` (title = meter name, source shown), PF `Tabs` *Chart* (live via `update`) and *Data*
  (PF `Table`: time, statistic, value, labels; newest first; built when the tab is selected, not updated live).

- [ ] **Step 1: Implement** and wire: card click opens the modal; the page forwards each poll's matching meter to the
  open modal's `update`; if the meter disappears, keep the last data.
- [ ] **Step 2: Manual check:** gauge with several series (legend + tooltip), counter (rate/s), timer (mean + dashed
  max), histogram (bars), ratio (%); chart keeps moving while open; Data tab doesn't jump; Escape and backdrop close
  the modal and focus returns to the card.
- [ ] **Step 3: Commit** — `feat: add observability meter detail modal`

---

### Task 8: Docs, glossary, changelog, final checks

**Files:**
- Modify: `GLOSSARY.md` — entries: Observability, Signal, Meter, Series, Statistic
- Modify: `CHANGELOG.md` — one "Added" entry under the existing `[Unreleased]` heading (don't touch the heading)
- Modify: `docs/superpowers/specs/2026-12-29-observability-page-design.md` — replace the fixture "builder's call"
  with: tests build samples via the `Samples` helper (`ModelNode.fromBase64` needs the browser's `atob`)

- [ ] **Step 1: Write the entries.**
- [ ] **Step 2: Run** `./format.sh`, then `./check.sh` → no violations; `mvn verify -P op` → BUILD SUCCESS.
- [ ] **Step 3: Commit** — `docs: add observability glossary and changelog entries`
