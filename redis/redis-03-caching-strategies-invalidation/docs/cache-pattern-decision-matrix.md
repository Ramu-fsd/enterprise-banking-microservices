# Cache Pattern Decision Matrix

| Question | If yes, consider | Validate |
|---|---|---|
| Are reads much more frequent than writes? | Cache-aside | Miss load and invalidation |
| Should loading be centralized behind a cache abstraction? | Read-through | Loader behavior and observability |
| Must the cache be updated synchronously with writes? | Write-through | Partial failure and transaction boundary |
| Can writes be persisted asynchronously without unacceptable data-loss risk? | Write-behind | Durable buffer, replay, and recovery |
| Is a hot value frequently requested and refreshable before expiry? | Refresh-ahead | Refresh cost and stale window |
| Is a missed invalidation event unacceptable? | Outbox + durable event consumer | Retry, idempotency, lag monitoring |

## Decision record template

- Business operation:
- Source of truth:
- Read/write ratio:
- Freshness / staleness objective:
- Selected cache pattern:
- TTL and invalidation:
- Redis outage policy:
- Stampede protection:
- Recovery and reconciliation:
- Metrics and alerts:
- Known trade-offs:
