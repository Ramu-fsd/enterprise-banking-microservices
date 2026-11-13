# Refresh mechanics

## Why refresh scope?
A normal singleton bean is created once and retains the values injected at creation time. `@RefreshScope` places the bean behind a refresh-aware proxy; when a refresh event is processed, the target is invalidated and recreated on its next use.

This lab annotates `TransferLimitView` with `@RefreshScope` so the injected transfer limit is re-read after refresh.

## Local refresh
`POST /actuator/refresh` asks one application instance to refresh its environment and refresh-scoped beans. It does not notify other instances.

## Bus refresh
`POST /actuator/busrefresh` publishes a refresh event through the configured Spring Cloud Bus broker. Other connected Bus-enabled instances receive the event and refresh their scoped beans.

The Config Server is not a magical Git push listener. A Git commit changes the source repository; refresh is a separate operational action. In a production workflow, CI/CD or a controlled webhook/automation can validate a change and trigger the refresh endpoint.
