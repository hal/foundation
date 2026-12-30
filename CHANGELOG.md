# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/), and this project adheres
to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Add an SPI for top-level navigation items (`org.jboss.hal.ui.navigation.spi`): pages contribute ordered navigation items that are shown only while an asynchronous condition holds ([#565](https://github.com/hal/foundation/issues/565))
- Add the Observability page for standalone servers with the `local-observability` subsystem: live cards with sparklines per meter, filters for scope, source and name that persist in the URL, and a detail modal with chart and raw samples ([#568](https://github.com/hal/foundation/issues/568))
- Add a Traces tab to the Observability page: a live list of a deployment's recent traces and a drawer with a waterfall and span details ([#569](https://github.com/hal/foundation/issues/569))

## [0.6.8] - 2026-12-11

### Added

- Add internationalization: all halOP texts live in typed message bundles (Elemento i18n) with build-time validated ICU syntax, sanitized rich text, and runtime-loaded catalogs (`op/console/src/i18n/<locale>.json`) that also cover PatternFly Java texts (`pfj.*`). English only for now ([#506](https://github.com/hal/foundation/issues/506))
- Add the pseudo-locale `en-XA` to development builds to spot untranslated texts ([#512](https://github.com/hal/foundation/issues/512))
- Fall back to the previous major MGT container for WildFly snapshots without a matching one (e.g. MGT 42.0 for WildFly 43.0.0-SNAPSHOT)
- Add the `model-graph-port` setting to override the MGT container port (stored in the `hal-cookie-model-graph-port` cookie)
- Add OUIA IDs to resource lists, dashboard runtime cards and tasks for test automation
- Press `/` to focus the filter input of the current view (model browser, resource lists, credential store aliases, statistics, Model Catalog) ([#525](https://github.com/hal/foundation/issues/525))

### Changed

- Format numbers, durations, dates and lists, and pass the `locale` to `read-resource-description`, based on the browser language (or `locale` setting) instead of always `en` ([#514](https://github.com/hal/foundation/issues/514))
- Move the Homebrew formula to [hal/homebrew-tap](https://github.com/hal/homebrew-tap) (`brew install hal/tap/hal-op`); the formula and JBang catalog now update themselves after a release

### Fixed

- Only accept MGT containers whose identity matches the expected WildFly version
- URL-encode search terms, catalog filters, and capability names in model graph requests
- Keep the universal search in sync with model graph availability instead of the availability at the time the search was opened
- Fix resource view highlighting failing for undefined map attributes
- Fix integer settings such as `model-graph-port` not falling back to their default when undefined
- Fix the browser title showing "undefined" when no custom title is set
- Add accessible names to the edit and remove buttons of the endpoint selector
- Fix capability references in finder previews not navigating to the providing resource

### Upgrades

- Switch to the `org.treblereel.j2cl.plugin:j2cl-maven-plugin` 0.24.3 (previously `org.kie.j2cl.tools` 0.23.9)
- Bump Crysknife to 0.12
- Bump Elemento to 2.8.2
- Bump PatternFly Java to 0.18.0 (Maven and npm) and add the PatternFly Java code editor package
- Bump the feature pack to WildFly 42.0.1.Final and WildFly Galleon plugins 8.2.4.Final
- Bump Vite+ to 1.10.0 (Vite+ core 8.4.2000)
- Bump Node.js to v26.15.0, pnpm to 12.28.0, and npm dependencies

## [0.6.7] - 2026-11-27

### Added

- Add Homebrew formula for the native macOS binary (`brew install hpehl/tap/hal-op`), updated automatically on every release

### Changed

- Raise the `halop` subsystem stability level from `experimental` to `preview`, so halOP can be part of WildFly Preview's default configurations; start WildFly with `--stability=preview` ([#486](https://github.com/hal/foundation/issues/486))
- Serve halOP at `/halop` without HTTP authentication, like the existing console at `/console`; calls to `/management` still require authentication ([#487](https://github.com/hal/foundation/issues/487))

### Fixed

- Fix missing `Content-Type` header when the halOP subsystem serves client-side routes such as `/halop/deployments`
- Fix native container image to use the UBI 10 Quarkus micro image (matching the Quarkus 4 builder) and expose the actual HTTP port 9090

### Upgrades

- Bump Quarkus platform from 3.40 to 4.0.1
- Bump PatternFly Java to 0.16.1 (Maven) and 0.16.0 (npm)
- Bump DOMPurify to 3.5.0
- Bump pnpm to 12.23.0

## [0.6.6] - 2026-11-23

### Fixed

- Fix storage facet filter sending `storage=false` instead of `storage=configuration` or `storage=runtime` — exclusive non-boolean facets now use the actual value
- Fix unit facet checkboxes appearing in arbitrary order — sort by semantic grouping (time units descending, then size, rate, percentage)

## [0.6.5] - 2026-11-23

### Fixed

- Fix `@JsOverlay` bracket-access methods crashing when a JSON key is absent — add null guards in `AccessTypeCounts`, `BooleanCounts`, `DataTypeCounts`, `RestartCounts`, and `StabilityCounts`

## [0.6.4] - 2026-11-23

### Fixed

- Fix MGT externs not picked up by Closure Compiler — move externs file to `META-INF/externs/` and switch from `@constructor` to `@record` (structural typing for JSON response objects)
- Fix missing facet counts in production mode — convert `@JsProperty(name = "...")` fields to `@JsOverlay` bracket access in `BooleanCounts`, `DataTypeCounts`, and `StabilityCounts`, since Closure Compiler renames dot-access properties on `Object`-typed variables

## [0.6.3] - 2026-11-21

### Fixed

- Fix J2CL externs for MGT API response types — add missing `DeclaringResource` type, `SearchResult.singleton`/`stability`, `CapabilityReference` stability fields, `CatalogProperties.capabilities`/`capabilityReference`/`declaringResources`, `CatalogFacets.hasAlternatives`/`hasRequires`; remove stale `CatalogResult.address`, `CatalogProperties.declaresCap`, `CatalogFacets.hasRelationships`; fix `BooleanCounts` and `DataTypeCounts` property names to match current MGT REST API

## [0.6.2] - 2026-11-21

### Fixed

- Fix feature-pack build failing because maven-clean-plugin deleted the subsystem's service loader file
- Fix blank page in feature-pack mode caused by missing trailing slash in Vite base path

## [0.6.1] - 2026-11-20

The headline feature of this release is the **[Model Catalog](https://hal.github.io/foundation/features/model-catalog.html)** — a full-text, faceted search over the entire WildFly management model. Search across resources, attributes, operations, and capabilities in one page, filter by stability level, data type, access type, restart requirements, and more. Use **Verify on server** to cross-reference catalog entries with the connected WildFly instance and turn static links into live navigation.

### Added

- Add Model Catalog page — faceted search over the WildFly management model with dynamic table, type filtering, text search, capability typeahead, and pagination ([#469](https://github.com/hal/foundation/issues/469), [#442](https://github.com/hal/foundation/issues/442), [#443](https://github.com/hal/foundation/issues/443), [#444](https://github.com/hal/foundation/issues/444), [#445](https://github.com/hal/foundation/issues/445), [#468](https://github.com/hal/foundation/issues/468))
- Add "Verify on server" for catalog results — batch-checks resource existence, resolves wildcards, and provides pick list for multiple matches ([#448](https://github.com/hal/foundation/issues/448))
- Add clickable resource address links in catalog table for direct navigation to model browser
- Add OUIA IDs for shared UI components and skeleton toolbar ([#433](https://github.com/hal/foundation/issues/433))
- Add deduplicated and highlighted MGT search results

### Changed

- Extract `mgt` module from op/console — dedicated REST client, DTOs, availability events, and endpoint management
- Rename model browser route from `/management-model` to `/model-browser` and rename packages accordingly
- Migrate op/console and site module to Vite+
- Improve universal search pick list and error handling
- Restructure site documentation — reorder features overview, add model browser dual-mode docs, move JavaScript API to architecture

### Fixed

- Fix J2CL compatibility by using `instanceof` instead of switch patterns for source level 17
- Fix case-insensitive model graph type handling and capitalize labels
- Fix hyphenated JSON keys using JsOverlay
- Fix explicit elemental2 dependency management for J2CL ADVANCED mode
- Fix CI container build by replacing qemu-user-static with qemu-user-binfmt
- Fix ranked templates in capability reference label list
- Fix singleton popover recreation on tree node toggle in model browser

### Upgrades

- Bump Quarkus platform to 3.40.1.2
- Bump WildFly standard expansion BOM
- Bump PatternFly Java to 0.15.1
- Bump Elemento, Elemental2, and J2CL processors
- Bump jboss-parent
- Bump Vite+ to 1.7.0 and vite-plus-core to 8.3.8000
- Bump Node.js
- Bump GitHub Actions (setup-java v6.3.0)
- Bump npm dependencies and packageManager versions

## [0.6.0] - 2026-10-20

### Added

- Add universal search with Cmd+K / Ctrl+K shortcut — typeahead with management model graph (MGT) and resource address modes, highlight routing for attributes and operations after navigation
- Add Model Graph Tools (MGT) service with post-bootstrap container detection, toolbar indicator with status and auto-refresh
- Add form-level validation for cross-field constraints — auto-detected from `requires` and `alternatives` management model metadata
- Add `ListSimpleRecordHandler` for LIST attributes with simple-record value-type — compact table view with modal-based record editing
- Add expandable capability reference browsing in model browser — attribute-grouped references with wildcard resolution
- Add highlight support to all composite view items (credential reference, file, path, time-unit, map, list-simple-record)
- Add closure compiler externs for MGT API types

### Changed

- Rewrite universal search with proper event handling, menu state, overlay anchoring, and outside-click detection
- Refactor validation API into layered architecture — `ResourceForm` orchestrates per-item and form-level validation
- Adapt to PatternFly Java typeahead API changes

### Fixed

- Fix address mode segment selection no longer triggering navigation or errors
- Fix universal search debounce, highlight, menu reset, and unique menu item identifiers
- Fix wildcard resolution to existing resources only
- Fix credential store alias not loading when switching to store reference mode
- Fix `StatusCard` registration as attachable
- Add placeholder for empty capability references layout

### Upgrades

- Bump PatternFly Java to 0.14.0
- Bump Elemento to 2.5.10
- Bump PatternFly to 6.7.0
- Bump Quarkus platform to 3.39.2
- Bump jboss-parent to 54
- Bump GitHub Actions (setup-java v6.1.0)
- Bump Maven managed dependencies and plugins
- Bump npm dependencies and packageManager versions

## [0.5.0] - 2026-08-20

### Added

- Add attribute-to-item pipeline for resource view/form rendering — two-stage matcher/provider architecture replacing the old factory-based approach
- Add map attribute support — `MapMatcher`, `MapViewItem`, and `MapFormItem` with key=value editing and map-put/map-remove operations
- Add composite attribute infrastructure — credential-reference (mode-based editing) and time-unit composite view/form items
- Add `ResourceView` and `ResourceForm` builders with filtering, grouping, and pipeline integration
- Add grouped layout toggle for resources with many attributes
- Add composable resource page components — ResourceShell, ResourceList, ResourceTabs, ResourceBreadcrumb, ResourceHeader
- Add pinnable subsystem column in the configuration finder
- Add credential store alias management with full CRUD, disable support, and multi-scope extensions
- Add credential store alias lookup control
- Add `ResourceTabsProvider` and `ResourceTabsRegistry` extension point, wired into UIContext and ResourceShell
- Add `ResourceHeaderRegistry` with best-prefix matching and `appliesTo` filtering
- Add `ResourceContext` and `ResourceHeaderProvider` for custom resource headers
- Add `DataSourceHeader` provider for datasource-specific resource headers
- Add `JndiName` parser, `TemplateMatcher` utility, and JNDI name rendering with colour-coded bricks
- Add VitePress documentation site replacing mdBook — architecture overview, deep dives, and feature pages

### Changed

- Replace form item inheritance with composition — `FormItemBricks` shared building blocks, `NativeControl` interface, `contributeToPayload()` for payload contribution
- Reorganize UI packages — domain bricks live alongside their subsystem, finder promoted to top-level `o.j.h.ui.finder`
- Refactor model browser detail panel to reuse resource components
- Migrate GotoResource and CapabilityReferenceLabel from Popper to Overlay API
- Rewrite `RelativeToControl` as typeahead with file-system path support
- Migrate WildFly subsystem to non-deprecated `ServiceInstaller.BlockingBuilder` API
- Clean up DMR module — extract shared `formatAsJSON`, use `StandardCharsets.UTF_8`, stream-based `Operation.toString()`
- Redesign `ResourceHeader` as composable element with icon, label, and extension point integration
- Rename resource extension package to SPI
- Move `ResourceTabs` into the shell package
- Move `ColumnProvider` and `ColumnRegistry` from op/console to ui module
- Rewrite pipeline with handler/provider architecture
- Simplify `ResourceShell` API and use PFJ component types
- Remove `DialogBricks` facade and expose dialog classes directly
- Migrate expression and reload icons to rhUi icon set
- Simplify credential reference control with toggle group and mode-based layout

### Removed

- Remove old view/form item factories and inheritance tree — replaced by pipeline matchers, providers, and `NativeControl`
- Remove `FormItemFlags`, `FormItemInputMode`, `GroupingStrategy`, `MetadataGrouping` — replaced by `PipelineFlags`, `InputMode`, `GroupingSupport`
- Remove `ExecuteOperationDialog` stub and unused `CrudOperations` injection from socket binding columns
- Remove mdBook documentation — content consolidated into VitePress docs site

### Fixed

- Fix singleton popover in model browser — attach at creation time
- Fix tooltip placement for model browser back/forward buttons
- Fix missing remove button and Add button for singleton/non-singleton folders in model browser
- Fix `selectedItems()` in `CapabilitiesReferenceControl`
- Fix disabled form fields in operation execution dialogs
- Fix J2CL externs for js-cookie, marked, and DOMPurify
- Fix pnpm catalog references for PatternFly Java dependencies
- Fix OUIA ID on ResourceHeader
- Override vulnerable undici and tar transitive dependencies

### Upgrades

- Bump PatternFly Java to 0.9.5
- Bump Quarkus platform to 3.38.0
- Bump WildFly BOM to 41.0.0.Final
- Bump PatternFly to 6.6.1
- Migrate from KIE to Crysknife/Treblereel coordinates
- Bump Maven managed dependencies and plugins
- Bump npm dependencies and packageManager versions
- Bump GitHub Actions (checkout v7, setup-java v5.7.0, deploy-pages v5, upload-pages-artifact v5, podman-login v2)

## [0.4.0] - 2026-07-06

### Added

- Add route binding system (`RouteBinding`, `RouteRegistry`, `RouteBindingPage`) for bidirectional mapping between routes and address templates
- Add dedicated resource pages for interface, path, system-property, socket-binding-group, and socket-binding
- Add `FinderPage` base class to synchronize finder path with URL route parameters
- Add navigation item sync to `FinderPage` — clicking a top-level nav item now restores the last finder selection
- Add flat resource mode to model browser — hide tree pane for resources with no child types
- Add `RouteRegistry` to `UIContext` for static access from non-CDI code
- Add `RouteRegistryTest` with 21 unit tests covering prefix matching, wildcard vs exact value tiebreaking, and edge cases
- Add comprehensive Javadoc across all code modules
- Add OUIA IDs to model browser, dashboard, and task components

### Changed

- Improve scoped model browser breadcrumbs — show the full address with clickable segments scoped to the model browser root
- Improve scoped model browser find — use read-only root input and scoped helper text
- Move route binding infrastructure to `ui/navigation` package for app-agnostic reuse
- Simplify `ModelBrowser` factory methods — use `RouteRegistry` via `UIContext` instead of `OutOfScopeNavigation`
- Simplify `crudColumn()` — navigate via `RouteRegistry` automatically instead of `ViewFinderItem`
- Refactor `ConfigurationFinderPage` to extend `FinderPage`, using route parameters instead of manual URL management
- Split `BuildingBlocks` into focused classes under the `brick` package
- Split UI `resource` package into `dialog`, `finder`, `form`, `manager`, and `view` subpackages
- Replace `FinderPath` with `ResolvedFinderPath` in `FinderSupport` API
- Move formatting and validation plugins to opt-in `format` and `check` Maven profiles
- Rename `validate.sh` to `check.sh` to match the `check` Maven profile
- Migrate frontend bundler from Parcel to Vite
- Consolidate all OUIA IDs into a single `OuiaIds` interface

### Removed

- Remove `OutOfScopeNavigation`, `ViewFinderItem`, `ResourceRoutes`, `ResourceRoutesParameter`, `ResourceRoutesProducer`, `NamedResourcePage`, `ConfigurationResourcePage`, `ModelBrowserContext`, `AddressRouting`, `ConfigurationRoutes` — replaced by `RouteRegistry` and `RouteBindingPage`
- Remove `@halconsole/ouia` NPM package — OUIA IDs now synced directly by `sync:ouia` command
- Remove Parcel and its dependencies — replaced by Vite

### Fixed

- Fix navigation item selection on browser back/forward — use longest-match in `PlaceManagerProducer`
- Fix duplicate history entries in finder pages — skip `pushState` during `finder.select()` restoration
- Fix icon names and API for PatternFly Java 0.9.x (FontAwesome 5 → 7 migration)
- Fix `PlaceManagerProducer` to use generated `AnnotatedPlaces` subclass
- Fix intermittent test-suite CI failures

### Upgrades

- Bump Elemento to 2.5.4
- Bump PatternFly Java to 0.9.3
- Bump Quarkus platform to 3.36.3
- Bump J2CL Maven Plugin and J2CL BOM to 0.6
- Bump PatternFly to 6.6.0, DOMPurify to 3.4.11, and cdxgen to 12.7.0
- Bump WildFly BOM, Galleon feature pack, and Galleon Maven plugin
- Update pnpm to 11.9.0, Node.js to v26.3.0, and corepack to v0.35.0
- Wire `package.json` PFJ versions to pnpm workspace catalog

## [0.3.8] - 2026-05-20

### Added

- Add `bump-pfj.sh` script to update PatternFly Java version across Maven, pnpm catalog, and lockfile in one step

### Fixed

- Fix pnpm lockfile mismatch causing test-suite CI failure after PatternFly Java 0.8.3 bump

### Upgrades

- Bump PatternFly Java to 0.8.3

## [0.3.7] - 2026-05-20

> [!WARNING]
> Not an official release. Please don't use!

## [0.3.6] - 2026-05-20

### Fixed

- Fix release workflow

## [0.3.5] - 2026-05-20

### Changed

- Switch npm publishing to OIDC Trusted Publishing, removing the need for stored NPM tokens

### Fixed

- Fix Windows native binary build by skipping editorconfig check (CRLF/LF mismatch on Windows runners)

## [0.3.4] - 2026-05-20

### Added

- Add `OuiaSupport` interface to 10 custom HAL components (Skeleton, ErrorSkeleton, StabilityBanner, EndpointTable, EndpointForm, EndpointSelector, ModelBrowserTree, ModelBrowserDetail, ResourceToolbar, ResourceList) adding `data-ouia-component-type` attributes with `HalOP/<Name>` naming convention
- Add `op/ouia` module: NPM package `@halconsole/ouia` that generates TypeScript constants and functions from `Ids.java` for OUIA-based test automation
- Add OUIA documentation (`OUIA.md`) with component inventory, implementation plan, and ID sharing strategy
- Add npm publish step to release workflow for automated `@halconsole/ouia` publishing
- Add comprehensive API documentation (package-info, class-level, and method-level Javadoc with `@snippet` examples) across all code modules
- Add CycloneDX SBOM generation for NPM runtime dependencies in assembly JARs
- Add CI workflow to build and publish a JVM-mode test-suite container image (`quay.io/halconsole/hal-op:test-suite`) on every push to main
- Add `test-suite` Maven profile for test-suite builds with sourcemaps and readable JavaScript
- Add `TEST_SUITE` build type to `BuildType` enum
- Add dedicated `op/test-suite` Quarkus module for test-suite Docker images

### Changed

- Migrate to PatternFly Java 0.7.x
- Refactor AddressTemplate API to distinguish trusted (pre-encoded) and safe (auto-encoding) methods following SafeHtmlUtils naming conventions
- Update format and validate scripts to include feature-pack and standalone modules
- Separate build variants into self-contained Maven profiles: `-P op,feature-pack`, `-P op,standalone`, `-P op,test-suite` (remove `prod` profile)
- Rename pnpm scripts from `prod:*` to `build:*` for consistency with Maven profiles
- Move shared Quarkus config to `pluginManagement` in `op/pom.xml` to reduce duplication between standalone and test-suite modules

### Fixed

- Fix `@halconsole/ouia` package exports: re-export all OUIA ID constants and `ouia()` function from package root
- Remove unused imports across multiple modules
- Fix resource toolbar and update documentation links
- Fix tooltip cleanup when switching between expression and native mode in form items
- Fix capability reference value selection for async typeahead items
- Fix license header exclude pattern for generated `ids.ts` in the OUIA module that caused release builds to fail

### Upgrades

- Bump PatternFly Java to 0.8.0
- Bump Elemento to 2.4.10
- Bump Quarkus to 3.35.2
- Bump JBoss Parent to 53
- Bump J2CL Maven Plugin to 0.23.7
- Bump Wildfly Galleon Maven Plugin to 8.1.3.Final

## [0.3.3] - 2026-05-20

> [!WARNING]
> Not an official release. Please don't use!

## [0.3.2] - 2026-05-20

> [!WARNING]
> Not an official release. Please don't use!

## [0.3.1] - 2026-05-20

> [!WARNING]
> Not an official release. Please don't use!

## [0.3.0] - 2026-05-20

> [!WARNING]
> Not an official release. Please don't use!

## [0.2.7] - 2026-03-25

### Added

- Add configuration finder (still wip!)

### Upgrades

- Bump to PatternFly Java 0.6.15

## [0.2.6] - 2026-03-09

### Fixed

- Fix native binary build for Windows

## [0.2.5] - 2026-03-06

### Fixed

- Fix native binary build for Windows

## [0.2.4] - 2026-03-06

### Fixed

- Fix native binary build for Windows

## [0.2.3] - 2026-03-06

### Added

- Automatically update JBang catalog during release

### Fixed

- Fix native binary build for Windows

## [0.2.2] - 2026-03-06

### Added

- Add Galleon feature pack
- Add JBang integration

## [0.2.1] - 2026-03-05

> [!WARNING]
> Not an official release. Please don't use!

## [0.2.0] - 2026-03-05

> [!WARNING]
> Not an official release. Please don't use!

## [0.1.2] - 2026-02-23

### Fixed

- Fix multi-arch container build
- Fix native image build

## [0.1.1] - 2026-02-23

### Fixed

- Fix filtered resource selection in the statistics task

## [0.1.0] - 2026-02-21

### Added

- Statistics enabled task

### Upgrades

- Bump JBoss Parent to 52
- Bump to Elemento 2.4.9
- Bump to PatternFly Java 0.5.0

## [0.0.13] - 2026-02-05

### Changed

- Tweak native image build

## [0.0.12] - 2026-02-05

### Changed

- Tweak native image build

## [0.0.11] - 2026-02-05

### Fixed

- Fix native binary and image build (#190)

## [0.0.10] - 2026-02-05

### Added

- Start the statistics enabled task (not fully functional yet)
- Start the logging task (not fully functional yet)
- Add support for multi-typeahead components
- Add support to create dependent resources in typeahead components on the fly

### Changed

- Add `autocomplete=off` to all form inputs

### Fixed

- Enable deep SPA links to work in halOP standalone.

### Upgrades

- Bump Elemento to 2.4.8
- Bump PatternFly Java to 0.4.16

## [0.0.9] - 2025-12-18

### Fixed

- Fix stability bootstrap check
- Fix config file value on the dashboard

## [0.0.8] - 2025-12-18

### Added

- Add tasks demo page

### Changed

- Enhanced dashboard

### Upgrades

- Bump PatternFly Java to 0.4.3

## [0.0.7] - 2025-12-16

### Changed

- Enhanced dashboard

### Fixed

- Fix standalone image build

### Upgrades

- Bump PatternFly Java to 0.4.1

## [0.0.6] - 2025-11-20

### Added

- Resizable model browser
- Theme and contrast selector
- Endpoint selector
- Notification system (badge and drawer)

### Upgrades

- Bump Elemento to 2.4.1
- Bump PatternFly Java to 0.3.1

## [0.0.5] - 2025-11-09

### Changed

- Change image name for the halOP console to quay.io/halconsole/hal-op

### Removed

- Remove flag to open the browser for the halOP console (does not work nicely with native binaries)

## [0.0.4] - 2025-11-09

### Changed

- Optimize release workflow

## [0.0.3] - 2025-11-09

### Fixed

- Fix release workflow

## [0.0.2] - 2025-11-08

Test release w/o major changes.

## [0.0.1] - 2025-11-08

Initial release.

<!--
## Template

### Added

- for new features

### Changed

- for changes in existing functionality

### Fixed

- for any bug fixes

### Security

- in case of vulnerabilities

### Deprecated

- for soon-to-be removed features

### Removed

- for now removed features

### Upgrades

- for dependency upgrades
-->
[Unreleased]: https://github.com/hal/foundation/compare/v0.6.8...HEAD
[0.6.8]: https://github.com/hal/foundation/compare/v0.6.7...v0.6.8
[0.6.7]: https://github.com/hal/foundation/compare/v0.6.6...v0.6.7
[0.6.6]: https://github.com/hal/foundation/compare/v0.6.5...v0.6.6
[0.6.5]: https://github.com/hal/foundation/compare/v0.6.4...v0.6.5
[0.6.4]: https://github.com/hal/foundation/compare/v0.6.3...v0.6.4
[0.6.3]: https://github.com/hal/foundation/compare/v0.6.2...v0.6.3
[0.6.2]: https://github.com/hal/foundation/compare/v0.6.1...v0.6.2
[0.6.1]: https://github.com/hal/foundation/compare/v0.6.0...v0.6.1
[0.6.0]: https://github.com/hal/foundation/compare/v0.5.0...v0.6.0
[0.5.0]: https://github.com/hal/foundation/compare/v0.4.0...v0.5.0
[0.4.0]: https://github.com/hal/foundation/compare/v0.3.8...v0.4.0
[0.3.8]: https://github.com/hal/foundation/compare/v0.3.7...v0.3.8
[0.3.7]: https://github.com/hal/foundation/compare/v0.3.6...v0.3.7
[0.3.6]: https://github.com/hal/foundation/compare/v0.3.5...v0.3.6
[0.3.5]: https://github.com/hal/foundation/compare/v0.3.4...v0.3.5
[0.3.4]: https://github.com/hal/foundation/compare/v0.3.3...v0.3.4
[0.3.3]: https://github.com/hal/foundation/compare/v0.3.2...v0.3.3
[0.3.2]: https://github.com/hal/foundation/compare/v0.3.1...v0.3.2
[0.3.1]: https://github.com/hal/foundation/compare/v0.3.0...v0.3.1
[0.3.0]: https://github.com/hal/foundation/compare/v0.2.7...v0.3.0
[0.2.7]: https://github.com/hal/foundation/compare/v0.2.6...v0.2.7
[0.2.6]: https://github.com/hal/foundation/compare/v0.2.5...v0.2.6
[0.2.5]: https://github.com/hal/foundation/compare/v0.2.4...v0.2.5
[0.2.4]: https://github.com/hal/foundation/compare/v0.2.3...v0.2.4
[0.2.3]: https://github.com/hal/foundation/compare/v0.2.2...v0.2.3
[0.2.2]: https://github.com/hal/foundation/compare/v0.2.1...v0.2.2
[0.2.1]: https://github.com/hal/foundation/compare/v0.2.0...v0.2.1
[0.2.0]: https://github.com/hal/foundation/compare/v0.1.2...v0.2.0
[0.1.2]: https://github.com/hal/foundation/compare/v0.1.1...v0.1.2
[0.1.1]: https://github.com/hal/foundation/compare/v0.1.0...v0.1.1
[0.1.0]: https://github.com/hal/foundation/compare/v0.0.13...v0.1.0
[0.0.13]: https://github.com/hal/foundation/compare/v0.0.12...v0.0.13
[0.0.12]: https://github.com/hal/foundation/compare/v0.0.11...v0.0.12
[0.0.11]: https://github.com/hal/foundation/compare/v0.0.10...v0.0.11
[0.0.10]: https://github.com/hal/foundation/compare/v0.0.9...v0.0.10
[0.0.9]: https://github.com/hal/foundation/compare/v0.0.8...v0.0.9
[0.0.8]: https://github.com/hal/foundation/compare/v0.0.7...v0.0.8
[0.0.7]: https://github.com/hal/foundation/compare/v0.0.6...v0.0.7
[0.0.6]: https://github.com/hal/foundation/compare/v0.0.5...v0.0.6
[0.0.5]: https://github.com/hal/foundation/compare/v0.0.4...v0.0.5
[0.0.4]: https://github.com/hal/foundation/compare/v0.0.3...v0.0.4
[0.0.3]: https://github.com/hal/foundation/compare/v0.0.2...v0.0.3
[0.0.2]: https://github.com/hal/foundation/compare/v0.0.1...v0.0.2
[0.0.1]: https://github.com/hal/foundation/compare/vTemplate...v0.0.1
