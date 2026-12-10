---
status: accepted
---

# SafeHtml as the HTML type, DOMPurify as the only sanitizer

HTML that may enter the DOM is always typed as GWT `SafeHtml`, and HTML from untrusted sources (translations, Markdown) is cleaned only by DOMPurify, whose output is wrapped as `SafeHtml`. Both live in a dedicated `safehtml` module that `i18n` and `ui` depend on. They look like duplicates but do different jobs: `SafeHtml` marks HTML as trusted and covers escaping and trusted constants (and Elemento's API requires it), while DOMPurify cleans HTML that isn't trusted.

## Considered Options

- **Drop `SafeHtml`.** Rejected: Elemento's `html(SafeHtml)` API expects it, and we'd lose the type-level distinction between text and HTML.
- **Drop DOMPurify, use gwt-safehtml's `SimpleHtmlSanitizer`.** Rejected: a fixed tag list with no attributes and no configuration can't express the allow-lists we need (e.g. `<a href>` with restricted URLs).

## Consequences

- `safehtml` stays generic: it provides `Sanitizer.sanitize(html[, config])` returning `SafeHtml`. Each caller defines its own **allow-list** (`i18n` a narrow one for rich-text messages, `Marked` a broader one for Markdown).
- Rich-text messages return `SafeHtml`. The generated code escapes arguments and sanitizes the formatted message, so a message can't reach `innerHTML` unescaped.
- Existing `SafeHtmlUtils.htmlEscape` and `fromSafeConstant` calls stay as they are.

## Update 2026-12-10: implementation moved to Elemento

halOP's `safehtml` module has been replaced by `elemento-safehtml` (Elemento 2.8), which keeps the same design: `Sanitizer.sanitize(html[, config])` returns `SafeHtml`, and each caller defines its own allow-list with `SanitizerConfig`. The rich-text allow-list for messages is now part of `elemento-i18n`. DOMPurify is no longer bundled in halOP: the npm package `@elemento-java/i18n` (via `@elemento-java/safehtml`) sets up the `DOMPurify` global.
