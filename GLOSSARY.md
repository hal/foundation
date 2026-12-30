# Glossary

Terms used in the HAL Foundation codebase. Each entry gives the canonical term and its
precise meaning. Code, comments, and documentation should use these terms consistently.

## Model Catalog

The top-level page that exposes the full MGT data surface through a faceted search
interface. Users type a text query and narrow results by selecting facet values in a
sidebar. Not to be confused with the quick search (UniversalSearchBox) or the Model
Browser.

## Facet

A named category of filterable properties in the Model Catalog (e.g., "Data Type",
"Stability"). Each facet contains multiple **facet values**.

## Facet Value

One selectable option within a facet (e.g., "STRING" within the "Data Type" facet).
Displayed with a count showing how many results match that value given all other active
filters.

## Filter

An active selection made by the user — a facet value that has been clicked and is
constraining the result set. Shown as a removable chip in the toolbar.

## Live Filter

A runtime check that cross-references Model Catalog results with the connected WildFly
server. Unlike facets (which query the static MGT Neo4j database), live filters perform
DMR operations against the live server. Examples: "Exists" (does the resource exist on
the server), "Defined" (does the attribute have a value). Deferred to phase 2.

## Subtree Filter

The address-prefix facet in the Model Catalog (filter key: `scope`). Constrains results
to a subtree of the management model (e.g., `/subsystem=elytron`). Called "subtree
filter" in code to avoid overloading the word "scope".

## MGT

Abbreviation for Model Graph Tools — the external Neo4j-backed service that indexes the
WildFly management model. The HAL codebase uses the `ModelGraph` prefix for all classes
that interact with MGT.

## ModelGraphConnection

The CDI bean that manages connectivity to the MGT REST API. Handles URL discovery,
availability checks (`available()`), and ping. Formerly `ModelGraphConnection`.

## ModelGraphCatalog

The CDI bean (`@ApplicationScoped`) that queries the MGT `/api/catalog` endpoint. Takes a
`CatalogFilter` and returns a `Promise<CatalogResponse>` with paginated results and facet
counts. Follows the same async `fetch` pattern as `ModelGraphSearch`.

## CatalogFilter

Plain Java class representing the 30+ query parameters for the catalog API. Builder-style
setters configure filters; `toQueryString()` produces the URL query string. Only non-null
values are included.

## ModelGraphType

Enum representing the four MGT node types: `resource`, `attribute`, `operation`,
`capability`. Shared by both `SearchResult` and `CatalogResult` (unified from the former
`SearchResultType`).

## Message Bundle

A typed Java interface that declares the user-facing texts of one module or feature, one
method per message, with the English text attached. All halOP bundles use the namespace
`hal`; their simple names are unique within it.
_Avoid_: translation bundle, L10nBundle, resource bundle

## Message Key

The identifier of a message across all locales: the namespace, the message bundle's simple
name and the method name (e.g. `hal.ResourceMessages.add`, or `pfj.…` for PatternFly Java).

## Message Catalog

The set of translated messages for one locale, keyed by message key. English is built in;
other locales are loaded at runtime.
_Avoid_: dictionary, translation file, resource bundle

## Rich-Text Message

A message whose text contains inline HTML markup (bold, emphasis, code, line breaks,
links) that is rendered as HTML. Every other message is plain text.
_Avoid_: HTML message

## Allow-List

The set of HTML tags and attributes that survive sanitizing for one kind of content;
everything else is removed.
_Avoid_: whitelist, safe list

## Pseudo-Locale

A generated, never-shipped locale (`en-XA`) that alters every English message visibly
(accents, padding, brackets) to reveal untranslated or truncated text.

## Navigation Item Provider

A CDI bean implementing `NavigationItemProvider` that contributes one top-level item to
the primary (masthead) navigation: its route path, label, order, and an optional
asynchronous condition. The `NavigationItemRegistry` shows the item only while the
condition holds, at the position given by its order. A provider controls the navigation
item only; it does not guard the route.

## Observability

The halOP page that shows the telemetry of a standalone server, read from the
`local-observability` subsystem with `read-telemetry`.

## Signal

The kind of telemetry `read-telemetry` returns: `metrics` or `traces`.

## Meter

One instrument of a metric source, identified by name, source (Micrometer or OpenTelemetry),
meter type (gauge, counter, timer, distribution summary) and temporality. A meter has one
or more series and is shown as one card.

## Series

The readings of one attribute (tag) set of a meter over time, kept apart per statistic.
A meter without attributes has exactly one series.

## Statistic

What a metric sample measures for its meter: `value`, `count`, `sum`, `total`, `max` or
`active`. Statistic names are DMR values and never translated.

## Trace

One request through a deployment, made of spans that share a trace ID. Only OpenTelemetry
produces traces, and only for instrumented deployments.

## Span

One timed step of a trace, with a name, start time, duration, status and attributes, and
an optional parent span.

## Waterfall

The drawing of a trace's spans as a tree with timing bars positioned on a shared time axis.
