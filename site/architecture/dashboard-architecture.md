---
description: Card-based dashboard architecture — independent cards with their own data loading, auto-refresh, and fault isolation.
---

# Dashboard Architecture

## What It Does

The dashboard is the console's landing page — a card-based layout that gives you a quick summary of key WildFly information at a glance. Each card highlights a specific aspect of the running server: status, runtime metrics, deployments, and more. Some cards appear in every operation mode, while others show up only on standalone servers or when a specific subsystem is available. See the [features section](../features/dashboard.md) for what each card shows.

## How It Works

### Card Architecture

Each dashboard card is an independent component. It fetches its own data via DMR operations, renders as a PatternFly card, and manages its own loading and error states. This independence brings three benefits:

- **Asynchronous loading** — each card loads without blocking others
- **Fault isolation** — a failure in one card doesn't prevent the rest from rendering
- **Responsive layout** — cards are placed in a PatternFly grid and wrap based on viewport size

### Card Abstraction

All cards implement the package-private `DashboardCard` interface in `org.jboss.hal.op.dashboard`:

```java
interface DashboardCard extends IsElement<HTMLElement> {

    void refresh();

    default CardActions refreshActions() {
        return cardActions()
                .add(button().plain().icon(rotateRight()).onClick((e, c) -> refresh()));
    }
}
```

`refresh()` fetches the current data from the management interface and updates the card. Cards that offer a manual refresh add `refreshActions()` to their header.

### Card Assembly

Cards are plain classes, not CDI beans. `DashboardPage` instantiates them directly, passing in the services they need (`Dispatcher`, `StatementContext`, `MetadataRepository`, …), and arranges them in a grid. The layout depends on the operation mode:

- **Standalone** — Overview, Status, Runtime, Log, Deployments, and Documentation. The Health card is added if `/subsystem=microprofile-health-smallrye` exists; the page checks this in a data loader (`DashboardPage.checkHealth()`) before rendering.
- **Domain** — Overview, Status, Runtime, Deployments, and Documentation.

Adding a card means writing a new `DashboardCard` implementation and placing it in the grid in `DashboardPage`.

### Auto-Refresh

Cards that show live data also implement the `AutoRefresh` mixin. It defines the refresh `interval()` in milliseconds and the `autoRefresh()` logic, and provides `startAutoRefresh()` / `stopAutoRefresh()` on top of `setInterval` / `clearInterval`.

| Card     | Interval | What is refreshed             |
| -------- | -------- | ----------------------------- |
| Overview | 10 s     | Uptime                        |
| Status   | 5 s      | Status labels                 |
| Runtime  | 1.5 s    | Heap memory and thread charts |

These cards also implement Elemento's `Attachable` and stop their timer in `detach()`, so no timers keep running once you leave the dashboard.

### Error Handling

Cards handle errors within their own boundary, typically by showing an empty state. For example, the Log card shows a "Log file not found" empty state with an action to choose a different log file if `server.log` can't be read. No single card's error blocks the others from rendering.

## Current State & Open Work

The dashboard is implemented with the card set described above.

Open work is tracked in [#71](https://github.com/hal/foundation/issues/71):

- Refine the card set based on community feedback (`help wanted` label)
- Support domain mode in the Deployments card, and add domain-specific cards (e.g., host and server status, server group health)
- Card customization (pin/unpin, hide/show, reorder)
- Card drilldown (clicking a card navigates to detailed views)
