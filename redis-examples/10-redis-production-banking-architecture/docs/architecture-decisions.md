# Architecture Decision Records — Redis in Banking

Use these prompts to create project-specific ADRs. The recommendations below are starting points, not universal rules.

## ADR-001: Redis is not the financial system of record

- **Decision:** Persist account balances, payment state, and ledger entries in the authoritative transactional database.
- **Reason:** Financial correctness requires durable constraints, transaction semantics, auditability, and recovery controls.
- **Redis role:** Cache, short-lived coordination, throttling, and transient notification where appropriate.

## ADR-002: Cache-aside for customer profile reads

- **Decision:** Read Redis first; on miss, load the source database and populate Redis with a bounded TTL.
- **Invalidation:** Commit database update first, then publish a reliable invalidation event (e.g. outbox to Kafka) and evict/version the cache.
- **Trade-off:** Temporary staleness is possible; define the consistency contract.

## ADR-003: Kafka for durable business events

- **Decision:** Use Kafka for payment lifecycle events requiring retention, replay, consumer offsets, and operational recovery.
- **Redis Pub/Sub:** Use only for best-effort transient notifications.
- **Redis Streams:** Consider for lightweight retained work/event use cases where its operational and durability characteristics meet requirements.

## ADR-004: Redis locks are coordination, not correctness

- **Decision:** A Redis lease lock can reduce duplicate concurrent job execution.
- **Additional protection:** Use fencing tokens, database conditional updates, unique constraints, and idempotency.
- **Risk:** Lease expiry or failover can allow a stale worker to continue.

## ADR-005: Explicit outage policy per operation

- **Decision:** Document fail-open/fail-closed behavior per endpoint and dependency.
- **Examples:** A catalog cache may bypass Redis; payment risk checks or rate controls may require fail-closed behavior depending on policy.
- **Controls:** Timeouts, bounded retries, circuit breakers, bulkheads, and recovery/load-shedding plans.
