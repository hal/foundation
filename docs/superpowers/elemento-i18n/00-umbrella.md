TITLE: i18n: typed message bundles with ICU MessageFormat

## Goal

Give Elemento a clean, robust, generic i18n solution for J2CL apps. Apps declare typed Java **message bundles**. English text is compiled in, translations are loaded at runtime as JSON **message catalogs**, and messages are formatted with ICU MessageFormat. Apps (halOP, PatternFly Java, any Elemento app) use it without writing their own glue code. An Elemento sample exercises every feature and serves as the proof of concept.

## Proven in halOP

halOP (hal/foundation) built and shipped this as a tracer bullet:
- hal/foundation#506 (umbrella and decisions)
- hal/foundation#508 (tracer bullet)
- hal/foundation#515 (merged PR)

The decisions behind it:
- [ADR 0001: runtime ICU message catalog instead of Closure messages](https://github.com/hal/foundation/blob/main/docs/adr/0001-runtime-icu-message-catalog.md)
- [ADR 0002: SafeHtml as the HTML type, DOMPurify as the only sanitizer](https://github.com/hal/foundation/blob/main/docs/adr/0002-safehtml-type-dompurify-sanitizer.md)

It was verified in the browser in BUNDLE_JAR and in Closure ADVANCED mode: German labels and plurals, rich text, hostile translations, locale fallback and failure handling.

The code to start from (copy and adapt, don't depend on it) is in hal/foundation `main`:
- `safehtml/`: `Sanitizer` (DOMPurify → `SafeHtml`), `GwtIncompatible`, the bundled `dompurify.js`, `DOMPurifyConfig`, externs.
- `i18n/`: `@MessageBundle`, `@Message`, `Catalog`, `Translations`, `Locales`, `RichText`, the `IntlMessageFormat` binding, the JS and ICU4J formatters, externs.
- `i18n-processor/`: `MessageBundleProcessor`, `ImplWriter` (Palantir JavaPoet), `FragmentWriter`, `MessageValidator`, plus `tool/` (`Fragments`, `MergeEnglish`).
- halOP integration, which stays in HAL: `op/console/src/web/main.js`, `op/console/.../bootstrap/LoadMessages.java`, `I18nHost.java`, `CatalogFilesTest.java`.

## How it works today (halOP)

```text
@MessageBundle interface X ──processor──► XImpl (INSTANCE; English compiled in)
  @Message("{count, plural, one {# item} other {# items}}") String items(int count);
                           ──processor──► META-INF/hal-i18n/X.json (fragment: key → English, description, arguments)
XImpl.items(n) → Catalog.format("X.items", english, {count: (double) n})
                   JS: intl-messageformat · JVM tests: ICU4J (@GwtIncompatible split)
SafeHtml messages: htmlEscape(every String argument) → format → DOMPurify (narrow allow-list) → SafeHtml
App startup: resolve locale (de-AT → de → en) → fetch catalogs → Catalog.install(...) | on failure: English + notification
Build: fragments of all modules → en.json (for translators); a JUnit test validates every catalog
```

## Decisions that carry over

- **Message key** = `<BundleSimpleName>.<method>`. There is no override, so renaming a method orphans its translations, and catalog validation catches that.
- **English compiled in**, so English users never fetch a catalog. Missing translation → parent locale → English. Broken translation → English. Unsupported locale → English, silently. Failed fetch → English, with an app-visible signal.
- **ICU MessageFormat**: `intl-messageformat` in the browser, ICU4J on the JVM (tests and build-time validation). Only syntax that **both** support is allowed. Reject `choice` and `spellout`/`ordinal`/`duration`. Allow `number`, `date`, `time`, `plural`, `select` and `selectordinal`.
- **Parameter types:** `String`, `int`, `long`, `double`, enums. Numbers cross into JS as `double`; enums as `name()`, for `select`. **Return types:** `String` (always plain text) or `SafeHtml` (a rich-text message).
- **Rich-text messages:** escape every `String` argument, format, then sanitize with DOMPurify using a narrow **allow-list**:
  - tags `b`, `strong`, `em`, `code`, `br`, `a`
  - attributes `href`, `target`
  - `ALLOW_DATA_ATTR=false`, `ALLOW_ARIA_ATTR=false`
  - `ALLOWED_URI_REGEXP` that allows only http(s) and relative URLs

  `SafeHtml` is the HTML type, and DOMPurify is the only sanitizer.
- **Build-time validation by the processor:**
  - ICU syntax
  - arguments ↔ parameters (unknown and unused)
  - numbered arguments
  - the apostrophe trap (`'{` escapes)
  - parameter and return types
  - Javadoc required on every method (it becomes the translator description)
  - top-level interfaces only, with no super-interfaces
- **Turbine:** the processor runs under the J2CL plugin's Turbine step. It may only **write** (`JavaFile.writeTo(filer)`, `createResource(CLASS_OUTPUT, …)`) and must never read `SOURCE_PATH`.
- **Static access** through a hand-written accessor on the bundle interface, e.g. `static XMessages xMsg() { return XMessagesImpl.INSTANCE; }`.

## Lessons (traps hit in halOP; each needs a test or explicit handling)

1. **`Promise.all` under J2CL:** typing the result as a Java array (`Promise<T>[]` → `T[]`) makes J2CL insert a checked array cast on a native JS array, which throws `ClassCastException`. The JVM tests can't catch this. Use an untyped native binding returning `Promise<Object[]>` (like elemento-flow's `FlowPromise`) and cast the elements one by one.
2. **`Intl.Locale` throws `RangeError`** on malformed tags (`de_AT`, `""`, `!!`). Resolve locales from raw strings, and guard every construction with a fallback to the browser language and then `en`.
3. **DOMPurify defaults are permissive:** `data-*`/`aria-*` attributes and `mailto:`/`tel:`/`ftp:` URIs pass even when `ALLOWED_ATTR` is set. They have to be turned off explicitly. The config keys need externs, or ADVANCED renames them.
4. **ICU4J accepts more than `intl-messageformat`**, so validation must reject what the browser can't format.
5. **Maven scopes:** if `icu4j` is test scope in a parent, it hides the processor's transitive icu4j and the processor fails with `NoClassDefFoundError`. Consumers needed an explicit `provided` icu4j. On JDK 23+ they also need `<proc>full</proc>`. Find a setup where consumers need neither (shade/relocate in the processor, or a self-contained processor jar).
6. **Stale `target/` resources leak into locally installed jars.** Always `mvn clean install`.
7. **JVM support:** generated code must also run on the JVM in unit tests (ICU4J formatter, identity sanitizer). Prerequisite: #423 (elemento-logger throws on the JVM). Never render `SafeHtml` produced on the JVM.
8. **Fragments in jars:** `ClassLoader.getResources("META-INF/…")` returns directory URLs. For `jar:` URLs, enumerate the jar's entries, because jars may lack directory entries.

## Stays in the app (halOP keeps these)

The bootstrap step (`LoadMessages`), how catalogs are bundled and fetched (halOP uses a Vite `import.meta.glob`), the locale source (halOP: settings cookie, then browser language), the notification on failure, and the bundles' contents.

## Open questions for the Elemento design (settle before planning)

1. Module split and names, e.g. `elemento-safehtml`, `elemento-i18n`, `elemento-i18n-processor` (+ tooling), and the package names.
2. How an app supplies catalogs and the locale without assuming Vite or a cookie: an SPI or callback for loading, a `Promise`-based `I18n.load(...)`, or keep `Catalog.install(...)` low-level?
3. Allow-list: fixed default plus per-bundle or global override?
4. DOMPurify: bundled as a resource, as halOP does today, or an npm peer dependency? Externs strategy.
5. GWT support next to J2CL: processor, `@GwtIncompatible` split, resources.
6. How PatternFly Java uses it for its own strings (aria labels, "Close", pagination) without an app-level bootstrap step, and how PFJ catalogs merge with app catalogs.
7. Catalog tooling: an `en.json` merge tool (exec plugin, Maven plugin, or processor output) and a reusable catalog validator for app tests.
8. Relationship to `elemento-intl` (number, date, list and plural formatting): one module or two, and a single locale source for messages and value formatting (halOP lesson: hal/foundation#514).
9. Pseudo-locale (`en-XA`) support for finding hard-coded strings.

## Work breakdown

Prerequisites:
- [ ] #423 elemento-logger usable on the JVM
- [ ] #424 Palantir JavaPoet for processors

Sub-issues:
- [ ] SUB-1 `safehtml`: sanitizer module (DOMPurify → `SafeHtml`)
- [ ] SUB-2 `i18n` runtime: bundles API, `Catalog`, locale resolution, `intl-messageformat` binding, rich text
- [ ] SUB-3 `i18n-processor`: generated bundles, fragments, build-time validation
- [ ] SUB-4 Catalog tooling: English catalog merge and reusable catalog validation
- [ ] SUB-5 Sample: i18n PoC exercising every feature

## Afterwards (in halOP)

halOP replaces its `safehtml`, `i18n` and `i18n-processor` modules with Elemento's and resumes string extraction (hal/foundation#509–#512, #514).
