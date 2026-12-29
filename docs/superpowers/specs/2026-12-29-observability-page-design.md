# Observability page — design

Date: 2026-12-29
Status: reviewed (builder check done), awaiting approval

## Intent

halOP gets an **Observability** page that charts recent metrics captured by the WildFly server itself. It is a
rebuild of Jason Lee's "cazador" experiment (HAL commits `91427d21`, `3bdf4742` on his `hal-cazador` branch,
~1,800 lines, largely agent-generated). The goal is twofold:

1. **Understand** what the experiment does, and keep its behaviour where it is sound.
2. **Refactor** it into code that fits halOP: the top-level navigation SPI (#565), PatternFly Java (PFJ) 0.19
   charts instead of hand-drawn canvas, PatternFly design guidelines, a real model, and testable logic.

The server side (subsystem `local-observability`) lives only in Jason's WildFly fork and is experimental. The page
must tolerate that contract changing.

## Goals, non-goals, anti-goals

**Goals (first version)**

- Metrics only, standalone servers only.
- One card per meter, generic for any meter (server or deployment), with a sparkline and the current value.
- Detail view with a full chart and the raw data.
- Live refresh, filters (scope, source, name) persisted in the URL.

**Non-goals (first version)**

- Traces (follow-up sub-issue; see "Traces" below).
- Domain mode.
- A curated overview ("is my server healthy?" sections such as Memory, CPU, Threads). The generic grid is built so
  curation can be layered on later.
- Used-vs-max dials (`jvm.memory.used` → `jvm.memory.max` etc.). They encode knowledge of specific meters and belong
  to the curated overview.
- Interactive legends and per-series colours (need PFJ additions first).
- A time-range picker, zoom, brush.

**Anti-goals**

- Hand-drawn charts, raw `<select>`/`<input>`/`<table>` elements, custom focus traps: use PF/PFJ components.
- `ModelNode` field names spread across the UI code.
- Error handling by searching error strings (`String.valueOf(error).contains("WFLYCTL0313")`).
- A permanent, alarming message nobody can act on (the experiment's "N samples dropped").

## What the experiment does (reference)

**Data.** `/subsystem=local-observability:read-telemetry(signal=metrics|traces, deployment=?, source=?, limit=?)`,
`limit` 1–8192 (default 500). `read-telemetry` is runtime-only and carries the sensitive access constraint
`telemetry` (RBAC). Reply: `{samples: [...], dropped: long}`.

A metric sample:

| field | notes |
|---|---|
| `name`, `source` | source is `micrometer` or `opentelemetry` |
| `timestamp` | epoch ms |
| `attributes` | tag set (object), may be empty |
| `meter-type` | `GAUGE`, `COUNTER`, `TIMER`, `DISTRIBUTION_SUMMARY` |
| `statistic` | `value`, `count`, `sum`, `total`, `max`, (`active`) |
| `value` | big decimal |
| `unit` | optional; mixed notations: `bytes`/`By`, `seconds`/`s`, `threads`/`{thread}`, `1`, … |
| `temporality`, `start-time` | OTel only; `CUMULATIVE`/`DELTA`; start-time marks a cumulative sequence |
| `buckets`, `bucket-unit`, `percentiles`, `discrete` | optional, distributions |

Observed on a running server: with `limit=8192` the reply covers only **~4 minutes** (99 timestamps, ~2.5 s apart,
75 meter names, ~6,000 Micrometer and ~2,200 OTel samples), although the store keeps 15 minutes. Micrometer and OTel
overlap heavily, including legacy names (`memory_used_heap` vs `jvm.memory.used`). `dropped` was 828,556: it counts
all capacity losses of the store and is not meaningful on the page.

**Code.**

- `ObservabilityPage` — standalone check, raw-DOM toolbar (scope, live, refresh, source, name filter), polls both
  signals every 5 s (full snapshot, request tokens to drop stale replies), pauses while a modal is open, rebuilds
  every card on each change, string-matching error handling.
- `ObservabilityMeters` (861 lines) — groups samples into cards keyed by name/source/type/temporality, series per tag
  set; one 230-line `visual()` both *classifies* a meter and *draws* it on canvas: histogram (latest buckets),
  distribution (mean = Δsum/Δcount, dashed max, percentiles), counter (rate/s, reset-aware via `start-time`,
  cumulative vs delta), gauge (line, step if discrete, dial if a hardcoded limit meter exists). Own formatting for
  bytes, durations, units.
- `ObservabilityDetails` — metric modal (Chart/Data tabs, raw table), trace modal (spans as `<details>`, CSS bars as
  waterfall), own focus trap and backdrop handling.
- `ObservabilityMessages` — `@MessageBundle(namespace = "hal")`; reusable as is.

## Approaches considered

**Data boundary**

- *Pass `ModelNode` through* (the experiment): no mapping code, but field names in three files; a server change means
  hunting through UI code.
- *Typed records parsed at the boundary*: clean, but loses fields the client doesn't know yet (needed in the raw data
  table) and re-states the contract twice.
- **Chosen: thin wrappers extending `ModelNode`** (the `Deployment`/`Host` pattern in `model`): typed getters, field
  names in one class, raw node still available for the data table.

**Metrics area**

- *Generic grid* (the experiment): works for any meter incl. application metrics; noisy.
- *Curated overview + explorer*: best at-a-glance answer; tied to meter names that change.
- **Chosen: generic grid now, curation later**, structured so curation can be added on top.

**Detail view**

- **Chosen: modal** (closest to the experiment, built from PF `Modal`/`Tabs`/`Table`). A drawer or a bookmarkable
  route `/observability/{meter}` were considered; the route can come later.

**Performance fallback** — "update only cards in the viewport" was prepared as a fallback and dropped after the spike
(see below).

## Design

### Placement

| Part | Module / package |
|---|---|
| `MetricSample`, `Meter`, `Series`, `Meters`, `MetricUnit` (categories + normalisation) | `model`, `org.jboss.hal.model.observability` |
| Page, nav item, client, classification, renderers, value formatting, messages | `op/console`, `org.jboss.hal.op.observability` |

*Builder's call (doc review):* `ui` depends on `model`, and `org.jboss.hal.ui.Format` is browser-only (Intl), so
`MetricUnit` in `model` only normalises units into categories (JVM-testable); turning a value + category into display
text (using `Format.humanReadableBytes`) happens in `op/console`.

### Navigation

`ObservabilityNavigationItem implements NavigationItemProvider`, path `/observability`, order between Runtime and
Tasks (`NavigationOrder.RUNTIME + 50`), label "Observability". `available()` = **standalone and** the
`local-observability` subsystem exists: `environment.standalone() && subsystem("local-observability")` (the SPI
helper alone would also return true in domain mode if any profile has the subsystem). New `Identifiers`/`OuiaIds` constants as for the other items.

### Model (`org.jboss.hal.model.observability`)

- **`MetricSample extends ModelNode`** (or `NamedNode`): typed getters `name()`, `source()`, `timestamp()`,
  `attributes()`, `meterType()`, `statistic()`, `value()`, `unit()`, `temporality()`, `startTime()`, buckets,
  percentiles, `discrete()`. Field-name constants live only here; use `ModelNodeHelper` (e.g. enum parsing) like
  `Host`/`Deployment`.
- **`Meter`** (immutable): identity = name, source, meter type, temporality; unit; list of `Series`.
- **`Series`** (immutable): attributes (tag set); readings per statistic (`value`, `count`, `sum`/`total`, `max`,
  buckets, percentiles), each time-ordered.
- **`Meters.of(List<MetricSample>)`** builds the meters from one reply. The spike showed grouping is on the hot path
  (≈55 ms for 8,192 samples in naive code): avoid building string keys per sample and sorting the whole list;
  samples arrive grouped by timestamp, so per-series appends are already ordered or need only a cheap check.
- **`MetricUnit`**: normalises units into categories — bytes, duration (s/ms/µs by magnitude), ratio (shown as %),
  count with label (curly braces removed: `{thread}` → threads), unitless (`1`, empty), unknown (shown verbatim).
  Display formatting lives in `op/console` (bytes via `org.jboss.hal.ui.Format.humanReadableBytes`). Counter rates
  append "/s".
- Calculations from the experiment move here or into a small calculator class, as pure functions:
  - **rate** for counters: Δvalue/Δt between consecutive readings; cumulative: a new `start-time` (or a decrease)
    is a reset → no rate across it (experiment plotted 0); delta temporality: value/interval.
  - **mean** for distributions: Δsum/Δcount per interval (cumulative) or sum/count (delta).
  - **histogram**: latest buckets; merge series only if unit and boundaries match; trim empty ends.

### Chart classification (op/console)

A plain, testable classification of a `Meter` into one of four kinds, separate from rendering:

| Kind | When | Card sparkline | Detail chart |
|---|---|---|---|
| gauge | `GAUGE` (statistic `value`/`active`) | line(s) | lines, step interpolation if `discrete`/`active` |
| counter | `COUNTER` | rate/s | rate/s per series |
| distribution | `TIMER`/`DISTRIBUTION_SUMMARY` without buckets | mean | mean, dashed max, percentiles |
| histogram | latest sample has explicit buckets | mini bars | bars with labelled ranges + percentile summary |

Keep the experiment's `RATIOS` set (`system.cpu.usage`, `process.cpu.usage`, `jvm.gc.overhead`,
`jvm.memory.usage.after.gc`) → shown as %. One renderer per kind maps onto PFJ: `ChartGroup` + `ChartLine`/`ChartArea`
for sparklines, `Chart` + `ChartAxis` + `ChartGroup` + `ChartLine` (`interpolation(step)`, `strokeDasharray`) for
detail lines, `ChartBar` for histograms, `ChartContainer(voronoiCursor)` with `legendTooltip` for the detail tooltip.

### Page layout (PatternFly design guidelines)

```
Observability
[Scope: Server ▾] [Source: All ▾] [🔍 Filter meters] [Live ●] [⟳]
┌ jvm.memory.used  [micrometer] ┐ ┌ process.cpu.usage [micrometer] ┐ ┌ …
│ 6 series                       │ │ 10.1 %                         │
│ ╱╲__╱‾‾\__ (sparkline)         │ │ __/\___ (sparkline)            │
└───────────────────────────────┘ └────────────────────────────────┘
```

- **Toolbar**: PF `Toolbar` — `Select` scope (Server + deployments, read via `read-children-names(deployment)`),
  `Select` source (All / OpenTelemetry / Micrometer), `SearchInput` name filter, `Switch` live, refresh button.
- **URL**: scope, source, filter are query parameters (`?deployment=foo.war&source=micrometer&filter=jvm.mem`); live is
  not. A removed deployment falls back to Server. *Builder's call (doc review):* the Elemento router neither parses
  nor preserves query strings, so the page reads `location.search` itself and writes filter changes back with
  `history.replaceState` (filter changes create no back-button entries).
- **Cards** ("charts in cards"): PF `Gallery` of compact `Card`s. Header: meter name as card title, source as `Label`.
  Body: latest value large, formatted by unit — or "N series" if the meter has more than one series — above a
  **sparkline** (no axes, tooltip with the value at the cursor). Click opens the detail modal. Sort by name.
- **Detail**: PF `Modal` titled with the meter name; source shown; PF `Tabs`:
  - *Chart*: full axes (12px labels, unit-formatted ticks, time axis in local time), static legend below when more
    than one series, cursor tooltip listing all series. **Keeps updating live.**
  - *Data*: PF `Table` (time, statistic, value, labels), newest first, a **snapshot** taken when the tab is opened.
  - PF `Modal` handles focus and backdrop; no custom focus trap.
- **Colours**: theme palette (`multiUnordered`), series sorted by label so colours are stable while the series set is
  unchanged.

### Refresh

- `read-telemetry(signal=metrics, limit=8192[, deployment][, source])` every 5 s while live is on; full snapshot (no
  incremental API exists).
- Update charts in place (setters on the existing PFJ instances; the spike confirmed this is cheap). Add/remove cards
  and lines only when meters/series appear or disappear.
- Drop stale replies (scope/source changed mid-flight). Don't overlap requests.
- Pause while the browser tab is hidden; keep polling while the modal is open.
- No `dropped` notice.

### States

| Situation | Presentation |
|---|---|
| Subsystem missing or domain mode (direct URL) | PF `EmptyState` |
| Access denied (RBAC) | PF `EmptyState` "no permission" |
| Poll fails | inline PF `Alert`; keep last data; keep polling |
| No meter matches the filters | PF "no results" `EmptyState` with "Clear all filters" |
| First load | loading state (skeleton or spinner) |

**Access denied (decided after doc review: option b).** Before polling, look up the access-control metadata of
`/subsystem=local-observability` via `MetadataRepository` and check `SecurityContext.executable("read-telemetry")`.
Not executable → "no permission" empty state, no polling. Any later failure is shown as the generic poll-failure
alert. `Dispatcher` stays unchanged (it rejects with the failure description string only; a structured error is a
possible separate improvement). To verify during implementation: the sensitive `telemetry` constraint must show up as
not executable in `access-control=combined-descriptions` for a user without the needed role.

Rejected alternatives: changing `Dispatcher` to reject with a structured error (touches the shared `dmr` module and
all callers); matching a single error code in one helper (contradicts the anti-goal).

### i18n

New `@MessageBundle(namespace = "hal")` bundle (start from the experiment's `ObservabilityMessages`, drop unused
keys). Meter names, attribute names/values and unit strings from the server are data and are **not** translated.

### Tests

Unit tests only, for the plain-Java parts: `Meters.of` grouping, rate/mean/histogram calculations (resets,
cumulative vs delta, empty intervals), `MetricUnit` normalisation, chart classification. No UI tests.

## Spike results (2026-12-29)

Throwaway branch `spike/observability-perf` (stashed, not merged): real data, 75 cards, 154 PFJ sparkline lines,
updated in place every 5 s.

- Chart rendering is **not** a bottleneck: no long task attributable to the 75 React/Victory roots.
- Each poll blocks the main thread **~190–210 ms**: ~140 ms decoding the DMR reply (base64 → `ModelNode`) for 8,192
  samples, ~55 ms naive grouping. Network ~90 ms. First build of all cards ~750 ms once.
- Consequences: no viewport-based updating; make `Meters.of` lean; consider a configurable interval later; the
  server-side `since` parameter is the real fix (see below).

## Test server and test data

- Server: Jason's WildFly fork `jasondlee/wildfly`, branch `wildfly-cazador` (local checkout
  `/Users/hpehl/dev/wildfly/wildfly`, commit `2d16fe4187e`), plus the cazador feature pack
  (`/Users/hpehl/dev/wildfly/feature-packs/wildfly-cazador-feature-pack`, see its README). A provisioned server is in
  its `target/cazador-server`; start with `--stability=preview` and the `-Dotel.*.exporter=none` flags from the README.
  Allowed origin `http://localhost:1234` is already configured for the Vite dev server.
- The field names and enum values in "What the experiment does" are the contract `MetricSample` targets.
- Tests build samples with the `Samples` test helper instead of captured reply fixtures: `ModelNode.fromBase64`
  needs the browser's `atob`, so DMR replies can't be decoded in JVM tests. The helper covers Micrometer and OTel
  samples, timers, distributions with buckets and percentiles, and counters across a reset.

## Traces (follow-up sub-issue)

The experiment shows a table of recent traces (name, start, duration, status) and a modal per trace with the spans and
a waterfall. Rebuild later with a `Span` wrapper in `model`, PF `Table`, and a proper waterfall. Needs an
OTel-instrumented deployment to test.

## Server-side open points (for Jason)

1. A `since=<timestamp>` parameter (or similar incremental read) — per the spike, the full snapshot every 5 s is the
   dominant client cost.
2. What `dropped` should mean for a consumer (per request? per window?).
3. Limits: 8,192 samples cover ~4 of 15 minutes; per-meter limits or a server-side name filter.
4. Micrometer/OTel duplicates and legacy names.

## Delivery

Parent GitHub issue with sub-issues **metrics** (this design) and **traces**; the server-side open points go into the
parent issue. GLOSSARY entries (observability, signal, meter, series, statistic) and a CHANGELOG entry. Follow-up
PFJ issue: per-series colour API and interactive legend.

## Left to the builder

- Exact class split inside `op/console` (client, page, card, modal, renderers).
- Whether `MetricSample` extends `ModelNode` or `NamedNode`.
- Loading state style, exact number formatting precision, gallery min width, sparkline height.
- How stale replies are dropped (token vs. cancel).
- Where the rate/mean calculations live (in `Series` or a separate calculator), as long as they're plain Java.
