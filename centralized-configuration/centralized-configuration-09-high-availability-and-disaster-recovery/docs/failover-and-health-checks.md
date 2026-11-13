# Failover and health checks

## Load balancer behavior
Place Config Server replicas behind an internal load balancer. Configure health-based routing so only healthy instances receive new requests. Use connection draining during deployments.

## Health signals
- Liveness: process can continue running.
- Readiness: instance can accept requests; consider whether critical dependencies should affect readiness.
- Dependency health: Git, Vault, and broker availability should be monitored independently.
- Avoid making liveness depend on a remote Git server; a transient Git outage should not cause restart loops.

## Client behavior
Decide whether Config Server is required at startup. Set bounded connection/read timeouts and retry policies. If using cached/last-known-good configuration, define freshness limits and identify which properties must never be stale (e.g. fraud controls, transfer limits, authorization policy).
