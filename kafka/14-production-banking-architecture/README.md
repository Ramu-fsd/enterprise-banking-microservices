# 14. Production Banking Architecture with Kafka

## Purpose

This section brings the Kafka concepts together into a reference architecture for a banking payment platform. It is an educational architecture blueprint, not a production deployment package. Adapt topic names, security controls, data classification, recovery objectives and operational thresholds to the institution's standards.

## Business scenario

A customer initiates a payment. The platform validates the request, records the payment state, publishes domain events, evaluates fraud risk, posts ledger entries and notifies downstream systems. Services are independently deployable and communicate asynchronously where appropriate.

Core design goals:
- Durable event publication and controlled replay.
- Per-business-entity ordering where required.
- Idempotent processing and duplicate protection.
- Schema governance and backward-compatible evolution.
- Isolation between producers and consumers.
- End-to-end observability, security and recoverability.

## 1. Reference architecture

See [banking-payment-platform.mmd](diagrams/banking-payment-platform.mmd).

Logical flow:
1. API Gateway authenticates and routes a payment request to the Payment Service.
2. Payment Service validates the request and persists payment state plus an outbox record in one database transaction.
3. An outbox relay/CDC connector publishes the event to Kafka.
4. Fraud Detection consumes payment events and enriches/evaluates them.
5. Risk decisions are published to a risk-decision topic.
6. Payment Orchestrator consumes the decision and advances the payment state.
7. Ledger Service posts balanced accounting entries using an idempotent business operation key.
8. Notification and analytics consumers process their own copies independently.
9. Retry and DLT paths isolate poison messages and operational failures.

Kafka is the event backbone, not a replacement for the authoritative payment or ledger database.

## 2. Suggested topic catalogue

Topic names are examples. Establish naming, ownership, retention, privacy and compatibility conventions centrally.

| Topic | Key | Producer | Consumers | Purpose |
|---|---|---|---|---|
| `payment.initiated.v1` | `paymentId` | Payment Service/outbox relay | Fraud, orchestrator | Payment request accepted |
| `payment.risk-decision.v1` | `paymentId` | Fraud Service | Orchestrator, audit | Risk outcome |
| `payment.authorized.v1` | `paymentId` | Payment Orchestrator | Ledger, notification | Payment authorized |
| `payment.rejected.v1` | `paymentId` | Payment Orchestrator | Notification, analytics | Payment rejected |
| `ledger.entry-posted.v1` | `accountId` | Ledger Service | Statement, analytics | Ledger posting event |
| `payment.status-changed.v1` | `paymentId` | Payment Service | Customer view, reporting | Payment lifecycle update |

Use separate topics when retention, access, ownership, throughput or semantic boundaries differ. Avoid putting unrelated event types into one topic merely to reduce topic count.

## 3. Partition key strategy

Choose keys based on the ordering boundary required by the business.

- `paymentId`: preserves order for events belonging to one payment.
- `accountId`: useful when account-level ordering is required, such as ledger events for one account.
- `customerId`: can create hot partitions for high-volume customers and may over-serialize unrelated payments.

A Kafka key provides ordering within a partition, not global ordering across a topic. If a workflow needs ordering by account, every event participating in that ordering must use a consistent account key and compatible topic/partition strategy.

Partition count is an architectural decision. Increasing it can change key-to-partition mapping, so plan partition expansion with ordering and consumer compatibility in mind.

## 4. Reliability patterns

### Transactional outbox

Payment Service writes the payment state and outbox event in the same database transaction. A relay or CDC connector publishes the outbox event to Kafka.

This prevents the database/Kafka dual-write gap. The relay can still publish duplicates, so consumers must be idempotent.

See [outbox-inbox-flow.mmd](diagrams/outbox-inbox-flow.mmd).

### Idempotent consumer / inbox

A consumer stores a stable event or business operation ID in the same database transaction as its business update. A unique constraint prevents duplicate application of the same operation.

For financial postings, use a business idempotency key and enforce uniqueness at the ledger boundary. Do not rely only on Kafka offsets to prevent duplicate business effects.

### Retry and DLT

Use bounded retries for transient failures. Route messages that exceed the retry policy to a DLT with original topic, partition, offset, key, timestamp, schema/version context and failure metadata where permitted.

A DLT is an operational quarantine, not a place to abandon financial events. Define ownership, alerting, replay approval and reconciliation procedures. Preserve ordering requirements when designing retry topics; retrying asynchronously can allow later events to overtake earlier ones.

See [retry-dlt-flow.mmd](diagrams/retry-dlt-flow.mmd).

## 5. Delivery and processing guarantees

| Boundary | Recommended approach | Guarantee boundary |
|---|---|---|
| Producer to Kafka | Idempotent producer, appropriate `acks`, replication and ISR policy | Reliable Kafka publication within configured broker/producer guarantees |
| Database state + event | Transactional outbox or CDC | Atomic database state and outbox record; relay may publish duplicates |
| Kafka input → Kafka output | Kafka transaction / Streams EOS where appropriate | Atomic Kafka output and consumed offsets/state within Kafka |
| Kafka → database | Inbox/idempotency key + database transaction | Exactly-once business effect can be enforced at database boundary |
| Kafka → external gateway | Stable idempotency key, persisted state and reconciliation | Depends on gateway's idempotency and outcome-query support |

Avoid claiming end-to-end exactly-once across unrelated systems without a shared transaction protocol and verified support.

## 6. Schema and event contract governance

- Use Avro or another governed schema format with a registry.
- Define subject naming and compatibility policy per event family.
- Validate schema changes in CI/CD before registration and producer deployment.
- Prefer additive optional fields with appropriate defaults for compatible evolution.
- Treat semantic changes (currency units, status meaning, identity rules) as contract changes even if the schema remains structurally compatible.
- Include event ID, event type, event time, producer/source and correlation context as required by the platform's event envelope.
- Define PII classification and data minimization at field level.

## 7. Security architecture

See [security-and-trust-boundaries.mmd](diagrams/security-and-trust-boundaries.mmd).

Controls to consider:
- TLS for client/broker and broker/broker communication.
- SASL or platform-supported workload identity for client authentication.
- ACLs with least privilege per service principal, topic and consumer group.
- Separate read and write permissions.
- Secret and certificate lifecycle management through an approved secret manager/PKI.
- Network segmentation and restricted broker/registry/Connect administration endpoints.
- Encryption at rest, audit logging, retention and deletion policies.
- Avoid sensitive values in topic names, metric labels, logs and DLT headers.

mTLS can authenticate workloads when supported by the client/broker deployment; browser-facing authentication is normally handled at the API edge rather than exposing Kafka directly to public browsers.

## 8. Capacity and availability planning

Estimate from measured workload:
- Average and peak events/second.
- Average and maximum serialized event size.
- Retention duration and cleanup policy.
- Replication factor and number of clusters.
- Consumer fan-out and replay requirements.
- Compression ratio, index/segment overhead and operational headroom.
- Growth, burst and recovery/replay rates.

Raw retained payload estimate:

`events_per_second × average_payload_bytes × seconds_retained`

Then account for replication, compression, indexes, segment overhead, filesystem reserve, compaction, and growth headroom. Validate with load tests and broker storage measurements.

For high availability:
- Spread brokers across independent failure domains where supported.
- Configure replication factor, `min.insync.replicas` and producer acknowledgements consistently.
- Monitor ISR and offline partitions.
- Test broker loss and rolling maintenance.
- Define RPO/RTO and cross-cluster recovery strategy; replication across clusters is not automatically equivalent to a synchronous database failover.

## 9. Observability and operations

Track:
- Broker health, disk, network, request latency and controller stability.
- Offline/under-replicated/under-minimum-ISR partitions.
- Producer errors, retries, request latency and buffer pressure.
- Consumer lag per partition, lag growth and oldest event age.
- Rebalances, processing latency, retry and DLT rates.
- Outbox backlog, inbox duplicate counts and reconciliation backlog.
- Business SLIs such as payment event freshness and fraud decision latency.

Use correlation IDs and trace context across service boundaries. Keep high-cardinality or sensitive identifiers out of metric labels.

## 10. Disaster recovery and replay

Document:
- Cluster failure scenarios and recovery ownership.
- Topic configuration, schema registry and ACL backup/export.
- Cross-region replication design and consistency limitations.
- Consumer offset recovery and replay procedures.
- Idempotency retention horizon relative to maximum replay horizon.
- DLT reprocessing approval and audit.
- Reconciliation of payments and ledger entries after recovery.

A replay can re-run business logic. Ensure idempotency records are retained long enough and that external side effects are not blindly repeated.

## 11. Architecture decision records

Review [decisions/architecture-decisions.md](decisions/architecture-decisions.md) for example decisions on keys, outbox, retries, delivery semantics, schema governance and security.

## 12. Interview scenarios

1. Design an event-driven payment platform using Kafka for a bank.
2. How do you prevent a payment event from being lost between a database commit and Kafka publish?
3. How do you prevent duplicate ledger postings?
4. What key would you choose for payment and ledger topics, and why?
5. How do you handle a poison message without blocking a partition forever?
6. How do you preserve ordering when retry topics are used?
7. How do you evolve an event contract when many consumers deploy independently?
8. How do you size partitions and storage for peak traffic and retention?
9. What happens when a broker fails while a payment producer is publishing?
10. How do you recover and replay events after a regional outage?
11. What does exactly-once mean in each system boundary?
12. How would you monitor whether payments are delayed even when Kafka brokers are healthy?

## 13. Production readiness checklist

- [ ] Business event catalogue, owners and contracts approved.
- [ ] Topic keys and ordering requirements documented.
- [ ] Partition count and capacity model load-tested.
- [ ] Replication, ISR and producer acknowledgement policy reviewed.
- [ ] Outbox/inbox and idempotency implemented at required boundaries.
- [ ] Retry/DLT ownership, alerts and replay controls documented.
- [ ] Schema compatibility enforced in CI/CD.
- [ ] TLS/authentication/ACLs and secret rotation tested.
- [ ] PII classification, retention and audit controls approved.
- [ ] Dashboards, SLOs and on-call runbooks available.
- [ ] Broker, consumer, dependency and regional failure tests completed.
- [ ] Reconciliation and disaster recovery exercises completed.

## Exercises

Complete [exercises/README.md](exercises/README.md).
