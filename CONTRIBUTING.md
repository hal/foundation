First off, thank you for considering contributing to HAL foundation. It's people like you that make HAL such a great tool. HAL foundation is an open source project, and we love to receive contributions from our community — you! There are many ways to contribute, from writing tutorials or blog posts, improving the documentation, submitting bug reports and feature requests or writing code which can be incorporated into HAL foundation itself.

We expect all contributors and users to follow our [Code of Conduct](https://github.com/hal/.github/blob/main/CODE_OF_CONDUCT.md) when communicating through project channels. These include, but are not limited to: chat, issues, code. See also the [organization-wide contributing guide](https://github.com/hal/.github/blob/main/CONTRIBUTING.md), the [governance](https://github.com/hal/.github/blob/main/GOVERNANCE.md), and the [security policy](https://github.com/hal/.github/blob/main/SECURITY.md).

All recent development happens in the branch `main`.

# Legal

All original contributions to HAL are licensed under the [Apache License, version 2.0](https://www.apache.org/licenses/LICENSE-2.0), or, if another license is specified as governing the file or directory being modified, such other license.

All contributions are subject to the [Developer Certificate of Origin (DCO)](https://developercertificate.org/). The DCO text is also included verbatim in the [dco.txt](https://github.com/hal/.github/blob/main/dco.txt) file. By submitting a pull request, you agree to the DCO.

# One time setup

## Create a GitHub account

If you don't have one already, head to https://github.com/

## Fork HAL foundation

Fork https://github.com/hal/foundation into your GitHub account.

## Clone your newly forked repository onto your local machine

```bash
git clone git@github.com:[your username]/foundation.git
cd foundation
```

## Add a remote reference to upstream

This makes it easy to pull down changes in the project over time

```bash
git remote add upstream git://github.com/hal/foundation.git
```

# Development Process

This is the typical process you would follow to submit any changes to HAL foundation.

## Pulling updates from upstream

```bash
git pull --rebase upstream main
```

> Note that --rebase will automatically move your local commits, if you have
> any, on top of the latest branch you pull from.
> If you don't have any commits it is safe to leave off, but for safety it
> doesn't hurt to use it each time just in case you have a commit you've
> forgotten about!

## Discuss your planned changes (if you want feedback)

 * HAL Issue Tracker - https://issues.jboss.org/browse/HAL
 * Zulip - https://wildfly.zulipchat.com/#narrow/stream/174373-hal

## Create a simple topic branch to isolate your work (recommended)

```bash
git checkout -b my_cool_feature
```

## Make the changes

Make whatever code changes, including new tests to verify your change, are necessary and ensure that the build and tests pass. Make sure your code changes apply to the rules defined in [build-config](build-config/src/main/resources/etc). This should happen automatically, but you can also execute the `./format.sh` and `./check.sh` scripts manually before submitting your changes.

```bash
mvn clean verify
```

> If you're making non code changes, the above step is not required.

## Commit changes

Add whichever files were changed into 'staging' before performing a commit:

```bash
git commit
```

## Rebase changes against main

Once all your commits for the issue have been made against your local topic branch, we need to rebase it against branch main in upstream to ensure that your commits are added on top of the current state of main. This will make it easier to incorporate your changes into the main branch, especially if there has been any significant time passed since you rebased at the beginning.

```bash
git pull --rebase upstream main
```

## Push to your repo

Now that you've sync'd your topic branch with upstream, it's time to push it to your GitHub repo.

```bash
git push origin my_cool_feature
```

## Getting your changes merged into upstream, a pull request

Now your updates are in your GitHub repo, you will need to notify the project that you have code/docs for inclusion.

 * Send a pull request, by clicking the pull request link while in your repository fork
 * After review a maintainer will merge your pull request, update/resolve associated issues, and reply when complete
 * Lastly, switch back to branch main from your topic branch and pull the updates

```bash
git checkout main
git pull upstream main
```

 * You may also choose to update your origin on GitHub as well

```bash
git push origin
```

## Some tips

Here are some tips on increasing the chance that your pull request is accepted:

 * Write a [good commit message](https://tbaggery.com/2008/04/19/a-note-about-git-commit-messages.html)
 * Include tests that fail without your code, and pass with it

# How to add a message

User-facing text in halOP goes through a **message bundle** — a typed Java interface annotated with `@MessageBundle`, with one `@Message`-annotated method per text. halOP uses [Elemento i18n](https://elemento-java.github.io/i18n.html): the `elemento-i18n-processor` annotation processor generates the implementation (`XImpl`) and an English fragment at compile time; see `resources/src/main/java/org/jboss/hal/resources/ResourceMessages.java` and `op/console/src/main/java/org/jboss/hal/op/bootstrap/BootstrapMessages.java` for examples.

## Create or extend a bundle

Pick an existing bundle if your text belongs to the same module or feature, otherwise create a new interface:

```java
@MessageBundle(namespace = "hal")
public interface MyMessages {

    /** @return the singleton instance of this bundle. */
    static MyMessages myMsg() {
        return MyMessagesImpl.INSTANCE;
    }

    /** Label for the button that starts the export. */
    @Message("Export")
    String export();
}
```

All halOP bundles use the namespace `hal`. A bundle's simple name must be unique within it (it becomes part of every message key, `hal.Interface.method`). Every `@Message` method **requires a Javadoc comment** describing when the text is shown — the processor fails the build if it's missing.

## Module wiring (pom.xml)

A module that declares message bundles needs, in addition to its own dependencies:

```xml
<dependency>
    <groupId>org.jboss.elemento</groupId>
    <artifactId>elemento-i18n</artifactId>
</dependency>
<dependency>
    <groupId>org.jboss.elemento</groupId>
    <artifactId>elemento-i18n-processor</artifactId>
    <scope>provided</scope>
</dependency>
```

plus `<proc>full</proc>` on `maven-compiler-plugin`. See `resources/pom.xml` for an example. JVM tests that format messages need `icu4j`, which `code-parent` adds with test scope.

## ICU message syntax

Message text uses [ICU MessageFormat](https://unicode-org.github.io/icu/userguide/format_parse/messages/), formatted at runtime by `intl-messageformat`. Parameters are declared as method arguments and referenced by name in `{braces}`:

```java
/** Count of attributes, shown when all attributes are visible. */
@Message("{count, plural, one {# attribute} other {# attributes}}")
String attributes(int count);
```

**The apostrophe trap:** in ICU syntax, a single `'` immediately before a `{` (or inside certain constructs) escapes the following text instead of being printed literally. Write `''` for a literal apostrophe next to a brace, or use a typographic quote (`’`) instead. The processor's build-time validation flags this.

**Supported syntax:** `intl-messageformat` supports only part of ICU4J's syntax. Use `plural`, `select`, `selectordinal`, and simple `number`, `date` and `time` arguments. The processor rejects `choice` and other simple argument types such as `spellout`, `ordinal` and `duration`.

## Rich-text messages (`SafeHtml`)

A message whose text contains inline markup (bold, emphasis, code, line breaks, links) is a **rich-text message** and must declare `SafeHtml` as its return type, not `String`:

```java
/** Body text shown when the named management interface was not found in storage. */
@Message("The management interface <code>{name}</code> was not found.")
SafeHtml noEndpointFound(String name);
```

The generated implementation escapes every argument and sanitizes the formatted result against Elemento's rich-text allow-list (tags `b`, `strong`, `em`, `code`, `br`, `a`; attributes `href`, `target`; `href` only with `http:`, `https:` or relative URLs; no data or ARIA attributes) before wrapping it as `SafeHtml`, so untrusted argument values (and untrusted translations) can't inject markup or executable content such as `<img onerror>` or `javascript:` links.

## The static accessor

Every bundle exposes a `static` accessor method (`myMsg()` above) returning the generated singleton (`MyMessagesImpl.INSTANCE`). Call sites use the accessor, e.g. `myMsg().export()`, rather than referencing the generated `XImpl` class directly.

## Where translations go

English is compiled into the generated code and needs no network request. Translations for other locales are plain JSON files under `src/i18n/<locale>.json` (e.g. `op/console/src/i18n/de.json`), keyed by message key (`hal.Interface.method`). PatternFly Java's texts use the `pfj` namespace and are translated in the same files:

```json
{
  "hal.ResourceMessages.save": "Speichern",
  "hal.ResourceMessages.attributes": "{count, plural, one {# Attribut} other {# Attribute}}"
}
```

The `validate-catalogs` goal of `elemento-i18n-maven-plugin` validates every file under `op/console/src/i18n` during the `op/console` build: every key must exist (no orphans) and every translation must be a valid ICU pattern for its message's parameters. `merge-english` writes all English texts (including `pfj.*`) to `op/console/target/i18n/en.json` and `en.arb` for translators. The console picks a locale from the `locale` setting (cookie), falling back to the browser language and then English; a missing or invalid catalog keeps the console in English and shows a "Translations not available" notification.

## Pseudo-locale

To find text that doesn't come from a message bundle, run the console in the pseudo-locale `en-XA`. It shows every message accented, padded by about 30% and in brackets, e.g. `[Šéŕṽéŕ ŕéšţåŕţ ~~~~~]`:

- Text that still shows up as plain English is hard-coded (or comes from the server, see below).
- Cut-off brackets show where a text is truncated.

Development builds (`mvn compile j2cl:watch -P op`, `mvn package -P op,test-suite`, or any build without the `standalone` and `feature-pack` profiles) write `op/console/target/i18n/en-XA.json`, and the Vite dev server and the test-suite build make it available as locale `en-XA`. Production builds (`standalone`, `feature-pack`) never contain it.

To switch to the pseudo-locale, set the `locale` setting in the browser console and reload:

```js
document.cookie = "hal-cookie-locale=en-XA; path=/";
```

Delete the cookie (or set it to `en`) to switch back. Some text is expected to stay plain English: values and descriptions from the management model (resource and attribute names, attribute descriptions, labels generated from attribute names), server messages such as `failure-description`, and product names.

# Issues

HAL uses JIRA to manage issues. All issues can be found [here](https://issues.redhat.com/projects/HAL/issues).

To create a new issue, comment on an existing issue, or assign an issue to yourself, you'll need to first [create a JIRA account](https://issues.redhat.com/).

## Good First Issues

Want to contribute to HAL foundation but aren't quite sure where to start? Check out our issues with the `good-first-issue` label. These are a triaged set of issues that are great for getting started on our project. These can be found [here](https://issues.redhat.com/issues/?filter=12402986).

Once you have selected an issue you'd like to work on, make sure it's not already assigned to someone else. To assign an issue to yourself, simply click on "Start Progress". This will automatically assign the issue to you.
