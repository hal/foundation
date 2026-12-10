TITLE: i18n: runtime: message bundles API, Catalog, locale resolution, ICU formatting

Part of #UMBRELLA. Depends on SUB-1 and #423.

## Goal

The runtime that generated bundles (SUB-3) call. It formats ICU messages from the installed message catalogs and falls back to the compiled-in English.

Starting point: hal/foundation `i18n/`:
- `@MessageBundle`, `@Message`
- `Catalog.install(List<Translations>)` / `reset()` / `locale()` / `format(key, english, args)`
- the `Translations` record
- `Locales.resolve(requested, available)` (de-AT → de → en; normalizes `_` and case)
- `RichText.sanitize`
- the `IntlMessageFormat` binding, `JsFormatter` (cached, `ignoreTag: true`), `IcuFormatter` (`@GwtIncompatible`)
- externs

## Scope

- Annotations and the `Catalog` API. Revisit their shape for a library (umbrella questions 2 and 8).
- An app-facing loading API that doesn't assume Vite or a cookie: the app supplies the available locales, a loader returning a `Promise` of a catalog, and the requested locale.
  - Robust against malformed locale tags (lesson 2).
  - Robust against J2CL `Promise.all` typing (lesson 1).
  - Never fails the app: failure keeps English and reports to the caller.
- Fallback rules: missing translation → parent locale → English; broken translation → English (logged); missing English key → show the key and log an error.
- Rich text: the narrow allow-list from the umbrella, with every `String` argument escaped before formatting.
- `<html lang>` handling, or at least guidance. halOP sets it to the first resolved locale and resets it to `en` on failure.
- The `intl-messageformat` dependency (version, delivery) and externs that protect `format` and the options.

## Acceptance

- JVM unit tests: `Catalog` fallback order, `Locales.resolve` edge cases (malformed, empty, `_`, case), and the JS/ICU formatter parity cases (plural, select, selectordinal, number).
- Verified in the sample (SUB-5) in ADVANCED, including a failed load and malformed locales.
