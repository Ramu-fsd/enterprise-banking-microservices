# Service Discovery and Load Balancing - Architecture Review Checklist

## Discovery model
- [ ] Client-side versus server-side discovery is explicitly selected.
- [ ] Service registry or platform endpoint ownership is clear.
- [ ] Callers use stable logical service names, not pod IPs.
- [ ] DNS TTL, JVM caching, and stale endpoint behavior are understood.
- [ ] Internal and external discovery paths are separated.

## Kubernetes / OpenShift
- [ ] Service selectors and ports map to the intended pods.
- [ ] Cluster DNS names are documented and tested.
- [ ] Service, Ingress, and OpenShift Route responsibilities are clear.
- [ ] Readiness removes an instance from traffic when it cannot serve.
- [ ] Startup and liveness probes do not cause cascading restarts.
- [ ] Pod endpoint changes are tested during scale and rollout.

## Load balancing
- [ ] Layer 4 versus Layer 7 requirements are documented.
- [ ] ALB/NLB selection and placement are justified.
- [ ] Algorithm matches request duration, connection, and affinity needs.
- [ ] Health checks use meaningful application readiness.
- [ ] No unnecessary proxy/load-balancer hops exist.
- [ ] Target distribution and hot spots are monitored.

## Connections and resilience
- [ ] Client connect, response, and idle timeouts are configured.
- [ ] Connection pools are bounded.
- [ ] DNS refresh and stale connection handling are tested.
- [ ] Graceful shutdown and connection draining are configured.
- [ ] Retry behavior is bounded and safe for the operation.
- [ ] Replicas are distributed across failure domains.
- [ ] Capacity after a node or zone loss meets the required SLO.

## Service mesh
- [ ] Mesh adoption has a clear use case and owner.
- [ ] mTLS identity and certificate lifecycle are defined if enabled.
- [ ] Mesh retries/timeouts do not conflict with application policies.
- [ ] Mesh telemetry and troubleshooting runbooks are available.

## Operations
- [ ] Per-target traffic, latency, errors, and health are monitored.
- [ ] DNS failures, connection resets, and pool saturation are visible.
- [ ] Retry amplification and unhealthy-target duration are alerted.
- [ ] Pod, node, and zone failure tests are performed.
- [ ] Architecture decision record documents the selected topology.
