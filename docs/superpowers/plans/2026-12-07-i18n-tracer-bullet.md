# i18n Tracer Bullet Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the i18n infrastructure (`safehtml`, `i18n`, `i18n-processor`, catalog loading in `op/console`) and prove it end to end with real messages in the UI.

**Architecture:** Message bundles are `@MessageBundle` interfaces with English ICU text in `@Message`. An annotation processor generates implementations with English compiled in, calling a static `Catalog` that formats with `intl-messageformat` in the browser and ICU4J on the JVM. `op/console` loads per-locale JSON catalogs through Vite during bootstrap. HTML from messages is typed as `SafeHtml` and sanitized by DOMPurify.

**Tech Stack:** Java 21, J2CL (j2cl-maven-plugin 0.24.3, Turbine), Crysknife, Elemento 2.7.0, gwt-safehtml, DOMPurify, FormatJS `intl-messageformat` 12.2.1, ICU4J 79.1, Vite (vite-plus), JUnit 6, compile-testing 0.24.0.

**Spec:** GitHub #508 (scope + acceptance criteria), #506 (decisions and message rules), `docs/adr/0001-runtime-icu-message-catalog.md`, `docs/adr/0002-safehtml-type-dompurify-sanitizer.md`, `GLOSSARY.md`.

## Global Constraints

- Build commands use `-Dquickly` for compile-only checks; full checks use `mvn verify -P op` and `mvn install -P op,standalone`.
- Every new file gets the Apache 2.0 license header (`./format.sh` adds it); style: 4-space indent, max line 128, LF.
- Versions (root `pom.xml` properties): `version.elemento` = `2.7.0`, `version.icu4j` = `79.1`, `version.compile.testing` = `0.24.0`, `version.truth` = `1.4.5`, `version.gson` = `2.15.0`, `version.exec.plugin` = `3.8.0`. npm: `intl-messageformat` = `12.2.1`.
- New modules are registered in root `pom.xml` `<modules>` and in `bom/pom.xml`. `safehtml` and `i18n` use parent `hal-fnd-code-parent`; `i18n-processor` uses parent `hal-fnd-parent` (JVM-only, like `build-config`).
- Message key = `<BundleSimpleName>.<methodName>`. Translation files: flat JSON `{"<key>": "<ICU text>"}` in `op/console/src/i18n/<locale>.json`.
- Allowed message parameter types: `String`, `int`, `long`, `double`, any `enum`. Numbers are passed to the formatter as `Double`, enums as `name()`.
- Allowed message return types: `String` (plain text) and `org.gwtproject.safehtml.shared.SafeHtml` (rich-text message).
- `i18n` rich-text allow-list: tags `b`, `strong`, `em`, `code`, `br`, `a`; attributes `href`, `target`. Nothing else.
- The processor runs under Turbine: it may write resources and sources, and must never read from `StandardLocation.SOURCE_PATH`.
- Only `org.jboss.hal.safehtml.GwtIncompatible` marks JVM-only code; J2CL strips every member annotated with an annotation of that simple name.
- Bundles are accessed only through their static accessor in this issue; `@Inject` support for bundles is out of scope until a use case needs it.

## Review Focus

1. **Odd locale values** (cookie `de_AT`, `DE`, empty string, `zz-ZZ`, browser `en-US`): resolution never throws and falls back to English. Pinned by `LocalesTest` (Task 2).
2. **Hostile arguments in rich-text messages** (`<img src=x onerror=alert(1)>`, `"` in a URL argument): arguments are HTML-escaped before formatting. Pinned by `GeneratedImplTest.escapesArgumentsOfRichTextMessages` (Task 3).
3. **Hostile translations** (`<img src=x onerror=…>`, `<a href="javascript:…">`, `style=`) in a catalog: stripped by the allow-list in the browser. Pinned by the manual check in Task 7, step 4 (DOMPurify only runs in JS).
4. **Catalog load failure** (404, malformed JSON, network error): bootstrap continues in English and a warning notification appears. Pinned by the manual check in Task 7, step 5.
5. **ADVANCED renaming** of JSON keys or `intl-messageformat` options: translations silently missing in production builds only. Pinned by the ADVANCED check in Task 7, step 3.

---

### Task 1: `safehtml` module (DOMPurify + `Sanitizer`), JVM/J2CL split

Proves the `@GwtIncompatible` pattern every later task relies on.

**Files:**
- Create: `safehtml/pom.xml` (artifact `hal-fnd-safehtml`; deps `gwt-safehtml`, `elemental2-core`, `jsinterop-annotations` via code-parent defaults)
- Create: `safehtml/src/main/java/org/jboss/hal/safehtml/GwtIncompatible.java`, `Sanitizer.java`, `package-info.java`
- Move (git mv, change package to `org.jboss.hal.safehtml`): `ui/src/main/java/org/jboss/hal/ui/DOMPurify.java`, `DOMPurifyConfig.java`, `dompurify.js`
- Create: `safehtml/src/main/resources/META-INF/externs/safehtml.externs.js` (the DOMPurify part cut from `ui/src/main/resources/META-INF/externs/ui.externs.js`)
- Modify: `ui/pom.xml` (depend on `hal-fnd-safehtml`), `ui/src/main/java/org/jboss/hal/ui/Marked.java`, `ui/src/main/java/org/jboss/hal/ui/package-info.java`, root `pom.xml`, `bom/pom.xml`
- Test: `safehtml/src/test/java/org/jboss/hal/safehtml/SanitizerTest.java`

**Interfaces:**
- Produces: `@interface GwtIncompatible` (`@Retention(CLASS)`, targets `TYPE, METHOD, FIELD, CONSTRUCTOR`); `final class Sanitizer` with `static SafeHtml sanitize(String html)` and `static SafeHtml sanitize(String html, DOMPurifyConfig config)`; `DOMPurify`, `DOMPurifyConfig` unchanged apart from the package.
- Produces: `Marked.parseAndPurify(...)` / `parseInlineAndPurify(...)` (all four overloads) now return `SafeHtml`.

- [ ] **Step 1: Write the failing test** `SanitizerTest.returnsInputUnchangedOnJvm`: `assertEquals("<b>x</b>", Sanitizer.sanitize("<b>x</b>").asString())`, and the same for the two-argument overload with `null` config.
- [ ] **Step 2: Run** `mvn test -pl safehtml -am -Dtest=SanitizerTest -Dsurefire.failIfNoSpecifiedTests=false` → FAIL (module/class missing).
- [ ] **Step 3: Implement** `Sanitizer`. JS path: `SafeHtmlUtils.fromTrustedString(DOMPurify.sanitize(html[, config]))`. JVM path without DOMPurify: a `@GwtIncompatible private static final boolean JVM = true;` field next to a non-annotated `private static boolean jvm()` would not compile in J2CL, so use this shape:
  ```java
  private static Function<String, String> purifier = DOMPurify::sanitize;
  @GwtIncompatible private static final boolean JVM_INSTALLED = installJvm();
  @GwtIncompatible private static boolean installJvm() { purifier = html -> html; return true; }
  ```
  (`purifier` is declared first, so on the JVM the initializer overrides it; J2CL strips both annotated members.) The config overload follows the same pattern with a `BiFunction`.
- [ ] **Step 4: Run** the test → PASS.
- [ ] **Step 5: Move DOMPurify, update `Marked` and `ui`**, register the module in the root `pom.xml` and `bom/pom.xml`, and run `mvn install -Dquickly -P op` → BUILD SUCCESS.
- [ ] **Step 6: Verify J2CL stripping:** `grep -l installJvm op/console/target/console/*.bundle.js` → no output, and `grep -l sanitize op/console/target/console/*hal-fnd-safehtml*` → one file.
- [ ] **Step 7: Commit** `feat: add safehtml module with DOMPurify and Sanitizer returning SafeHtml (#508)`

### Task 2: `i18n` runtime module

**Files:**
- Create: `i18n/pom.xml` (artifact `hal-fnd-i18n`; deps `hal-fnd-safehtml`, `elemento-logger`; `icu4j` scope `provided`)
- Create in `i18n/src/main/java/org/jboss/hal/i18n/`: `MessageBundle.java`, `Message.java`, `Catalog.java`, `Translations.java`, `Formatter.java`, `JsFormatter.java`, `IcuFormatter.java`, `IntlMessageFormat.java`, `Locales.java`, `RichText.java`, `package-info.java`
- Create: `i18n/src/main/resources/META-INF/externs/i18n.externs.js`
- Modify: root `pom.xml` (module, version properties), `bom/pom.xml`, `code-parent/pom.xml` (add `com.ibm.icu:icu4j:${version.icu4j}` with scope `test` to the default `<dependencies>`, so JVM tests of every module can format messages)
- Test: `i18n/src/test/java/org/jboss/hal/i18n/CatalogTest.java`, `LocalesTest.java`

**Interfaces:**
- Consumes: `org.jboss.hal.safehtml.GwtIncompatible` (Task 1).
- Produces:
  - `@interface MessageBundle` (`@Target(TYPE)`, `@Retention(CLASS)`), `@interface Message { String value(); }` (`@Target(METHOD)`, `@Retention(CLASS)`)
  - `record Translations(String locale, Map<String, String> messages)`
  - `final class Catalog`: `static void install(List<Translations> chain)` (most specific first; replaces the previous chain), `static void reset()`, `static String locale()` (first locale in the chain, `"en"` if empty), `static String format(String key, String english, Map<String, Object> args)`
  - `interface Formatter { String format(String pattern, String locale, Map<String, Object> args); }`, throwing `IllegalArgumentException` for an invalid pattern
  - `final class Locales`: `static List<String> resolve(String requested, Collection<String> available)` returning the available locales to load, most specific first, never containing `"en"`
  - `final class RichText`: `static SafeHtml sanitize(String html)`, which sanitizes with the `i18n` allow-list in JS and returns the input unchanged on the JVM (Task 1 pattern, so no native `DOMPurifyConfig` is created in JVM tests)

- [ ] **Step 1: Write failing tests**
  - `LocalesTest`: `resolve("de-AT", Set.of("de"))` → `["de"]`; `resolve("de-AT", Set.of("de-AT", "de"))` → `["de-AT", "de"]`; `resolve("de_AT", Set.of("de-AT"))` → `["de-AT"]`; `resolve("DE", Set.of("de"))` → `["de"]`; `resolve("fr", Set.of("de"))` → `[]`; `resolve("en-US", Set.of("de"))` → `[]`; `resolve("", Set.of("de"))` → `[]`; `resolve(null, Set.of("de"))` → `[]`; `resolve("zz-ZZ", Set.of())` → `[]`.
  - `CatalogTest` (calls `Catalog.reset()` in `@BeforeEach`):
    - `formatsEnglishWithoutTranslations`: `format("B.count", "{count, plural, one {# item} other {# items}}", Map.of("count", 3d))` → `"3 items"`
    - `usesMostSpecificTranslation`: chain `de-AT {B.x: "Servus"}`, `de {B.x: "Hallo"}` → `"Servus"`
    - `fallsBackToParentLocale`: chain `de-AT {}`, `de {B.x: "Hallo"}` → `"Hallo"`
    - `fallsBackToEnglishWhenMissing`: chain `de {}` → the English text
    - `fallsBackToEnglishWhenTranslationIsBroken`: chain `de {B.x: "{count, plural, one {"}` → the English text
    - `returnsKeyWhenEnglishIsBroken`: `format("B.x", "{oops", Map.of())` → `"B.x"`
    - `usesLocaleRulesForPlurals`: chain `pl {B.n: "{n, plural, one {# plik} few {# pliki} many {# plików} other {# pliku}}"}`, `Map.of("n", 22d)` → `"22 pliki"`
    - `localeIsEnglishByDefault`: `Catalog.locale()` → `"en"`
- [ ] **Step 2: Run** `mvn test -pl i18n -am` → FAIL (classes missing).
- [ ] **Step 3: Implement.**
  - `Catalog` keeps `private static Formatter formatter = new JsFormatter();` and installs `IcuFormatter` on the JVM with the Task 1 pattern (`@GwtIncompatible` field + method). `IcuFormatter` is annotated `@GwtIncompatible` at class level and uses `com.ibm.icu.text.MessageFormat(pattern, ULocale.forLanguageTag(locale)).format(args)`.
  - `format()` tries each `Translations` in chain order (on `IllegalArgumentException`: log a warning with key and locale, try the next one), then English with locale `"en"` (on `IllegalArgumentException`: log an error and return the key).
  - `JsFormatter` converts the `Map` to a `JsPropertyMap` and caches `IntlMessageFormat` instances by `locale + '\u0000' + pattern`. It constructs them with the options `JsPropertyMap.of("ignoreTag", true)` and turns JS errors into `IllegalArgumentException`.
  - `IntlMessageFormat`: `@JsType(isNative = true, namespace = GLOBAL)` with the constructor `(String message, String locales, JsPropertyMap<Object> formats, JsPropertyMap<Object> options)` and `native Object format(JsPropertyMap<Object> values)`. Externs declare `IntlMessageFormat` (constructor with 4 optional params, `prototype.format`) so ADVANCED doesn't rename `format` or `ignoreTag`.
  - `Locales.resolve` normalizes `_` to `-` and compares case-insensitively. For `lang-REGION` it tries the full tag, then `lang`. `en` and anything starting with `en-` resolves to `[]`.
  - `RichText` builds the `DOMPurifyConfig` (`ALLOWED_TAGS = [b, strong, em, code, br, a]`, `ALLOWED_ATTR = [href, target]`) lazily inside its JS path and calls `Sanitizer.sanitize(html, config)`.
- [ ] **Step 4: Run** `mvn test -pl i18n -am` → PASS.
- [ ] **Step 5: Register the module** (root `pom.xml`, `bom/pom.xml`, `code-parent` ICU4J test dependency) and run `mvn install -Dquickly` → BUILD SUCCESS.
- [ ] **Step 6: Commit** `feat: add i18n runtime with Catalog, locale resolution and intl-messageformat binding (#508)`

### Task 3: `i18n-processor` (code generation, fragments, validation)

**Files:**
- Create: `i18n-processor/pom.xml` (artifact `hal-fnd-i18n-processor`, parent `hal-fnd-parent`; deps `hal-fnd-i18n` (for the annotation types), `icu4j`, `gson`; test: `junit-jupiter`, `compile-testing`, `truth`)
- Create in `i18n-processor/src/main/java/org/jboss/hal/i18n/processor/`: `MessageBundleProcessor.java`, `BundleModel.java`, `MessageModel.java`, `MessageValidator.java`, `ImplWriter.java`, `FragmentWriter.java`
- Create: `i18n-processor/src/main/resources/META-INF/services/javax.annotation.processing.Processor`
- Modify: root `pom.xml`, `bom/pom.xml`
- Test: `i18n-processor/src/test/java/org/jboss/hal/i18n/processor/MessageBundleProcessorTest.java`, `MessageValidatorTest.java`, `GeneratedImplTest.java`

**Interfaces:**
- Consumes: `MessageBundle`, `Message`, `Catalog.format(String, String, Map<String, Object>)`, `RichText.sanitize(String)` (Task 2).
- Produces:
  - Generated class `<Bundle>Impl` in the bundle's package: `public final class <Bundle>Impl implements <Bundle>` with `public static final <Bundle> INSTANCE`, a private constructor, and one method per message.
    - `String` methods return `Catalog.format(KEY, ENGLISH, args)`.
    - `SafeHtml` methods return `RichText.sanitize(Catalog.format(KEY, ENGLISH, escapedArgs))`, where every `String` argument is passed through `SafeHtmlUtils.htmlEscape`.
    - `args` is `Map.of(...)` with `int`/`long` cast to `double`, `double` as is, and `enum` as `name()`.
  - Fragment resource `META-INF/hal-i18n/<Bundle>.json` (written to `CLASS_OUTPUT`): `{"bundle": "<Bundle>", "messages": {"<method>": {"text": "<english>", "description": "<javadoc, trimmed>", "arguments": ["<name>", …]}}}`
  - `final class MessageValidator`, public for reuse by Task 6:
    - `static List<String> validate(String text, Collection<String> expectedArguments)`: an empty list means valid; otherwise human-readable problems
    - `static Set<String> arguments(String text)`, using ICU4J `MessagePattern` with `ARG_NAME` parts

- [ ] **Step 1: Write failing tests**
  - `MessageValidatorTest`:
    - `acceptsPlainText` (`"Save"`, `[]`) → no problems
    - `acceptsPlural` (`"{count, plural, one {# item} other {# items}}"`, `[count]`) → no problems
    - `rejectsSyntaxError` (`"{count, plural, one {"`) → 1 problem containing `"syntax"`
    - `rejectsUnknownArgument` (`"Hi {name}"`, `[]`) → a problem naming `name`
    - `rejectsUnusedParameter` (`"Hi"`, `[name]`) → a problem naming `name`
    - `rejectsApostropheBeforeBrace` (`"Discard '{name}'?"`, `[name]`) → a problem containing `"apostrophe"`
    - `acceptsDoubledApostrophe` (`"Discard ''{name}''?"`, `[name]`) → no problems
  - `MessageBundleProcessorTest` (compile-testing, `javac().withProcessors(new MessageBundleProcessor())`):
    - `generatesImplAndFragment`: a bundle with `save()` and a `SafeHtml remove(String name)`; compilation succeeds, `generatedSourceFile("test.TestMessagesImpl")` exists, and `generatedFile(CLASS_OUTPUT, "", "META-INF/hal-i18n/TestMessages.json")` contains `"save"`, `"Save"`, and the Javadoc text
    - `failsWithoutJavadoc` → error containing `"Javadoc"`
    - `failsOnUnsupportedParameterType` (a `java.util.Date` parameter) → error containing `"parameter type"`
    - `failsOnUnsupportedReturnType` (`int`) → error containing `"return type"`
    - `failsOnInvalidIcu` → error containing `"syntax"`
    - `failsOnMethodWithoutMessage` (abstract method without `@Message`) → error containing `"@Message"`
    - `ignoresStaticAccessor`: `static TestMessages testMsg() { return TestMessagesImpl.INSTANCE; }` → compiles
    - `failsOnNonInterface` (a class annotated `@MessageBundle`) → error containing `"interface"`
  - `GeneratedImplTest` compiles and loads the generated impl for a test bundle through compile-testing's class output and calls it on the JVM (ICU4J is on the test classpath):
    - `formatsPluralWithIntParameter`: `count(int)` with 1 → `"1 item"`
    - `passesEnumAsName`: `state(State)` with `{state, select, RUNNING {up} other {down}}` and `RUNNING` → `"up"`
    - `escapesArgumentsOfRichTextMessages`: `remove(String name)` with `"Remove <b>{name}</b>?"` and the argument `"<img src=x onerror=alert(1)>"` → `asString()` equals `"Remove <b>&lt;img src=x onerror=alert(1)&gt;</b>?"`
- [ ] **Step 2: Run** `mvn test -pl i18n-processor -am` → FAIL.
- [ ] **Step 3: Implement** the processor, `@SupportedAnnotationTypes("org.jboss.hal.i18n.MessageBundle")`, latest supported source version.
  - Validation errors go through `Messager` on the offending element and generate nothing for that bundle.
  - Write the impl with `Filer.createSourceFile` and the fragment with `Filer.createResource(CLASS_OUTPUT, "", "META-INF/hal-i18n/<Bundle>.json")`, using Gson with pretty printing.
  - The Javadoc comes from `Elements.getDocComment`. Missing or blank is an error.
- [ ] **Step 4: Run** `mvn test -pl i18n-processor -am` → PASS.
- [ ] **Step 5: Commit** `feat: add i18n annotation processor generating bundles, fragments and validation (#508)`

### Task 4: `ResourceMessages` in `resources`, housekeeping, and the Turbine check

This is the first real use of the processor inside the J2CL build: the riskiest integration point.

**Files:**
- Delete: `resources/src/main/java/org/jboss/hal/resources/L10nBundle.java`, `L10nBundle_en.properties`
- Modify: `resources/pom.xml` (remove both `org.treblereel.j2cl.processors` deps; add `hal-fnd-i18n` and `hal-fnd-i18n-processor` with scope `provided`)
- Create: `resources/src/main/java/org/jboss/hal/resources/ResourceMessages.java`
- Modify: root `pom.xml` (`version.elemento` → `2.7.0`)
- Modify: `ui/src/main/java/org/jboss/hal/ui/filter/ItemCount.java`, `ui/src/main/java/org/jboss/hal/ui/resource/shell/ResourceDataToolbar.java`, `ui/src/main/java/org/jboss/hal/ui/resource/shell/ResourceList.java`, `ui/src/main/java/org/jboss/hal/ui/resource/table/AttributesToolbar.java`, `ui/src/main/java/org/jboss/hal/ui/resource/table/OperationsToolbar.java`, `op/console/src/main/java/org/jboss/hal/op/task/statistics/ResourcesSection.java`
- Modify: `ui/pom.xml` (add `hal-fnd-i18n-processor` with scope `provided`, so later `ui` bundles are processed)
- Test: `ui/src/test/java/org/jboss/hal/ui/filter/ItemCountTest.java`

**Interfaces:**
- Consumes: Task 2 annotations, Task 3 generated `ResourceMessagesImpl`.
- Produces:
  - `@MessageBundle public interface ResourceMessages` with `static ResourceMessages resourceMsg()` and, each with Javadoc:
    - `@Message("Save") String save()`
    - `@Message("Cancel") String cancel()`
    - `@Message("{count, plural, one {# attribute} other {# attributes}}") String attributes(int count)`
    - `@Message("{visible} / {total, plural, one {# attribute} other {# attributes}}") String attributesFiltered(int visible, int total)`
    - the same pair for `resources` (`resource`/`resources`) and `operations` (`operation`/`operations`)
  - `ItemCount`: a new factory `itemCount(ObservableValue<Integer> visible, ObservableValue<Integer> total, IntFunction<String> all, BiFunction<Integer, Integer, String> filtered)`. The text logic moves into a package-private `static String text(int visible, int total, IntFunction<String> all, BiFunction<Integer, Integer, String> filtered)` (the constructor creates DOM, so tests can't instantiate `ItemCount` on the JVM). The old `(…, String singular, String plural)` factory stays, `@Deprecated`, with a comment that it goes away in #510/#511 (still used by `AliasManager`).

- [ ] **Step 1: Write the failing test** `ItemCountTest`: `ItemCount.text(3, 3, resourceMsg()::attributes, resourceMsg()::attributesFiltered)` → `"3 attributes"`; `text(1, 1, …)` → `"1 attribute"`; `text(2, 5, …)` → `"2 / 5 attributes"`.
- [ ] **Step 2: Run** `mvn test -pl ui -am -Dtest=ItemCountTest -Dsurefire.failIfNoSpecifiedTests=false` → FAIL.
- [ ] **Step 3: Implement** `ResourceMessages`, the new `ItemCount` factory, and the five call sites (attributes ×2, resources ×2, operations ×1). Use `resourceMsg().save()` / `cancel()` in `ResourceDataToolbar` lines 207/211. Delete the stub and bump Elemento.
- [ ] **Step 4: Run** the test → PASS.
- [ ] **Step 5: Turbine check.** Run `mvn install -P op` (BUNDLE_JAR, runs the processor under Turbine) → BUILD SUCCESS. If it fails with an `IllegalArgumentException` from `TurbineFiler`, switch the fragment writer to the location Turbine supports and add a processor test for it. Then `ls op/console/target/console/*hal-fnd-resources*` → one bundle file containing `ResourceMessagesImpl`.
- [ ] **Step 6: Commit** `feat: add ResourceMessages and use it for item counts and toolbar labels (#508)`

### Task 5: Catalog loading in `op/console`

**Files:**
- Modify: `op/console/package.json` (dependency `"intl-messageformat": "12.2.1"`, add `--only intl-messageformat` to `sbom`), `op/console/src/web/main.js`
- Create: `op/console/src/i18n/.gitkeep`
- Create: `op/console/src/main/java/org/jboss/hal/op/bootstrap/I18nHost.java`, `LoadMessages.java`, `BootstrapMessages.java`
- Create: `op/console/src/main/resources/META-INF/externs/console.externs.js` (or extend the existing console externs if the module has one)
- Modify: `op/console/pom.xml` (add `hal-fnd-i18n`; `hal-fnd-i18n-processor` with scope `provided`), `Bootstrap.java`, `LoadSettings.java`, `BootstrapErrorElement.java`, `op/console/src/main/java/org/jboss/hal/op/Main.java`

**Interfaces:**
- Consumes: `Locales.resolve`, `Catalog.install`, `Translations` (Task 2); `Settings.locale().baseName`; `Notifications.send(Notification.warning(String, String))`.
- Produces:
  - `main.js` sets two globals before loading `console.js`:
    ```js
    import { IntlMessageFormat } from "intl-messageformat";
    const catalogs = import.meta.glob("../i18n/*.json", { import: "default" });
    window.IntlMessageFormat = IntlMessageFormat;
    window.halI18n = {
        locales: Object.keys(catalogs).map((path) => path.slice("../i18n/".length, -".json".length)),
        load: (locale) => catalogs[`../i18n/${locale}.json`](),
    };
    ```
  - `I18nHost`: `@JsType(isNative = true, namespace = GLOBAL, name = "halI18n")` with `static String[] locales` and `static Promise<JsPropertyMap<String>> load(String locale)`. Externs declare `halI18n.locales` and `halI18n.load`.
  - `LoadMessages implements Task<FlowContext>` with `static final String FAILED_LOCALE = "i18n.failedLocale"`.
    - Resolves `settings.locale().baseName` against `I18nHost.locales` and sets `document.documentElement.lang` to the first resolved locale (else `"en"`).
    - Loads every resolved catalog with `Promise.all` and calls `Catalog.install(...)` in resolution order.
    - On rejection: logs a warning, sets `FAILED_LOCALE` to the requested locale, keeps English, and still resolves the context (bootstrap never fails because of translations).
  - `@MessageBundle public interface BootstrapMessages` with `static BootstrapMessages bootstrapMsg()`, and with Javadoc:
    - plain: the five titles from `BootstrapErrorElement` lines 69–79 (fix "Not an valid" to "Not a valid management interface") and `selectManagementInterface()` ("Select management interface")
    - rich text (`SafeHtml`), one per failure:
      - `noEndpointSpecified(String parameter)`: `"You have not specified a value for parameter <code>{parameter}</code>.<br>You must specify a URL of a management interface or the name of a saved management interface."`
      - `noEndpointFound(String name)`: `"The management interface <code>{name}</code> was not found."`
      - `notAnEndpoint(String url)`: `"The management interface <a href=\"{url}\" target=\"_blank\">{url}</a> is not a valid management interface."`
      - `networkError(String url)`: `"A network error occurred while accessing <a href=\"{url}\" target=\"_blank\">{url}</a>."`
      - `unknownError()`: `"An unknown error occurred."` (plain)
    - notification: `translationsUnavailable()` ("Translations not available") and `translationsUnavailableDescription(String locale)` ("The translations for {locale} could not be loaded. The console is shown in English.")

- [ ] **Step 1: Write the failing test** `op/console/src/test/java/org/jboss/hal/op/bootstrap/BootstrapMessagesTest.java`:
  - `notAnEndpointEscapesUrl`: `bootstrapMsg().notAnEndpoint("http://x\"><script>").asString()` contains `&quot;&gt;&lt;script&gt;` and no `<script>`
  - `noEndpointFoundWrapsName`: `bootstrapMsg().noEndpointFound("prod").asString()` → `"The management interface <code>prod</code> was not found."`
- [ ] **Step 2: Run** `mvn test -pl op/console -am -P op -Dtest=BootstrapMessagesTest -Dsurefire.failIfNoSpecifiedTests=false` → FAIL.
- [ ] **Step 3: Implement.**
  - `Bootstrap.run()` order: `SetLogLevel, LoadSettings, LoadMessages, SelectEndpoint, SingleSignOnSupport, ReadEnvironment, ReadHostNames, FindDomainController, ReadStability, SetTitle`. Update the class Javadoc and `CLAUDE.md` "Bootstrap Flow".
  - `LoadSettings`: `settings.load(LOCALE, null)`, so `Settings.locale()` falls back to `navigator.language`.
  - `BootstrapErrorElement.details()` renders each rich-text message with `.html(bootstrapMsg().…(error.data()))` inside `p()`; keep `pre().text(error.data())` for `UNKNOWN`.
  - `Main.init()` passes the context to `afterBootstrap(FlowContext)`, which sends `Notification.warning(bootstrapMsg().translationsUnavailable(), bootstrapMsg().translationsUnavailableDescription(locale))` when `context.get(LoadMessages.FAILED_LOCALE)` is non-null.
- [ ] **Step 4: Run** the test → PASS. Then `cd op/console && pnpm install` and `mvn install -P op` → BUILD SUCCESS.
- [ ] **Step 5: Commit** `feat: load message catalogs at bootstrap and translate bootstrap errors (#508)`

### Task 6: Generated `en.json` and catalog validation test

**Files:**
- Create: `i18n-processor/src/main/java/org/jboss/hal/i18n/tool/Fragments.java`, `MergeEnglish.java`
- Modify: `op/console/pom.xml` (`exec-maven-plugin` `java` goal in phase `process-classes`, main class `org.jboss.hal.i18n.tool.MergeEnglish`, `classpathScope` `compile`, argument `${project.build.directory}/i18n/en.json`; `hal-fnd-i18n-processor` must also be on the plugin's classpath, so add it as a plugin dependency)
- Test: `i18n-processor/src/test/java/org/jboss/hal/i18n/tool/FragmentsTest.java`, `op/console/src/test/java/org/jboss/hal/op/i18n/CatalogFilesTest.java`

**Interfaces:**
- Consumes: the fragment format and `MessageValidator.validate(String, Collection<String>)` (Task 3).
- Produces:
  - `final class Fragments`: `static Map<String, Fragment> load(ClassLoader loader)`, keyed by message key, reading every `META-INF/hal-i18n/*.json` through `loader.getResources("META-INF/hal-i18n")` (directory and jar entries). It throws `IllegalStateException` when two fragments declare the same bundle simple name.
  - `record Fragment(String key, String text, String description, List<String> arguments)`
  - `MergeEnglish.main(String[] args)` writes `{"<key>": "<text>"}`, sorted by key, to `args[0]`.

- [ ] **Step 1: Write failing tests**
  - `FragmentsTest`:
    - `loadsFragmentsFromClasspath`: a test resource `META-INF/hal-i18n/TestMessages.json` → key `TestMessages.save` with text `"Save"`
    - `rejectsDuplicateBundleNames`: two class-path roots that both contain `TestMessages.json` → `IllegalStateException`
  - `CatalogFilesTest` loads `Fragments.load(getClass().getClassLoader())` and every `*.json` in `Path.of("src/i18n")` (relative to the module directory, Surefire's working directory) and asserts, per file:
    - `noOrphanedKeys`: every key exists in the fragments
    - `translationsAreValid`: `MessageValidator.validate(translation, fragment.arguments())` is empty
    - It prints (doesn't fail on) the keys with missing translations.
- [ ] **Step 2: Run** `mvn test -pl i18n-processor -Dtest=FragmentsTest` → FAIL.
- [ ] **Step 3: Implement** `Fragments` and `MergeEnglish`, wire `exec-maven-plugin`, and add `CatalogFilesTest`.
- [ ] **Step 4: Run** `mvn verify -P op -pl op/console -am` → PASS, and `op/console/target/i18n/en.json` contains `"ResourceMessages.save": "Save"` and `"BootstrapMessages.noEndpointFound"`.
- [ ] **Step 5: Commit** `feat: generate English catalog and validate translation files (#508)`

### Task 7: Documentation and end-to-end verification

**Files:**
- Modify: `CONTRIBUTING.md` (section "How to add a message": create or extend a `@MessageBundle`, required Javadoc, ICU syntax incl. the apostrophe rule, `SafeHtml` for rich text, the static accessor, where translations go), `CLAUDE.md` (architecture: `safehtml`, `i18n`, `i18n-processor`, `LoadMessages`), `CHANGELOG.md` (entries under the existing `[Unreleased]` heading only)

- [ ] **Step 1: Write the docs** listed above.
- [ ] **Step 2: Dev mode check.** Run `mvn compile j2cl:watch -P op` and `cd op/console && pnpm run watch`. Create an uncommitted `op/console/src/i18n/de.json` with `"ResourceMessages.save": "Speichern"`, `"ResourceMessages.attributes": "{count, plural, one {# Attribut} other {# Attribute}}"`, and `"BootstrapMessages.noEndpointFound": "Die Management-Schnittstelle <code>{name}</code> wurde nicht gefunden."`. Set the locale cookie to `de` and reload. Expected: German label, German item count, `<html lang="de">`. With an unknown endpoint name in the URL, the German bootstrap error renders the name in `<code>`.
- [ ] **Step 3: ADVANCED check.** `mvn install -P op,standalone` with the same `de.json`, start the standalone server, and repeat step 2 → same results (no renamed keys or options).
- [ ] **Step 4: Hostile translation check.** Change the German `noEndpointFound` to `"<img src=x onerror=alert(1)><a href=\"javascript:alert(2)\">x</a> {name}"` → no alert, no `<img>` in the DOM, and the link has no `href`.
- [ ] **Step 5: Failure check.** Make `de.json` invalid JSON → the console starts in English and shows the "Translations not available" warning. Set the cookie to `fr` → English, no warning.
- [ ] **Step 6: Delete** `de.json` and run `mvn verify -P op` → BUILD SUCCESS.
- [ ] **Step 7: Commit** `docs: describe how to add messages and the i18n modules (#508)`
