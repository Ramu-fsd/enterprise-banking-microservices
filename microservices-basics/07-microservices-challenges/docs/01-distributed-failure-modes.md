# Distributed failure modes

## Network is not a reliable in-process method call

A remote call can fail because of DNS, routing, connection establishment, TLS negotiation, load balancers, service restarts, packet loss, overload or downstream defects. A timeout does not tell the caller whether the remote operation completed.

## Partial failure

One service may be healthy while a dependency is unavailable. A request can pass through several healthy components and still fail at one dependency boundary.

## Cascading failure

When a slow dependency holds request threads and connections, upstream queues can grow. More requests then time out, retries add load, and otherwise healthy services can become unavailable.

## Practical controls

- Set explicit connect, response and end-to-end deadlines.
- Keep connection pools and concurrency bounded.
- Use circuit breakers to stop repeatedly calling an unhealthy dependency.
- Use bulkheads to isolate resource pools.
- Retry only transient failures, with backoff and jitter.
- Avoid retrying non-idempotent operations unless protected by an idempotency key.
- Apply load shedding and graceful degradation where business rules permit.
- Monitor saturation, queue depth, latency and error rates.
