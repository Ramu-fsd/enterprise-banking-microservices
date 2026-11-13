# Resilience policy and latency budget

## Example latency budget

A customer-facing read API with a 3-second end-to-end objective might allocate:

| Segment | Budget |
|---|---:|
| DNS/TLS/client-edge overhead | 250 ms |
| Gateway authentication and filters | 150 ms |
| Downstream service | 1,500 ms |
| Database/cache work inside service | included in service budget |
| Network and response serialization | 300 ms |
| Safety margin | 800 ms |

These are illustrative values. Measure production p50/p95/p99 before setting real limits. A gateway timeout should be shorter than the caller's total deadline, leaving time to return a useful response.

## Retry budget

- Retry only transient failures that are safe to repeat.
- Keep attempts small and bounded.
- Use backoff and jitter to avoid synchronized retry storms.
- Do not retry every status code.
- Do not stack independent retries at every layer without calculating total attempts.

If the client makes 3 attempts, gateway makes 2 and service makes 2, one user action can fan out to as many as 12 downstream attempts.

## Circuit breaker states

- CLOSED: calls flow; outcomes are recorded.
- OPEN: calls are rejected quickly; fallback may run.
- HALF_OPEN: a limited number of trial calls determine recovery.

A circuit breaker protects a dependency from repeated calls while it is unhealthy. It does not cancel a request by itself; configure timeouts as well.

## Financial operation safety

For payment initiation or transfer APIs:
- Prefer no automatic gateway retry unless idempotency semantics are guaranteed.
- Use a stable idempotency key and persist request outcome in the domain service.
- A timeout means the outcome may be unknown; query transaction status before resubmitting.
- Never convert an unknown result into a success response in a fallback.
