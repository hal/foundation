---
description: Run halOP in development mode with J2CL watch and the Vite dev server for fast edit-refresh cycles.
---

# Development Mode

To contribute to halOP or develop features locally, run halOP in development mode. Java changes are recompiled incrementally by J2CL, and HTML/CSS changes are served by the Vite dev server with hot module replacement.

## Prerequisites

- JDK 21 or later
- Maven 3.9.9 or later
- Node.js and [pnpm](https://pnpm.io/) — the pnpm version is pinned in the `packageManager` field of `op/console/package.json`
- A WildFly server whose management interface allows `http://localhost:1234` as a CORS origin. [wado](../editions/halop.md#quick-start-with-wado) sets this up for you.

## Start the Development Processes

Development mode requires two processes running simultaneously.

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
pnpm install
pnpm run watch
```

This opens a browser at http://localhost:1234.

## Workflow

- **Java changes:** detected by J2CL; refresh the browser manually to load them
- **HTML/CSS changes:** detected by Vite and applied automatically via HMR

To build the console for other targets, see [Building](./building.md).

To check for text that isn't translated, switch the console to the pseudo-locale `en-XA`; see [Internationalization](./i18n.md#pseudo-locale).
