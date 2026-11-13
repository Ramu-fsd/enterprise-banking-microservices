# Redis Observability Dashboard and Alert Design

## Dashboard panels

| Panel | Suggested metric/source | Why it matters |
|---|---|---|
| Availability | Health checks, node state | Detect outages |
| Command latency | Server and client-side latency | Identify user impact |
| Throughput | Commands/sec, network bytes | Capacity and traffic trends |
| Memory | Used memory, RSS, maxmemory | Prevent memory exhaustion |
| Evictions | Evicted keys, expired keys | Detect capacity or TTL changes |
| Cache effectiveness | Hits, misses, application hit ratio | Detect downstream load risk |
| Connections | Connected clients, blocked clients | Find leaks and saturation |
| Replication | Replica state, lag/offset | Detect reduced resilience |
| Persistence | Last save, AOF status/errors | Detect recovery risk |
| Slow operations | Slowlog count and command mix | Find expensive commands |

## Alert design principles

- Alert on sustained symptoms, not a single noisy sample, except for critical hard failures.
- Pair Redis-side signals with application latency and error rate.
- Include a runbook link, service owner, severity, and customer-impact description.
- Establish thresholds from baseline/load testing and SLOs.
- Avoid paging on every cache miss; focus on unexpected changes and user impact.

## Example alert conditions (illustrative)

- Redis health check fails repeatedly.
- Memory utilization remains above the service's agreed threshold.
- Evictions rise sharply above the workload baseline.
- Replicas remain disconnected or lag beyond the recovery objective.
- AOF/RDB persistence reports errors.
- Application Redis-call p99 exceeds its service objective.
- Authentication failures or privileged command activity deviates from baseline.
