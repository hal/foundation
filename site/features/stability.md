---
description: How the console highlights experimental and preview features in WildFly's management model using stability level labels and banners.
---

# Stability Level Highlighting

WildFly's management model assigns a stability level to every resource, attribute, operation, operation parameter, and capability. The console uses these levels to visually highlight items that are at least as unstable as the level the server is configured to run at, so administrators can see at a glance which parts of the configuration are experimental or preview.

## Stability Levels

WildFly defines four stability levels, ordered from most stable to least stable:

| Level            | Description                                                           |
| ---------------- | --------------------------------------------------------------------- |
| **default**      | Features that are part of the standard supported API                  |
| **community**    | Community-contributed features not yet part of the supported API      |
| **preview**      | Features available for evaluation that may change or be removed       |
| **experimental** | Features under active development; not recommended for production use |

## Server-Level Banner

When the connected server runs at `preview` or `experimental` stability, and at a level at least as unstable as the one the console was built with, a banner appears at the top of the page. This warns administrators that the server is running with features beyond what the console was designed for.

For example, if the console was built with `community` stability (the default) and the server is started with `--stability=preview`, the banner appears. If the server runs at `community` or `default`, no banner is shown.

## Per-Item Labels

Resources, attributes, operations, operation parameters, and capabilities get a stability label when both of the following are true:

1. The item is at `preview` or `experimental` stability. Items at `default` or `community` are considered baseline and are **never** highlighted, regardless of how the server is configured.
2. The item is at least as unstable as the server's stability level.

For nested items — an attribute of a resource, a parameter of an operation — the item must also be at least as unstable as each of its parents. A `default` attribute inside a `preview` resource therefore blends in, while the resource itself is labeled. See [Stability Highlighting internals](../architecture/stability-highlighting.md) for how the console evaluates these chains.

## Examples

The following examples use the `/subsystem=core-management/service=unstable-api-annotations` resource from WildFly 41. The resource and its `add` operation have `preview` stability; its `level` attribute has `default` stability.

**On a server running at `community` stability:**

- **Resource header**: `preview` label
- **Operation `add`**: `preview` label
- **Attribute `level`**: no label — `default` is never highlighted

The resource and its operation are flagged as a preview feature, while the `level` attribute is the stable part of an otherwise preview resource.

**On a server running at `experimental` stability:**

- **Resource header**: no label — `preview` is more stable than the server
- **Operation `add`**: no label

When the server runs at the least stable level, only `experimental` items stand out. Everything at `preview` or below is comparatively stable and doesn't need a warning.

## Summary

Whether a single, non-nested item is highlighted, by server and item stability:

|                          | Item: default | Item: community | Item: preview | Item: experimental |
| ------------------------ | ------------- | --------------- | ------------- | ------------------ |
| **Server: default**      | —             | —               | highlight     | highlight          |
| **Server: community**    | —             | —               | highlight     | highlight          |
| **Server: preview**      | —             | —               | highlight     | highlight          |
| **Server: experimental** | —             | —               | —             | highlight          |
