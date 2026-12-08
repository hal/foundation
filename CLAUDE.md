# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

HAL Foundation is the codebase for the next major version of the HAL management console for WildFly/JBoss. It produces two editions:

- **halOP** (HAL On Premise) — successor to the current HAL console, ships with WildFly or runs standalone
- **halOS** (HAL On OpenShift) — not yet implemented

Java source is compiled to JavaScript via J2CL, bundled with Vite, and optionally packaged in a Quarkus HTTP server for standalone deployment.

## Build Commands

```bash
# Full build with tests and checks
mvn clean verify

# Build halOP (most common during development)
mvn clean verify -P op

# Build standalone (production)
mvn install -P op,standalone

# Build Galleon feature pack (production)
mvn install -P op,feature-pack

# Build test suite
mvn package -P op,test-suite

# Quick build (skip tests and checks)
mvn install -P quick-build

# Native binary (requires GraalVM)
mvn install -P op,standalone,native -Dquarkus.native.container-build=false

# Run a single test class
mvn test -pl <module> -Dtest=<TestClassName>

# Run a single test method
mvn test -pl <module> -Dtest=<TestClassName>#<methodName>
```

## Maven Profiles

The build uses Maven profiles at three levels: the root `pom.xml` sets J2CL/environment **properties**, `op/pom.xml` activates **modules**, and `op/console/pom.xml` runs the right **Vite build** and **assembly**. Profile IDs are consistent across levels so a single `-P` flag cascades through all three.

### Edition Profiles

| Profile | Purpose |
|---|---|
| `op` | Activates the `op/` module tree (halOP edition) |
| `os` | Activates the `os/` module tree (halOS edition — not yet implemented) |

These are independent module activators and can be combined (the release build uses both).

### Packaging Profiles

Each requires `op` as a prerequisite. They are mutually exclusive for local development, but the release build activates all of them together.

| Profile | Purpose | J2CL Mode |
|---|---|---|
| `standalone` | Builds the Quarkus standalone server | `ADVANCED` (production) |
| `feature-pack` | Builds the Galleon feature pack + WildFly subsystem; sets `environment.base=/halop` | `ADVANCED` (production) |
| `test-suite` | Builds the test-suite Quarkus server (Docker-based) | `BUNDLE_JAR` (development) |

### Modifier Profiles

These are additive and can be combined with the packaging profiles above.

| Profile | Defined in | Purpose |
|---|---|---|
| `format` | root `pom.xml` | Auto-formats source files (editorconfig, import sort, license headers) |
| `check` | root `pom.xml` | Validates source files (enforcer, editorconfig, import sort, license, checkstyle) |
| `native` | `op/standalone/pom.xml` | GraalVM native image build (requires `-P op,standalone,native`) |
| `jbang` | `op/standalone/pom.xml` | Uber-JAR packaging for JBang execution |
| `quick-build` | root `pom.xml` | Skips tests and npm (also activatable via `-Dquickly`) |
| `release` | root `pom.xml`, `bom/pom.xml` | Source/Javadoc JARs, GPG signing, Central publishing |

### Common Profile Combinations

```bash
mvn verify                                  # Code modules only (no edition)
mvn compile -P op                           # Compile halOP (CI verification)
mvn install -P op,standalone                # Standalone server (JVM)
mvn install -P op,standalone,native         # Standalone server (native binary)
mvn install -P op,feature-pack              # Galleon feature pack
mvn package -P op,test-suite                # Test suite container
mvn install -P quick-build                  # Fast build, skip everything
mvn process-sources -P format,op            # Auto-format halOP sources
mvn process-sources -P check,op             # Validate halOP sources
mvn deploy -P op,feature-pack,standalone,jbang,os,release  # Full release
```

## Galleon Provisioning

After building the feature pack, provision a WildFly server with the HAL console using the Galleon CLI:

```bash
galleon.sh provision op/feature-pack/target/provision.xml --dir=/path/to/wildfly
```

The `provision.xml` in `op/feature-pack/` uses `${project.version}` for the feature pack version. During the build, Maven resource filtering produces `target/provision.xml` with the resolved version. It provisions a full default WildFly standalone server and adds the `halop` layer on top.

Start the provisioned server with `--stability=preview`.

## Development Mode

Two processes are needed simultaneously:

1. **J2CL watch** (Java → JS compilation): `mvn compile j2cl:watch -P op`
   Wait for `Build Complete: ready for browser refresh`
2. **Vite dev server** (HTML/CSS bundling): `cd op/console && pnpm run watch`
   Opens browser at http://localhost:1234

Java changes require manual browser refresh. HTML/CSS changes auto-reload via Vite HMR.

## Code Formatting & Validation

Formatting and validation plugins are **opt-in** — they do not run during normal builds. Use the `format` and `check` profiles or the wrapper scripts:

```bash
./format.sh    # Auto-format all sources (license headers, editorconfig, imports)
./check.sh     # Check all sources without modifying
mvn process-sources -P format,op   # Auto-format halOP sources only
mvn process-sources -P check,op    # Validate halOP sources only
```

Enforced by: maven-enforcer-plugin (Maven/JDK version), Checkstyle (WildFly ruleset), license-maven-plugin (Apache 2.0 headers), editorconfig-maven-plugin, impsort-maven-plugin (import ordering).

Style: 4-space indent, UTF-8, max line length 128, LF line endings.

## Architecture

**Dependency Injection**: Crysknife CDI (Jakarta CDI-compatible, works with J2CL). Uses `@ApplicationScoped`, `@Inject` annotations.

**Bootstrap Flow** (`op/console`): Sequential initialization via Elemento Flow — SetLogLevel → LoadSettings → LoadMessages → SelectEndpoint → SingleSignOnSupport → ReadEnvironment → ReadHostNames → FindDomainController → ReadStability → LoadRunAs → SetTitle. `LoadSettings` runs first so `LoadMessages` can use the locale setting; the run-as role is loaded later by `LoadRunAs`, so the DMR bootstrap steps run without it.

**UI Framework**: PatternFly Java bindings over PatternFly 6 components, with Elemento for DOM abstraction.

**Data Layer**: DMR operations for WildFly management API communication. PouchDB-based local database for caching. Async/Promise-based API pattern throughout.

**Model Graph Tools (MGT)**: The `mgt` module integrates with the MGT sidecar container — a Neo4j-backed service that indexes the WildFly management model. Provides REST client, DTOs, availability events, catalog search, and endpoint management. `ModelGraphConnection` is the single owner of MGT availability: `ping()` probes the MGT container and dispatches `ModelGraphAvailabilityEvent` whenever availability changes (the first ping always dispatches). No other class dispatches this event; components depending on availability listen to it instead of caching `available()`.

**Internationalization (i18n)**: The `safehtml` module provides the `SafeHtml` type and a DOMPurify-backed `Sanitizer` for cleaning untrusted HTML against a caller-defined allow-list (see ADR `0002-safehtml-type-dompurify-sanitizer.md`). The `i18n` module provides `@MessageBundle`/`@Message`, `Catalog`, `Locales`, and `RichText` (a narrow allow-list: tags `b`, `strong`, `em`, `code`, `br`, `a`; attributes `href`, `target`; `href` restricted to http(s) and relative URLs; no data or ARIA attributes). The `i18n-processor` module is an annotation processor that generates each bundle's `XImpl` plus per-module English fragments at compile time, validating syntax, arguments against parameters, numbered arguments, the ICU apostrophe trap, ICU syntax `intl-messageformat` cannot format (choice, simple types other than number/date/time), and allowed parameter/return types; `org.jboss.hal.i18n.tool.Fragments`/`MergeEnglish` assemble the fragments into `target/i18n/en.json` during the `op/console` build. English is compiled in and needs no network request; other locales are message catalogs (JSON files under `src/i18n`) fetched at runtime and formatted with `intl-messageformat` (ICU MessageFormat) — see ADR `0001-runtime-icu-message-catalog.md`. `LoadMessages` is the bootstrap step that loads the catalog for the requested locale (cookie, else browser language, with fallback to English) right after `LoadSettings`.

**Key Services**:
- `Dispatcher` — executes DMR operations against WildFly
- `MetadataRepository` — stores WildFly management model metadata
- `StatementContext` — resolves placeholders in resource addresses
- `CrudOperations` — abstract CRUD layer over DMR
- `Notifications` — event-driven notification system
- `ModelGraphConnection` — checks MGT sidecar availability via REST ping
- `ModelGraphCatalog` — faceted search over the WildFly management model via MGT

## Issue Tracker

Issues are tracked in GitHub: https://github.com/hal/foundation/issues

## Agent skills

### Issue tracker

Issues tracked in GitHub Issues (hal/foundation) via `gh` CLI. See `docs/agents/issue-tracker.md`.

### Triage labels

Default label vocabulary: needs-triage, needs-info, ready-for-agent, ready-for-human, wontfix. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context layout (one `GLOSSARY.md` + `docs/adr/` at repo root). See `docs/agents/domain.md`.
