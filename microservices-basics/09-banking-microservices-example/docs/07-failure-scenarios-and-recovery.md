# Failure scenarios and recovery

| Scenario | Expected control |
|---|---|
| Account Service timeout | Bounded deadline; payment remains unaccepted/pending according to business rules |
| Risk service unavailable | Fail closed or route to controlled review according to approved risk policy |
| Kafka unavailable | Outbox remains durable; publisher retries; alert on backlog |
| Duplicate event | Idempotent consumer prevents duplicate financial effect |
| Ledger rejects posting | Payment workflow moves to explicit exception/rejection state |
| Notification failure | Retry independently; never reverse a valid ledger posting just because email/SMS failed |
| Service instance crash | Orchestrator restarts; readiness removes unhealthy instance from traffic |
| Zone failure | Multi-zone deployment and tested failover strategy |
| Data mismatch | Reconciliation identifies discrepancy; controlled repair with audit trail |

## Operational signals

- API error rate and p95/p99 latency.
- Dependency timeout rate and circuit breaker state.
- Kafka consumer lag and oldest unprocessed event age.
- Outbox backlog and publication failures.
- Payment state age by state.
- Ledger posting failures and reconciliation breaks.
- Database connection saturation and replication lag.

## Incident response

1. Detect and classify customer/business impact.
2. Stop amplification: disable unsafe retries, shed load or isolate failing dependency.
3. Preserve payment and ledger integrity; do not manually alter balances without controlled procedures.
4. Communicate status and recovery expectations.
5. Recover processing safely with idempotency and replay controls.
6. Reconcile business records.
7. Complete root-cause analysis and preventive actions.
