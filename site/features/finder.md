---
description: Multi-column finder navigation for browsing configuration, runtime, and deployment sections with URL persistence and browser history support.
---

# Finder Navigation

The console uses a **finder** — a multi-column browser — for navigating the configuration, runtime, and deployment sections. Each column represents a level in the management model hierarchy. The first column shows top-level categories, and each selection opens a new column to the right: either another list of children or a detail preview panel for the selected resource. This progressive disclosure keeps the interface uncluttered while making the full hierarchy accessible.

![Finder with multi-column navigation showing Configuration > Socket Bindings with detail preview](../media/screenshots/finder.png)

## URLs and Browser History

The finder URL reflects the current selection path, so bookmarks work naturally. Sharing a URL with a colleague takes them directly to the same finder state — the same columns, the same selection.

**Browser back and forward buttons** work within the finder. Navigating deeper into the hierarchy pushes state onto the browser history, so the back button returns to your previous selection rather than leaving the console.

## Navigation Sync

The finder selection syncs with the navigation items in the sidebar. Clicking a navigation item restores your last selection in that section, so switching between Configuration, Runtime, and Deployments remembers where you left off.
