# Observability Traces Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or
> superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** A *Traces* tab on the halOP Observability page: a live, newest-first list of the recent traces of one
deployment, and a resizable drawer per trace with a tree-table waterfall and span details (issue #569).

**Architecture:** `model` (`org.jboss.hal.model.observability`) wraps `read-telemetry(signal=traces)` samples as `Span`
and groups them into immutable `Trace`s (tree, root, completeness, clamped layout) via `Traces.of`. `op/console`
(`org.jboss.hal.op.observability`) adds the traces call to `TelemetryClient`, a `view` to `ObservabilityFilter`, PF
`Tabs` on `ObservabilityPage`, and a `TracesView` (list + drawer + waterfall) built from PFJ 0.19 `Table` (tree mode)
and `Drawer`.

**Tech Stack:** Java 21 → J2CL, Crysknife CDI, Elemento (i18n), PatternFly Java 0.19, HAL DMR, JUnit 5.

**Spec:** `docs/superpowers/specs/2026-12-30-observability-traces-design.md` (data contract, decisions, layout
sketches, states table). The metrics spec `2026-12-29-observability-page-design.md` and its code are the pattern to
follow.

## Global Constraints

- Apache 2.0 license header on every new file (copy from an existing one), 4-space indent, max line length 128, LF;
  `./format.sh` then `./check.sh` before the final commit.
- Standalone only, per deployment only. No error filter, no sort by duration, no trace in the URL.
- Span field names (`name`, `timestamp`, `duration`, `status`, `trace-id`, `span-id`, `parent-span-id`, `attributes`)
  appear **only** in `Span`; request parameters only in `TelemetryClient`.
- PF/PFJ components only (`Tabs`, `Table` with `TableType.treeTable`, `Drawer`/`DrawerPanel.resizable()`,
  `DescriptionList`, `EmptyState`, `Label`, `Alert`). The only custom markup is the positioned timing bar `div` and
  the time scale in the waterfall.
- UI text in `ObservabilityMessages` (`@MessageBundle(namespace = "hal")`). Span names, attribute names/values are
  data and are never translated.
- Traces request: `read-telemetry(signal=traces, deployment=<name>, limit=1000)`; never sent under *Server* scope.
- Polling: 5000 ms via `TelemetryPoller`, only for the visible tab; no overlapping requests; stale replies dropped.
- No `console.log`/debug output. Maven runs outside the sandbox. `-Dquickly` only for compile checks, never with tests.
- Commits: conventional commits on branch `feat/569-observability-traces`.

## Review Focus

1. **Span without parent in the data but alone at the top** (request from another deployment, propagated
   `traceparent`): the trace is complete, that span is the root, no "incomplete" label →
   `TracesTest.singleTopLevelSpanWithMissingParentIsRoot`.
2. **Sub-millisecond children with whole-ms starts** (the quickstart's `/explicit-trace`): bars stay inside their
   parent, no fraction < 0 or > 1, no division by zero for a 0 ms trace →
   `TracesTest.childIsClampedIntoParent`, `TracesTest.zeroDurationTraceHasFiniteLayout`.
3. **Malformed span** (missing `duration`, unknown `status`, missing `trace-id`): no exception; status `UNDEFINED`,
   duration 0, spans without trace ID are skipped → `SpanTest.missingFieldsHaveDefaults`,
   `TracesTest.skipsSpansWithoutTraceId`.
4. **Hand-edited URL** `?view=bogus` or `?view=traces&deployment=<undeployed>`: falls back to *Metrics* / *Server*
   (then the *Server* empty state on Traces) → `ObservabilityFilterTest.unknownViewFallsBackToMetrics` plus the
   existing deployment fallback in `ObservabilityPage.start`.
5. **Open trace leaves the 15-minute window / scope changes while the drawer is open**: the drawer keeps its snapshot
   until closed; scope change or tab switch closes it → manual check in Task 6.

---

### Task 1: `Span` wrapper

**Files:**
- Create: `model/src/main/java/org/jboss/hal/model/observability/SpanStatus.java`
- Create: `model/src/main/java/org/jboss/hal/model/observability/Span.java`
- Create: `model/src/test/java/org/jboss/hal/model/observability/Spans.java` (test helper)
- Test: `model/src/test/java/org/jboss/hal/model/observability/SpanTest.java`

**Interfaces:**
- Produces:
  - `public enum SpanStatus { UNSET, OK, ERROR, UNDEFINED }`
  - `public class Span extends ModelNode` with `public Span(ModelNode node)`, `String name()`, `long timestamp()`
    (epoch ms, 0 if undefined), `double duration()` (ms, 0 if undefined or not finite), `double end()`
    (`timestamp() + duration()`), `SpanStatus status()` (`ModelNodeHelper.asEnumValue`, `UNDEFINED` fallback),
    `String traceId()`, `String spanId()`, `String parentSpanId()` (all `""` if undefined), `boolean hasParent()`,
    `Map<String, String> attributes()` (sorted, unmodifiable, empty if undefined — same as `MetricSample`).
  - Test helper `Spans.span(String traceId, String spanId, String parentSpanId, String name, long timestamp,
    double duration, String status, String... attributeKeyValues)` → `Span`; `parentSpanId` `null` → field absent.

- [ ] **Step 1: Write `SpanTest`**: `readsAllFields` (all getters for a full span incl. two attributes sorted by key,
  `end()` = `timestamp + duration`), `rootHasNoParent` (`parentSpanId()` `""`, `hasParent()` false),
  `missingFieldsHaveDefaults` (empty `ModelNode`: `""`, `0`, `0.0`, `UNDEFINED`, empty map),
  `unknownStatusIsUndefined` (`"BOGUS"` → `UNDEFINED`).
- [ ] **Step 2: Run** `mvn test -pl model -Dtest=SpanTest` → FAIL (classes missing).
- [ ] **Step 3: Implement** `SpanStatus`, `Span`, `Spans` as in Interfaces (copy `MetricSample`'s `text()` and
  `attributes()` pattern; field-name constants private in `Span`).
- [ ] **Step 4: Run** `mvn test -pl model -Dtest=SpanTest` → PASS.
- [ ] **Step 5: Commit** `feat: add span wrapper for trace samples`

### Task 2: `Trace` and `Traces.of`

**Files:**
- Create: `model/src/main/java/org/jboss/hal/model/observability/Trace.java`
- Create: `model/src/main/java/org/jboss/hal/model/observability/Traces.java`
- Test: `model/src/test/java/org/jboss/hal/model/observability/TracesTest.java`

**Interfaces:**
- Consumes: `Span`, `SpanStatus`, `Spans.span(...)` (Task 1).
- Produces:
  - `public final class Traces { public static List<Trace> of(List<Span> spans) }` — grouped by `traceId()`, spans
    with empty trace ID skipped, result **newest first** by `start()` (tie: trace ID ascending), unmodifiable.
  - `public final class Trace` (immutable, built only by `Traces`):
    `String traceId()`, `Span root()`, `List<Span> topLevel()`, `List<Span> children(Span span)` (empty list for
    leaves), `int depth(Span span)` (0 for top level), `List<Span> spans()` (depth-first, children by start, tie by
    span ID), `String name()` (= `root().name()`), `long start()` (earliest `timestamp()`), `double duration()`,
    `int spanCount()`, `boolean hasError()`, `boolean complete()`, `double offset(Span span)` and
    `double width(Span span)` (layout fractions in `[0, 1]` of the trace).

Rules (from the spec):
- **Top level** = spans without parent or whose `parentSpanId()` is not in the trace. `complete()` ⇔ exactly one
  top-level span. `root()` = the only top-level span, else the earliest top-level span.
- `duration()` = `max(latest end − start(), root().duration())`.
- **Layout** (`offset`/`width`): walk the tree with clamped intervals: a child's start is clamped into its parent's
  clamped `[start, end]`, its end to the parent's clamped end (and never before its own clamped start). Layout total
  = `max(duration(), MIN_LAYOUT_MS)` with `private static final double MIN_LAYOUT_MS = 1.0`;
  `offset = (clampedStart − start()) / total`, `width = (clampedEnd − clampedStart) / total`.

- [ ] **Step 1: Write `TracesTest`**:
  - `emptyReplyYieldsNoTraces` — `Traces.of(List.of())` is empty.
  - `groupsByTraceIdNewestFirst` — spans of traces `a` (start 1000) and `b` (start 2000) interleaved → `[b, a]`.
  - `buildsTreeOrderedByStart` — root `r`, children `c2` (start +5) and `c1` (start +1), grandchild `g` under `c1`:
    `spans()` = `[r, c1, g, c2]`, `depth(g)` = 2, `children(r)` = `[c1, c2]`, `spanCount()` = 4, `complete()`.
  - `singleTopLevelSpanWithMissingParentIsRoot` — top span has `parentSpanId` `"remote"` not in data → `complete()`,
    `root()` is that span.
  - `severalTopLevelSpansAreIncomplete` — two spans whose parents are missing → `!complete()`, `root()` = earlier one,
    `name()` = its name.
  - `durationSpansEarliestStartToLatestEnd` — root 1000/10 ms, child 1008/5 ms → `duration()` = 13.0.
  - `hasErrorIfAnySpanFailed` — one child `ERROR` → `hasError()`; all `OK`/`UNSET` → false.
  - `childIsClampedIntoParent` — root start 1000 duration 0.4, child start 1000 duration 0.3 and a second child start
    1001 (after the rounded parent end) duration 0.2: every `offset ≥ 0`, `offset + width ≤ 1 + 1e-9`, second
    child's `offset + width` ≤ root's.
  - `zeroDurationTraceHasFiniteLayout` — single span duration 0 → `offset` 0, `width` 0, both finite.
  - `skipsSpansWithoutTraceId` — span with empty trace ID is ignored.
- [ ] **Step 2: Run** `mvn test -pl model -Dtest=TracesTest` → FAIL.
- [ ] **Step 3: Implement** `Trace` and `Traces` per Interfaces and Rules (children map keyed by span ID, computed
  once in the constructor; layout intervals precomputed in the same walk).
- [ ] **Step 4: Run** `mvn test -pl model` → all PASS.
- [ ] **Step 5: Commit** `feat: group spans into traces with tree and clamped layout`

### Task 3: View in the filter and the traces call

**Files:**
- Create: `op/console/src/main/java/org/jboss/hal/op/observability/ObservabilityView.java`
- Modify: `op/console/src/main/java/org/jboss/hal/op/observability/ObservabilityFilter.java`
- Modify: `op/console/src/main/java/org/jboss/hal/op/observability/TelemetryClient.java`
- Create: `op/console/src/test/java/org/jboss/hal/op/observability/TestSpans.java` (like `TestSamples`)
- Test: `op/console/src/test/java/org/jboss/hal/op/observability/ObservabilityFilterTest.java`

**Interfaces:**
- Consumes: `Span`, `Trace`, `Traces.of` (Tasks 1–2).
- Produces:
  - `enum ObservabilityView { METRICS("metrics"), TRACES("traces"); static ObservabilityView of(String id)`
    (unknown/null → `METRICS`)`; String id() }`.
  - `record ObservabilityFilter(String deployment, MetricSource source, String text, ObservabilityView view)`;
    `DEFAULT` with `METRICS`; query parameter `view` (omitted for `METRICS`) added to `PARAMETERS`;
    `boolean matches(Trace trace)` (case-insensitive substring on `trace.name()`);
    `ObservabilityFilter withView(ObservabilityView view)` — **clears `text`**.
  - `TelemetryClient.traces(ObservabilityFilter filter)` → `Promise<List<Trace>>`:
    `read-telemetry(signal=traces, deployment=filter.deployment(), limit=MAX_SPANS)` with
    `private static final int MAX_SPANS = 1000`, samples mapped to `Span`, `Traces.of(...)`. Caller guarantees a
    non-empty deployment.

- [ ] **Step 1: Extend `ObservabilityFilterTest`**: update existing constructors to the 4-arg form;
  `roundTripsQuery` also with `TRACES` (`"view" → "traces"`); `unknownViewFallsBackToMetrics` (`view=bogus`);
  `withViewClearsText` (`withText("jvm").withView(TRACES).text()` is `""`, deployment kept);
  `matchesTraceNameCaseInsensitively` (trace named `GET /orders` matches `"get /ORD"`, not `"health"`) using
  `TestSpans`.
- [ ] **Step 2: Run** `mvn test -P op -pl op/console -Dtest=ObservabilityFilterTest` → FAIL.
- [ ] **Step 3: Implement** `ObservabilityView`, the filter changes, `TelemetryClient.traces`; fix all
  `new ObservabilityFilter(...)` call sites (`ObservabilityPage`, `ObservabilityToolbar`).
- [ ] **Step 4: Run** `mvn test -P op -pl op/console` → all PASS.
- [ ] **Step 5: Commit** `feat: add view to observability filter and traces client call`

### Task 4: Messages

**Files:**
- Modify: `op/console/src/main/java/org/jboss/hal/op/observability/ObservabilityMessages.java`
- Test: `op/console/src/test/java/org/jboss/hal/op/observability/ObservabilityMessagesTest.java`

**Interfaces:**
- Produces (exact English texts):
  `metrics()` "Metrics", `traces()` "Traces", `trace()` "Trace", `started()` "Started", `duration()` "Duration",
  `spans()` "Spans", `status()` "Status", `statusOk()` "OK", `statusError()` "Error", `incomplete()` "Incomplete",
  `incompleteDescription()` "Some spans of this trace are missing, e.g. cut off by the limit or the 15-minute
  window.", `span()` "Span", `spanId()` "Span ID", `parentSpanId()` "Parent span ID", `traceId()` "Trace ID",
  `attributes()` "Attributes", `spanCount(int count)` "{count, plural, one {# span} other {# spans}}",
  `filterTraces()` "Filter by trace name", `tracesNeedDeployment()` "Traces come from deployments",
  `tracesNeedDeploymentBody()` "Select a deployment in the scope selector to see its recent traces.",
  `noTraces()` "No traces", `noTracesBody()` "The deployment has no traces from the last 15 minutes. It needs
  OpenTelemetry enabled and has to receive requests.", `tracesPollFailed()` "Reading traces failed. The last traces
  are shown." Skip any key that already exists with the same text (reuse it).
- [ ] **Step 1: Add tests** `spanCount` ("1 span", "14 spans") and `tracesPollFailed`.
- [ ] **Step 2: Run** `mvn test -P op -pl op/console -Dtest=ObservabilityMessagesTest` → FAIL.
- [ ] **Step 3: Add the methods** to the bundle.
- [ ] **Step 4: Run** the same command → PASS (the build-time validation of the processor also passes).
- [ ] **Step 5: Commit** `feat: add trace messages`

### Task 5: `TraceWaterfall`

**Files:**
- Create: `op/console/src/main/java/org/jboss/hal/op/observability/TraceWaterfall.java`
- Create: `op/console/src/web/observability.css` (the metrics page has no custom CSS yet)
- Modify: `op/console/src/web/main.js` (add `import "./observability.css";` in alphabetical order after
  `./model-catalog.css`)

**Interfaces:**
- Consumes: `Trace` (`spans()`, `depth`, `children`, `offset`, `width`, `duration`), `Span`, `ValueFormat` for
  durations, messages (Task 4).
- Produces: `final class TraceWaterfall implements IsElement<HTMLElement>` with
  `TraceWaterfall(Trace trace)` (snapshot, never updated) — renders a PFJ `Table` of `TableType.treeTable` with
  columns *Span* and a timing column whose header is the time scale (0 … `trace.duration()`, a few unit-formatted
  ticks), one row per span (`aria-level` = depth + 1, expandable if it has children, all expanded), the bar as a
  `div` with `left: offset*100%`, `width: max(width*100%, 2px)`, danger colour token for `ERROR`, brand token
  otherwise, the span duration as text next to the bar; below the table a PF `DescriptionList` for the selected span
  (name, span ID, parent span ID if any, status, start, duration, then one entry per attribute). Clicking a row
  selects it; `trace.root()` is selected initially.
- [ ] **Step 1: Implement** `TraceWaterfall` and its CSS (bar track, bar, scale ticks; PF tokens only).
- [ ] **Step 2: Compile** `mvn install -pl model -Dquickly && mvn compile -P op -pl op/console -Dquickly` →
  BUILD SUCCESS.
- [ ] **Step 3: Commit** `feat: add trace waterfall`

### Task 6: `TracesView` (list, drawer, polling, states)

**Files:**
- Create: `op/console/src/main/java/org/jboss/hal/op/observability/TracesView.java`
- Create: `op/console/src/main/java/org/jboss/hal/op/observability/TraceList.java`

**Interfaces:**
- Consumes: `TelemetryClient.traces`, `TelemetryPoller`, `ObservabilityFilter.matches(Trace)`, `TraceWaterfall`,
  messages.
- Produces:
  - `final class TraceList implements IsElement<HTMLElement>`: `TraceList(Consumer<Trace> onSelect)`,
    `void update(List<Trace> traces, ObservabilityFilter filter)` (re-renders rows newest first, keeps the selected
    trace ID highlighted), `void compact(boolean compact)` (hide *Duration* and *Spans* while the drawer is open),
    `void select(String traceId)` (empty clears), `boolean hasTraces()`, `boolean isEmpty()` (no match for the filter).
    Columns: trace name (+ `Label` "Incomplete" with tooltip `incompleteDescription()` if `!complete()`),
    started (local time), duration, spans, status (danger icon + "Error" / "OK"). Row click → `onSelect`.
  - `final class TracesView implements IsElement<HTMLElement>`: `TracesView(TelemetryClient client)`,
    `void start(ObservabilityFilter filter)` (refresh now + poll), `void stop()`, `void filter(ObservabilityFilter
    filter)` (deployment change → close drawer, clear, reload; text change → re-filter only), `void live(boolean)`,
    `void refresh()`. Layout: PF `Drawer` whose content is the list and whose `DrawerPanel` is `resizable()`,
    `defaultSize("66%")`, head with trace name, deployment, start, duration, `spanCount`, close button; body
    `new TraceWaterfall(trace)`. Opening sets `list.compact(true)`; closing or clicking the selected row again closes.
    The drawer keeps its trace when the trace disappears from later polls.
  - States per the spec's table: *Server* scope → `EmptyState` `tracesNeedDeployment` (no request); no traces →
    `noTraces`; no match → PF no-results `EmptyState` with "Clear all filters" (callback passed in by the page);
    first load → same loading state as metrics; poll failure after data → inline `Alert` `tracesPollFailed()`,
    keep data, keep polling; before data → the load-failed state used by metrics.
  - Polling copies `ObservabilityPage.refresh`: request token, `poller.busy`, drop stale replies.
- [ ] **Step 1: Implement** `TraceList` and `TracesView`.
- [ ] **Step 2: Compile** as in Task 5 → BUILD SUCCESS.
- [ ] **Step 3: Commit** `feat: add trace list and drawer`

### Task 7: Tabs on the page

**Files:**
- Modify: `op/console/src/main/java/org/jboss/hal/op/observability/ObservabilityPage.java`
- Modify: `op/console/src/main/java/org/jboss/hal/op/observability/ObservabilityToolbar.java`

**Interfaces:**
- Consumes: `ObservabilityView`, `ObservabilityFilter.withView`, `TracesView` (Tasks 3, 6).
- Produces: page layout header → toolbar → PF `Tabs` (*Metrics* | *Traces*, selected from `filter.view()`) with the
  existing metrics content in the first tab and `TracesView` in the second. `ObservabilityToolbar.filter(...)` hides
  the *Source* select and switches the search placeholder to `filterTraces()` when `view == TRACES`.
- Behaviour:
  - Tab select → `filter = filter.withView(v)`, update toolbar, `writeUrl()`, stop the other tab's polling, start the
    selected one (immediate refresh). The metrics poller and refresh logic only run while *Metrics* is visible.
  - Scope change applies to the visible tab; the hidden tab reloads when it becomes visible.
  - Live switch and refresh button go to the visible tab.
  - `detach` stops both.
- [ ] **Step 1: Implement** the tabs and toolbar changes; keep `ObservabilityPage` under ~400 lines (move metrics
  wiring into a `MetricsView` only if it grows past that).
- [ ] **Step 2: Run** `mvn test -P op -pl op/console` → all PASS; compile as in Task 5 → BUILD SUCCESS.
- [ ] **Step 3: Manual check** (dev mode: `mvn compile j2cl:watch -P op` + `cd op/console && pnpm run watch`, local
  cazador server on 9990). Build and deploy the quickstart:
  `cd /Users/hpehl/dev/wildfly/quickstart/opentelemetry-tracing && mvn package -DskipTests` and deploy
  `target/opentelemetry-tracing.war` (ask the user for the management login); send requests with
  `for i in $(seq 20); do curl -s localhost:8080/opentelemetry-tracing/implicit-trace localhost:8080/opentelemetry-tracing/explicit-trace >/dev/null; done`.
  Verify: *Server* → empty state; deployment → traces newest first, new ones appear live; `/explicit-trace` shows 3
  nested spans with bars inside their parents; span details switch on click; drawer resizes; list compacts; scope
  change and tab switch close the drawer; open trace stays after it would leave the list; `?view=traces` in the URL,
  reload restores the tab; filter text cleared on tab switch; `?view=bogus` → Metrics. Screenshot for the PR.
- [ ] **Step 4: Commit** `feat: add metrics and traces tabs to the observability page`

### Task 8: Docs and wrap-up

**Files:**
- Modify: `GLOSSARY.md` (section *Observability*: drop "Only metrics for now; traces follow."; add entries *Trace*,
  *Span*, *Waterfall* after the existing observability entries)
- Modify: `CHANGELOG.md` (one `### Added` entry under `[Unreleased]`, never touch the heading:
  "Add a Traces tab to the Observability page: a live list of a deployment's recent traces and a drawer with a
  waterfall and span details ([#569](https://github.com/hal/foundation/issues/569))")

- [ ] **Step 1: Edit** GLOSSARY and CHANGELOG.
- [ ] **Step 2: Run** `./format.sh`, then `./check.sh` → no violations; `mvn verify -P op` → BUILD SUCCESS.
- [ ] **Step 3: Commit** `docs: add traces glossary and changelog entries`
- [ ] **Step 4: Ask the user** before commenting on #567 with server-side points 6–8 from the spec (outward-facing).
