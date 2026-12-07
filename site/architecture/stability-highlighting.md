---
description: How the console decides whether to highlight a stability level — the highlightStability() checks in Environment and how nested chains are evaluated.
---

# Stability Highlighting

This page describes how the console implements [stability level highlighting](../features/stability.md). All decisions are made by two methods in `org.jboss.hal.env.Environment`.

## Server-Level Banner

`Environment.highlightStability()` compares the server's stability level with the stability level the console was built with. The built-in level is passed at build time using the system property `environment.stability` and defaults to `community`. The banner is shown if the server's level is above `community` **and** greater than or equal to the built-in level.

## Per-Item Labels

`Environment.highlightStability(Stability stability, Stability... dependentStabilities)` decides whether an item gets a stability label. The arguments mirror the hierarchy of the management model, from outermost to innermost:

```java
highlightStability(resourceStability)
highlightStability(resourceStability, attributeStability)
highlightStability(resourceStability, operationStability)
highlightStability(resourceStability, operationStability, parameterStability)
highlightStability(resourceStability, capabilityStability)
```

### Single item

An item is highlighted if all of the following are true:

1. Its stability level is not `null`
2. Its order is greater than `community` (the constant `LOWEST_LEVEL_WITHOUT_HIGHLIGHT`)
3. Its order is greater than or equal to the server's order

### Nested chain

For a nested item, the result is determined by **the last item in the chain**. It must satisfy rules 1 and 2, and its order must be greater than or equal to the order of **every** preceding level — the server, the resource, the operation, and so on.

For example, `highlightStability(preview, default)` on a `community` server — a `default` attribute inside a `preview` resource — returns `false`. The attribute fails rule 2, even though the resource itself would be highlighted.

Likewise, `highlightStability(default, community)` — a `community` attribute inside a `default` resource — returns `false` on any server: the `community` level never passes rule 2, so the chain comparison doesn't matter.

## Where Labels Are Rendered

The `StabilityLabel` component in the `ui` module renders the label with the PatternFly color and icon for each level. Callers check `highlightStability(...)` first and only add the label if it returns `true`.
