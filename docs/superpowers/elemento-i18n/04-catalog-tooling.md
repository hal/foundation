TITLE: i18n: catalog tooling: English catalog merge and reusable catalog validation

Part of #UMBRELLA. Depends on SUB-3.

## Goal

Give apps two build-time tools:
- Merge all English fragments on the classpath into one `en.json` for translators. It is generated and never committed.
- A reusable validator, for app tests or the build, that checks translation catalogs against the fragments.

Starting point: hal/foundation `i18n-processor/.../tool/` (`Fragments`, `Fragment`, `MergeEnglish`, wired via `exec-maven-plugin` in `op/console/pom.xml`) and `op/console/.../CatalogFilesTest` (with fixtures under `src/test/resources/i18n-fixtures/`).

## Scope

- `Fragments.load(ClassLoader)` reads `file:` and `jar:` URLs (enumerating jar entries, lesson 8) and fails on duplicate bundle names.
- The English merge produces deterministic output: sorted keys, UTF-8, created directories. Decide its form: exec main, Maven plugin, or another option (umbrella question 7).
- A catalog validator API. Per catalog it checks:
  - orphaned keys
  - ICU syntax and arguments, using the processor's validator
  - non-string values (report them, don't crash)

  It reports missing translations without failing.
- Optional: generate the pseudo-locale `en-XA` (umbrella question 9).

## Acceptance

- Fixture tests prove each check fires (orphaned key, invalid translation, non-string value, duplicate bundle).
- The sample (SUB-5) uses both tools in its build.
