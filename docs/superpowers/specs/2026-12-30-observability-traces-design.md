# Observability traces — design

Date: 2026-12-30
Status: reviewed (builder check done), awaiting approval
Issue: #569 (part of #567). Builds on the metrics design `2026-12-29-observability-page-design.md`.

## Intent

The Observability page (#570) shows metrics. This adds **traces**: what the server just did, request by request. A
*trace* is one request through a deployment; it consists of *spans* (timed steps, nested via parent links). Only
OpenTelemetry produces traces, and only for instrumented deployments: the server itself creates no spans.

The trace view answers **"what just happened?"**: a feed of the most recent requests, newest first, and for each one a
waterfall that shows where the time went. It is not a tool to hunt for the slowest or failing requests (no error
filter, no sort by duration).

Jason Lee's experiment (`hal-cazador`, commits `91427d21`, `3bdf4742`) has a basic trace table and a modal with a flat
span list and CSS bars. This design keeps its idea and rebuilds it with a real model, PF components and a tree-based
waterfall.

## Goals, non-goals, anti-goals

**Goals**

- A *Traces* tab next to *Metrics* on the Observability page, sharing the toolbar.
- A live list of recent traces of **one deployment**, newest first.
- A drawer per trace with a waterfall (span tree + timing bars) and the details of the selected span.

**Non-goals**

- Traces across all deployments in one feed (would need one request per deployment; see server-side points).
- Finding slow or failing traces: no error filter, no sorting by duration.
- Bookmarkable traces (a trace leaves the 15-minute window; a link would soon be dead).
- Linking traces and metrics, span events/links, logs.
- Domain mode (as for metrics).

**Anti-goals**

- Hand-built tables, `<details>` lists, custom modals: use PF `Table`, `Drawer`, `DescriptionList`, `EmptyState`.
- `ModelNode` field names spread across UI code.
- Assuming the first span received is the root (the experiment does that).
- A waterfall that jumps while the user looks at it.

## Data (server contract)

`read-telemetry(signal=traces[, deployment][, limit])` returns `{samples: [...], dropped}`; samples are spans, newest
first (the store is read backwards). Without `deployment` only spans *without* a deployment are returned, i.e. none in
practice (`CaptureService.matchesScope`). Spans are stored only when finished. Store limits as for metrics: 15 minutes,
8,192 records, 4 MiB.

A span sample (`CaptureService.RecentSpanExporter`):

| field | notes |
|---|---|
| `name`, `source` | source is always `opentelemetry` |
| `timestamp` | span start, epoch ms, **rounded down to whole ms** (`NANOSECONDS.toMillis`) |
| `duration` | ms, double (sub-ms precision); start and duration therefore have different precision |
| `status` | `UNSET`, `OK`, `ERROR` |
| `trace-id`, `span-id` | hex strings |
| `parent-span-id` | absent for a root span; also set when the parent is **remote** (incoming `traceparent`, another deployment); no remote flag or span kind is exported |
| `attributes` | object, may be empty (HTTP method, URL, status code, …) |
| `deployment` | set to the requested deployment |

## Approaches considered

**Waterfall rendering** (decided: tree table)

- *Horizontal stack chart* (PFJ `ChartStack` + `ChartBar`, invisible offset bar + duration bar per span): real PF
  chart and axis, but row labels are plain axis text (no tree, no collapse), doesn't scale to large traces, per-bar
  click handling unclear.
- **Chosen: tree table with a timing column**, the layout Jaeger and Grafana Tempo use: the span tree on the left
  (expand/collapse), a bar positioned on the trace's time axis on the right.

**Where the waterfall component lives** (decided: halOP)

- **Chosen: in halOP** (`op/console`), built from PFJ `Table` in tree mode (`TableType.treeTable`, PFJ 0.19) with a
  positioned `div` per row for the bar. Fast, no PFJ release needed; costs a little custom CSS.
- *A PFJ component first*: reusable and cleaner, but needs a general API and a PFJ release before #569 can ship.
  Can still be extracted later without changing the page.
- *A small PFJ chart per row*: one React/Victory root per span; dropped.

**Scope** (decided: per deployment)

- **Chosen: per deployment** (as in the experiment). Under *Server* the Traces tab shows an empty state.
- *All deployments merged*: fits "what just happened" better, but one request per deployment every 5 s.

**Page placement** (decided: tabs)

- **Chosen: tabs "Metrics | Traces"** sharing the toolbar.
- *Traces above the metrics* (experiment): always an empty box under the default *Server* scope.
- *Separate navigation item*: splits one subsystem across two top-level entries.

**Trace detail** (decided: drawer)

- **Chosen: PF `Drawer`** next to the list (primary-detail).
- *Large modal*: more width for the waterfall; consistent with the meter modal.
- *Own route*: most room, but links expire with the 15-minute window.

## Design

### Placement

| Part | Module / package |
|---|---|
| `Span`, `SpanStatus`, `Trace`, `Traces` | `model`, `org.jboss.hal.model.observability` |
| Tabs, traces client call, trace list, drawer, waterfall, messages | `op/console`, `org.jboss.hal.op.observability` |

### Model (`org.jboss.hal.model.observability`)

- **`Span extends ModelNode`** (same pattern as `MetricSample`): `name()`, `timestamp()`, `duration()` (ms, double),
  `end()`, `status()` (`SpanStatus` enum: `UNSET`, `OK`, `ERROR`, `UNDEFINED` for unknown values), `traceId()`,
  `spanId()`, `parentSpanId()` (empty if root), `attributes()`. Field-name constants only here.
- **`Trace`** (immutable): trace ID; the spans as a tree (roots, children per span, each level ordered by start);
  `name()` (root span, else earliest span); `start()` (earliest start); `duration()` (latest end − earliest start);
  `spanCount()`; `hasError()` (any span `ERROR`); `complete()` (see below).
- **Root and completeness** (*my call, after builder check*): a remote parent can't be told apart from a parent that
  was cut off. So: if the trace has exactly **one** top-level span (no parent, or a parent not in the data), that span
  is the root and the trace counts as complete; a missing parent of that single top-level span is shown in the span
  details only. A trace with **several** top-level spans is incomplete. This avoids marking every request that arrives
  with propagated context (e.g. a call from another deployment) as incomplete.
- **`Traces.of(List<Span>)`** groups spans by trace ID and returns the traces **newest first** (by start). Spans whose
  parent is missing become additional top-level nodes of the tree; the trace is then incomplete.
- **Coarse start times** (*my call, after builder check*): because starts are whole ms and durations aren't, short
  child spans can appear to start before or end after their parent. Layout values are normalised in the model: a
  child's start is clamped into its parent's interval and its end to the parent's end; the trace duration is at least
  the root's duration and never below a small minimum (e.g. 1 ms) to avoid division by zero. Shown durations stay the
  server values. The real fix is server-side (point 7 below).
- Plain Java, JVM-testable. Tests build spans with a helper like `Samples` (DMR replies can't be decoded in JVM tests).

### Page and tabs

- `ObservabilityPage` gets PF `Tabs` *Metrics* | *Traces* under the page title. The toolbar stays above the tabs and is
  shared:
  - *Scope* and *Live* / refresh apply to both tabs.
  - *Source* is shown on *Metrics* only (traces are always OpenTelemetry).
  - The search input filters meter names on *Metrics* and trace names on *Traces* (case-insensitive substring, like
    meters). Placeholder text follows the tab. *My call (after builder check):* the filter text is one value
    (`?filter=` as today) that applies to the visible tab and is **cleared on tab switch**, so switching never lands
    on "no results" because of a filter typed for the other tab.
- `ObservabilityFilter` gains `view` (`metrics` default, `traces`), written to the URL as `?view=traces` like the other
  parameters; an unknown value falls back to `metrics`.
- Only the visible tab polls. Switching tabs refreshes the new tab immediately.

```
Observability
[Scope: orders.war ▾] [🔍 Filter traces] [Live ●] [⟳]
[ Metrics ] [ Traces ]
┌ Trace            Started   Duration  Spans  Status ┐
│ GET /orders      10:42:07  912 ms    14     ⚠ Error│
│ GET /orders/17   10:42:05  38 ms     6      OK     │
│ GET /health      10:42:01  2 ms      1      OK     │
```

### Trace list

- PF `Table` (compact), one row per trace, **newest first**. Columns: trace name, started (local time), duration,
  spans, status.
- Status: *Error* (danger icon + text) if any span has `ERROR`, else *OK*. Incomplete traces carry an
  "incomplete" label next to the name (tooltip: root or parent spans are missing, e.g. cut off by the limit or the
  15-minute window).
- Live: refresh every 5 s while *Live* is on (same `TelemetryPoller` rules: no overlap, stale replies dropped, paused
  while the browser tab is hidden). The table is re-rendered from the new list; the open trace's row stays selected.
- Clicking a row opens the drawer; clicking the selected row again or the close button closes it.

### Drawer

- PF `Drawer`, panel on the right, `resizable()`, `defaultSize` about two thirds of the width. With the drawer open,
  the list shows only name, started and status (duration and spans come back when it closes).
- **Head**: trace name, deployment, start, duration, span count, close button.
- **Waterfall** (`TraceWaterfall`): PF `Table` of type `treeTable`. Column 1: span name, indented by level,
  expand/collapse for spans with children; all expanded initially. Column 2: timing bar, offset and width relative to
  the trace (`(start − traceStart) / duration`, `spanDuration / duration`), minimum width a few px so short spans stay
  visible. Bar colour: danger for `ERROR`, brand otherwise (PF tokens). Header of column 2: a small time scale from
  0 to the trace duration (a few ticks, unit-formatted). Duration text next to or inside the bar.
- **Span details** below the waterfall: PF `DescriptionList` with name, span ID, parent span ID, status, start,
  duration and the attributes. Clicking a span row selects it; the root (or the earliest span) is selected on open.
- **Snapshot**: the drawer shows the trace as it was when opened and does not update. If the trace drops out of the
  list (15-minute window), the drawer keeps showing it until closed.
- Changing the scope or switching to the *Metrics* tab closes the drawer.

### Refresh

- `TelemetryClient.traces(filter)`: `read-telemetry(signal=traces, deployment, limit=MAX_SPANS)`, maps samples to
  `Span`, returns `Traces.of(...)`. Not called under *Server* scope.
- *My call:* `MAX_SPANS = 1000` (experiment: 500). Large enough for a few hundred small traces, far below the 8,192
  that cost ~140 ms decoding per poll for metrics. The builder may tune it.

### States (Traces tab)

| Situation | Presentation |
|---|---|
| Scope is *Server* | PF `EmptyState`: traces come from deployments; select a deployment in the scope selector |
| Deployment has no spans | PF `EmptyState`: no traces in the last 15 minutes; hint that the deployment must have OpenTelemetry enabled and receive requests |
| No trace matches the name filter | PF "no results" `EmptyState` with "Clear all filters" |
| First load | loading state as on *Metrics* |
| Poll fails | inline PF `Alert`, keep last data, keep polling (as on *Metrics*) |
| Access denied | same access check and empty state as *Metrics* (same operation) |

### i18n

Extend `ObservabilityMessages`. Span names, attribute names and values are data and are not translated.

### Tests

Unit tests for the plain-Java parts: `Span` getters (incl. missing fields, unknown status), `Traces.of` grouping and
ordering, tree building (nesting, ordering by start, single top-level span with missing parent → complete, several
top-level spans → incomplete), clamping of sub-ms children into their parent, trace start / duration (incl. minimum)
/ error / span count. No UI tests.

## Test server and test data

- Server as for metrics (Jason's WildFly fork + cazador feature pack, `--stability=preview`,
  `-Dotel.*.exporter=none`). A WildFly 43.0.0.Final-SNAPSHOT server with the feature pack runs locally without
  deployments.
- First data: the WildFly quickstart `opentelemetry-tracing` (`/Users/hpehl/dev/wildfly/quickstart`): `/implicit-trace`
  (1 span) and `/explicit-trace` (3 nested spans). It sets `otel.sdk.disabled=false` in its MicroProfile Config.
- Later: a small test WAR with a failing endpoint (`ERROR`), a slow endpoint and a nested call (deeper tree). *My call:*
  kept outside the repo.

## Server-side open points (add to #567)

6. Reading traces of all deployments in one call (would enable a merged feed later).
7. Span start times with sub-millisecond precision (fractional `timestamp` or an extra nanos field), so short child
   spans line up in the waterfall.
8. Exporting whether a span's parent is remote (or the span kind), so the console can tell propagated context from
   missing spans.

## Delivery

One PR for #569. GLOSSARY entries (trace, span, waterfall), CHANGELOG entry.

## Left to the builder

- Class split inside `op/console` (e.g. `TraceList`, `TraceDrawer`, `TraceWaterfall`).
- Whether `Trace` holds the tree as nested nodes or as a children map.
- Time-scale ticks, bar minimum width, number formatting, CSS details.
- How the tab switch and the shared toolbar are wired (one page class or a small per-tab view).
