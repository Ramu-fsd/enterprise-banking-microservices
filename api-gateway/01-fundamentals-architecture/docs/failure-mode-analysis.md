# API Gateway Failure-Mode Analysis

| Failure | User impact | Detection | Design response |
|---|---|---|---|
| Gateway instance crash | Some requests fail | Health checks, 5xx rate | Multiple replicas and load-balancer health checks |
| All gateway replicas unavailable | API edge outage | Synthetic checks | Multi-zone deployment, capacity and recovery runbook |
| Identity provider unavailable | New token validation may fail | Auth dependency metrics | Explicit fail-closed policy for protected APIs; cache keys only within approved token-validation design |
| Redis rate-limit store unavailable | Quota enforcement degraded | Redis health and error metrics | Explicit per-route fail-open/fail-closed policy; protect critical APIs |
| Downstream service slow | Increased latency/timeouts | Route latency and timeout metrics | Per-route timeouts, bulkheads, circuit breakers |
| Bad route configuration | Wrong upstream or widespread 404/5xx | Config validation and synthetic tests | Versioned config, staged rollout and fast rollback |
| Retry storm | Downstream overload | Retry count and saturation | Retry only safe/idempotent operations; bounded attempts and backoff |

## Architect's rule

Every resilience control needs a failure policy. “Add retries” or “add a circuit breaker” is incomplete unless you define timeout, retryable errors, maximum attempts, backoff, fallback behavior and observability.
