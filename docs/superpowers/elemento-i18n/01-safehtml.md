TITLE: i18n: safehtml module, DOMPurify sanitizer returning SafeHtml

Part of #UMBRELLA.

## Goal

A small, generic module that cleans untrusted HTML and returns it as `SafeHtml`, ready for Elemento's `html(SafeHtml)`. Callers define their own **allow-list**. Rich-text messages (SUB-2) use a narrow one; a Markdown renderer would use a broader one.

Starting point: hal/foundation `safehtml/` (`Sanitizer`, `DOMPurifyConfig`, the bundled `dompurify.js`, `safehtml.externs.js`, `GwtIncompatible`) and ADR 0002.

## Scope

- `Sanitizer.sanitize(String html[, config])` → `SafeHtml`.
- A typed config covering at least:
  - `ALLOWED_TAGS`, `ALLOWED_ATTR`
  - `ALLOW_DATA_ATTR`, `ALLOW_ARIA_ATTR`
  - `ALLOWED_URI_REGEXP` (a real JS `RegExp`)
  - `ALLOW_UNKNOWN_PROTOCOLS`
- Externs for every config key, so Closure ADVANCED doesn't rename them.
- JVM split for unit tests (`@GwtIncompatible`). It's documented as **tests only: never render SafeHtml produced on the JVM**.
- A decision on DOMPurify delivery: bundled resource or npm (umbrella question 4), and a pinned version.

## Acceptance

- Unit tests for the config builder.
- In the sample (SUB-5), verified in ADVANCED: `<img onerror>`, `javascript:`/`mailto:` hrefs and `data-*`/`aria-*` attributes are stripped, and http(s)/relative links survive.
- No dependency on i18n. The module is usable on its own.
