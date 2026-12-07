---
description: Use-case-centric administrative workflows that span multiple subsystems, such as bulk-toggling statistics across all resources.
---

# Tasks

Tasks provide a use-case-centric approach to completing complex management operations. Unlike the resource-centric views in the model browser, tasks focus on specific administrative workflows that often span multiple subsystems and resources.

![Tasks overview page listing available administrative workflows with icons and summaries](../media/screenshots/tasks.png)

## Concept

Many administrative operations require configuring attributes across different subsystems or resources. For example, enabling statistics might involve touching datasources, messaging, transactions, and other subsystems. Tasks bring these scattered configuration points together into a single workflow, making it faster to complete common administrative actions.

## Example: Statistics-Enabled Task

The **statistics-enabled task** shows how tasks work in practice. Many WildFly resources define a `statistics-enabled` attribute to control whether runtime statistics are collected for that resource. Manually finding and configuring all these attributes across datasources, messaging queues, web subsystems, and other components would be time-consuming and error-prone.

The statistics-enabled task consolidates all resources that define this attribute into a single view. You can:

- See which resources currently have statistics enabled or disabled
- Filter the list to find specific resource types
- Bulk-modify the `statistics-enabled` attribute across selected resources
- Assign existing expressions or create new expressions (if supported by the resource)

This single task replaces what would otherwise require navigating through dozens of resource pages and manually toggling attributes.

## Extensibility

Subsystems and custom modules can contribute their own tasks for domain-specific workflows. Tasks are CDI beans discovered at build time, so a new task needs no registration code. See the [Task Framework](../architecture/task-framework.md) for how to implement one.
