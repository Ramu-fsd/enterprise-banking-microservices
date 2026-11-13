# Example Architecture Decision Records (ADRs)

These are example decisions for discussion. Validate them against actual business requirements and platform constraints.

## ADR-001: Use paymentId as the key for payment lifecycle topics

**Decision:** Key payment lifecycle events by `paymentId`.

**Reasoning:** Events for one payment should be processed in order within a partition. Different payments can be processed concurrently.

**Trade-off:** Does not guarantee ordering across payments for the same account. If account-level ordering is required for ledger events, use a consistent `accountId` key for that ledger event stream.

## ADR-002: Use a transactional outbox for payment state and event publication

**Decision:** Persist payment state and an outbox row in the same database transaction; publish the outbox asynchronously.

**Reasoning:** Avoids a dual-write gap between committing the database and publishing to Kafka.

**Trade-off:** Relay can publish duplicates. Consumers must deduplicate. Outbox backlog and relay health become operational signals.

## ADR-003: Enforce idempotency at business-effect boundaries

**Decision:** Use stable operation IDs and unique constraints/inbox records for database effects. Use downstream idempotency keys for external gateways when supported.

**Reasoning:** Kafka offsets and transactions do not make arbitrary external effects exactly once.

**Trade-off:** Requires idempotency data lifecycle, retention and reconciliation design.

## ADR-004: Use bounded retries and a DLT with controlled replay

**Decision:** Retry transient failures a bounded number of times and quarantine exhausted records for investigation.

**Reasoning:** Avoids infinite blocking and provides operational visibility.

**Trade-off:** Retry topics may change processing order. For strict per-key order, design a pause/hold/retry strategy that prevents later events from overtaking failed events.

## ADR-005: Govern event schemas with compatibility checks

**Decision:** Store schemas in a registry and enforce compatibility in CI/CD.

**Reasoning:** Multiple independently deployed consumers need a stable contract.

**Trade-off:** Compatibility does not validate business semantics. Contract ownership and review remain necessary.

## ADR-006: Use least-privilege workload identities and topic ACLs

**Decision:** Give each service only the topic and group permissions it needs; protect traffic with TLS and manage credentials/certificates through approved infrastructure.

**Reasoning:** Limits blast radius and supports audit requirements.

**Trade-off:** More identity and ACL lifecycle management; automate provisioning and periodic access review.
