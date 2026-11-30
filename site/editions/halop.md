---
description: halOP deployment modes — bundled with WildFly Preview, provisioned on WildFly via Galleon, standalone JVM/native server, container image, and development setup.
---

# halOP (HAL On Premise)

halOP is the on-premise edition of the HAL management console, serving as the successor to the [current HAL console](https://github.com/hal/console). It provides a modern web interface for managing WildFly and JBoss EAP servers.

## Quick Start with wado

The easiest way to get a WildFly instance ready for halOP is [wado](https://github.com/hpehl/wado) (**W**ildFly **ad**min c**o**ntainers). It runs WildFly containers with preconfigured management credentials (`admin:admin`) and allowed origins for CORS, so halOP can connect out of the box.

**Install wado:**

```bash
brew tap hpehl/tap && brew install wado
```

**Start a WildFly instance:**

```bash
wado start 42
```

This starts WildFly 42 in a container with auto-derived ports (HTTP `8420`, management `9420`) and allowed origins for halOP's standalone mode (`localhost:9090`) and development mode (`localhost:1234`).

Then connect halOP (standalone, container, or dev mode) to `http://localhost:9420`.

## Deployment Modes

halOP supports multiple deployment modes to fit different environments and use cases.

### Bundled with WildFly Preview

[WildFly Preview](https://docs.wildfly.org/wildfly-preview/) ships with halOP as a preview feature. A WildFly Preview server serves halOP at `/halop` on the HTTP management interface, while the current HAL console remains available, unchanged, at `/console`. You can try halOP without installing anything extra and always fall back to the current console.

1. Add a management user and start the server:

    ```bash
    bin/add-user.sh -u admin -p admin --silent
    bin/standalone.sh
    ```

2. Open http://localhost:9990/halop

No `--stability` flag is needed, because `preview` is the default stability level of WildFly Preview.

**How it works:**

halOP ships as a WildFly subsystem (`halop`). The subsystem registers the additional `/halop` context on the HTTP management interface, the same way the `health` and `metrics` subsystems register their contexts. Like the current console, the static console resources are served without authentication. Every management operation halOP performs goes through the `/management` endpoint and is authenticated and authorized as usual.

**Configurations:**

The `halop` subsystem is part of the default standalone configurations of WildFly Preview: `standalone.xml`, `standalone-ha.xml`, `standalone-full.xml`, `standalone-full-ha.xml`, `standalone-microprofile.xml` and `standalone-microprofile-ha.xml`.

To add halOP to an existing configuration that doesn't contain the subsystem yet, run these CLI operations on a server running at `preview` or `experimental` stability:

```
/extension=org.jboss.hal.op:add
/subsystem=halop:add
```

To provision a custom server with Galleon or Glow, use the `halop` layer. It depends only on the `management` layer.

**Disabling halOP:**

To disable halOP, remove the subsystem:

```
/subsystem=halop:remove
```

Setting `console-enabled=false` on the HTTP management interface disables the current console only, not `/halop`.

**Limitations:**

- halOP doesn't support managed domains. The subsystem isn't available in domain profiles or host configurations.
- The `/halop` context path is fixed and can't be configured.
- Deep links whose path contains a dot (for example a system property named `jboss.bind.address`) return 404 when you reload the page.

### Bundled with WildFly (Feature Pack)

To use halOP with standard WildFly, provision it on top of WildFly using the preview [feature pack](https://central.sonatype.com/artifact/org.jboss.hal/hal-op-feature-pack) and [Galleon](https://github.com/wildfly/galleon). The feature pack mounts an additional HTTP endpoint on the management interface at http://localhost:9990/halop.

**Maven Coordinates:**

```
org.jboss.hal:hal-op-feature-pack
```

**Provisioning Steps:**

1. Build or use the latest feature pack from Maven Central:

    ```bash
    mvn install -P op,feature-pack
    ```

2. Provision a WildFly server using the provided [`provision.xml`](https://github.com/hal/foundation/blob/main/op/feature-pack/provision.xml):

    ```bash
    galleon.sh provision op/feature-pack/target/provision.xml \
        --dir=$TMPDIR/wildfly \
        --stability-level=preview
    ```

3. Prepare and start the server:

    ```bash
    cd $TMPDIR/wildfly
    bin/add-user.sh -u admin -p admin --silent
    bin/standalone.sh --stability=preview
    ```

4. Open http://localhost:9990/halop

**Requirements:**

- WildFly must be started with `--stability=preview` (or `experimental`) to enable the halOP subsystem. It is rejected at the `community` and `default` levels.

### Standalone (JVM)

halOP can run as a standalone single-page application ([SPA](https://en.wikipedia.org/wiki/Single-page_application)) without being part of a WildFly installation. It starts a local web server (powered by Quarkus) and serves the console on its own. The only requirement is access to a running WildFly management interface.

**Maven Coordinates:**

```
org.jboss.hal:hal-op-standalone
```

**Default URL:** http://localhost:9090

To customize the port, use `-Dquarkus.http.port=<port>`.

#### Build from Source

```bash
mvn install -P op,standalone
java -jar op/standalone/target/quarkus-app/quarkus-run.jar
```

#### Use from Maven Central

Download and run the latest release as an Uber-Jar. Replace `<version>` with the version from the [latest release](https://github.com/hal/foundation/releases):

```bash
mvn dependency:copy -Dartifact=org.jboss.hal:hal-op-standalone:<version>:jar:runner -DoutputDirectory=.
java -jar hal-op-standalone-<version>-runner.jar
```

#### JBang

halOP can be started using [JBang](https://jbang.dev/):

```bash
# Using the JBang catalog (recommended)
jbang hal-op@hal

# Install as a command
jbang app install hal-op@hal
hal-op
```

### Standalone (Native)

halOP provides native binaries built with GraalVM for optimal startup time and memory footprint.

#### Build from Source

```bash
mvn install -P op,standalone,native
op/standalone/target/hal-op-standalone-*-runner
```

**Requirements:**

- Recent version of GraalVM installed
- See [Quarkus native image guide](https://quarkus.io/guides/building-native-image#configuring-graalvm) for setup details

#### Homebrew (macOS)

On Apple Silicon Macs, the easiest way to install the native binary is [Homebrew](https://brew.sh/):

```bash
brew install hpehl/tap/hal-op
hal-op
```

#### Use from GitHub Releases

Native binaries for Linux, macOS (Apple Silicon), and Windows are attached to every [release](https://github.com/hal/foundation/releases). Download the binary for your platform, make it executable, and run it. Replace `<version>` with the version from the [latest release](https://github.com/hal/foundation/releases):

```bash
curl -fLO https://github.com/hal/foundation/releases/download/v<version>/hal-op-<version>-macos
chmod +x hal-op-<version>-macos
./hal-op-<version>-macos
```

The macOS binary isn't signed. If you download it with a browser, macOS quarantines it and refuses to start it. Downloading with `curl` or `gh release download` avoids this. Otherwise, remove the quarantine attribute:

```bash
xattr -d com.apple.quarantine hal-op-*
```

### Container

halOP is available as a container image at [quay.io/halconsole/hal-op](https://quay.io/repository/halconsole/hal-op).

**Container Image:**

```
quay.io/halconsole/hal-op
```

**Run with Podman or Docker:**

```bash
podman run -it -p 9090:9090 quay.io/halconsole/hal-op
```

## Development Mode

To contribute to halOP or develop features locally, run halOP in development mode. This requires two processes running simultaneously:

### Process 1: J2CL Watch

Transpiles Java code to JavaScript using J2CL:

```bash
mvn compile j2cl:watch -P op
```

Wait for the message:

```
[INFO] -----  Build Complete: ready for browser refresh  -----
```

### Process 2: Vite Dev Server

Serves HTML and CSS with hot module replacement:

```bash
cd op/console
pnpm run watch
```

This opens a browser at http://localhost:1234.

**Development Workflow:**

- **Java changes:** Detected by J2CL, requires manual browser refresh
- **HTML/CSS changes:** Detected by Vite, auto-reloads via HMR

## Next Steps

- Explore the [Features](../features/overview.md) available in halOP
- Learn about the [Architecture](../architecture/overview.md) and extension points
- Set up [Model Graph Tools](../model-graph-tools/index.md) for enhanced search and model exploration