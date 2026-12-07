---
description: Card-based dashboard providing an at-a-glance overview of WildFly server status, runtime metrics, deployments, logs, and health checks.
---

# Dashboard

The dashboard provides an at-a-glance overview of key information about your WildFly server or domain. It uses a card-based layout to present essential metrics and status information in an organized, easy-to-scan format.

![Dashboard overview with server info, status, memory, threads, and deployment cards](../media/screenshots/dashboard.png)

## Cards

These cards appear in both standalone server and domain mode:

- **Overview**: Product name and version, instance name, console version, stability level, operation mode, configuration file, and uptime
- **Status**: Configuration state, running mode, server or host state, and suspend state
- **Runtime**: Host details (operating system, architecture, cores), JVM details (name, version, vendor), and live charts for heap memory and thread counts
- **Deployments**: Number and status of deployed applications (domain mode support is not implemented yet)
- **Documentation**: Links to WildFly documentation, community resources, and help channels

## Standalone-Only Cards

When connected to a standalone server, the dashboard shows two additional cards:

- **Log**: A summary of errors and warnings from the last 100 lines of `server.log`, with a link to the full log file
- **Health**: The status (UP/DOWN) of each MicroProfile Health check — shown only if the `microprofile-health-smallrye` subsystem is available

## Live Updates

The Overview, Status, and Runtime cards refresh automatically: uptime every 10 seconds, status labels every 5 seconds, and memory and thread charts every 1.5 seconds. The Deployments, Log, and Health cards have a refresh button to reload their content on demand.

The dashboard adapts to the selected theme and contrast settings, ensuring readability in any visual mode:

![Dashboard in dark theme demonstrating theme adaptation across all cards](../media/screenshots/dashboard-dark.png)
