# Production Readiness Checklist

## Security
- [ ] Validate JWT signature, issuer, expiry and audience.
- [ ] Enforce scopes/roles at API boundaries and account ownership in the service layer.
- [ ] Never log tokens, passwords, full account numbers or sensitive payloads.
- [ ] Store secrets in Vault or an approved secret manager; rotate credentials.
- [ ] Enforce TLS in transit and encryption at rest.
- [ ] Restrict Redis, PostgreSQL and Kafka network access.
- [ ] Configure CORS narrowly and apply request-size limits.

## Financial correctness
- [ ] PostgreSQL is the authoritative ledger and balance store.
- [ ] Use `NUMERIC`/`BigDecimal` for money, never floating point.
- [ ] Validate positive amount, currency, account status and available balance.
- [ ] Use database transactions and deterministic row-lock ordering.
- [ ] Enforce idempotency with a database unique constraint.
- [ ] Define same-key/different-payload behavior as a conflict.
- [ ] Commit transfer, ledger and outbox writes atomically.
- [ ] Reconcile balances against immutable ledger entries.

## Distributed systems
- [ ] Outbox workers claim rows safely across instances.
- [ ] Retry transient Kafka failures with bounded backoff.
- [ ] Consumers deduplicate by event ID.
- [ ] Document cache staleness and Redis outage behavior.
- [ ] Redis locks are not treated as financial transaction locks.

## Reliability and observability
- [ ] Configure connection, read and request timeouts.
- [ ] Bound thread pools, queues, retries and in-flight requests.
- [ ] Load-test p50, p95 and p99 latency at peak plus headroom.
- [ ] Define SLI/SLO, alert thresholds and error-budget policy.
- [ ] Monitor JVM, HTTP, DB pool, Kafka lag, outbox age and Redis.
- [ ] Keep high-cardinality IDs out of metric labels.
- [ ] Test backup/restore, graceful shutdown and recovery procedures.

## Delivery
- [ ] Review and test backward-compatible Flyway migrations.
- [ ] Document rollback/forward-fix strategy.
- [ ] Maintain runbooks for Redis/Kafka/PostgreSQL outages.
- [ ] Replace local demo credentials per environment.
- [ ] Pass security, load, resilience and recovery tests.
