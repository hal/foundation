TITLE: i18n: annotation processor generating bundles, fragments and build-time validation

Part of #UMBRELLA. Depends on SUB-2 and #424.

## Goal

For every `@MessageBundle` interface, generate the implementation with English compiled in, plus a per-module English fragment. Reject anything that would break at runtime or in translation.

Starting point: hal/foundation `i18n-processor/`: `MessageBundleProcessor`, `ImplWriter` (Palantir JavaPoet), `FragmentWriter`, `MessageValidator`, plus their tests (compile-testing, and `GeneratedImplTest`, which runs the generated code).

## Scope

- Generated `XImpl`:
  - `INSTANCE` and a private constructor.
  - `Catalog.format("X.method", english, args)`.
  - Numbers as `(double)`, enums as `name()`.
  - `Map.of` for up to 10 arguments, `Map.ofEntries` above that.
  - SafeHtml messages escape every String argument and sanitize.
- Fragment `META-INF/<prefix>/X.json` with `bundle` and `messages.<key>.{text, description, arguments}`. The description is the method Javadoc; consider stripping `@param`/`@return` tags.
- Validation (umbrella "build-time validation" plus lesson 4), each with a test:
  - ICU syntax
  - unknown and unused arguments
  - numbered arguments
  - the apostrophe trap
  - `choice`/`spellout`/`ordinal`/`duration` rejected
  - parameter and return types
  - required Javadoc
  - top-level interfaces only, with no super-interfaces
- Turbine-safe: write only, never read `SOURCE_PATH`. Verify it in a J2CL build (the sample).
- Packaging that doesn't force `provided` icu4j or `<proc>full</proc>` on consumers (lesson 5), or at least documents it clearly.
- Optional, from halOP's deferred list: a documented null contract for String arguments, and rejecting String-typed `select` selectors in SafeHtml messages.

## Acceptance

- compile-testing coverage for every validation rule.
- Generated code runs on the JVM (ICU4J) and in J2CL BUNDLE_JAR and ADVANCED (sample).
