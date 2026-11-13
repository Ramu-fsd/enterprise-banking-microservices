# Interview questions — service discovery failure handling

1. Does Eureka guarantee a discovered instance is healthy? No. Registry information can be stale and a process can fail after registration.
2. Why configure connect and read timeouts? To bound resource usage and caller latency.
3. Should every failed call be retried? No. Retry only transient errors, with bounded attempts and idempotency protection.
4. What does a circuit breaker do? It stops calls after a failure threshold and later probes recovery.
5. What is a bulkhead? Resource isolation that limits the impact of a failing dependency.
6. What if one of three instances is down? The client should select a usable instance where possible; stale registry behavior and health signals still matter.
7. How does Kubernetes/OpenShift affect design? Platform Services and readiness endpoints may provide discovery and routing, reducing the need for a separate Eureka registry.
8. What should a fallback return? Only a result that is safe and truthful. Financial authorization may need fail-closed or pending/temporarily-unavailable behavior.
