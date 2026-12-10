TITLE: i18n: sample application exercising every i18n feature (PoC)

Part of #UMBRELLA. Depends on SUB-1 to SUB-4.

## Goal

A new sample under `samples/` that serves as the proof of concept and the living documentation for Elemento i18n, built and checked in BUNDLE_JAR and Closure ADVANCED.

## Scope

- At least two bundles, in two modules if that's practical, to exercise fragment merging and the validator, with English plus at least `de` (including a regional `de-AT` fallback case).
- Messages covering:
  - plain text
  - arguments of every type
  - `plural` (with `#`), `select` over an enum, `selectordinal`
  - `number`/`date`/`time`
  - escaped apostrophes
  - rich text (`<b>`, `<code>`, `<a href>`)
  - more than 10 arguments
- A locale switcher (reload with the new locale) and a visible "translations failed" state.
- A test page or test mode for hostile translations: `<img onerror>`, `javascript:`/`mailto:` links, `data-*`/`aria-*` attributes. All must be stripped, while http(s) and relative links survive.
- Robustness: malformed locale tags (`de_AT`, `""`, `!!`), unsupported locale, and a failed catalog fetch.
- The build runs the English merge and the catalog validation.
- A README explaining how to add a message, the ICU rules (apostrophes, supported syntax) and how translations are added.

## Acceptance

All of the above is verified in the browser in ADVANCED mode, with notes or screenshots in the PR. No console errors from ADVANCED renaming.
