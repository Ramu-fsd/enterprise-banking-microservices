# 06 — Delivery Semantics and Acknowledgements

## Learning objectives

- Distinguish at-most-once, at-least-once, and exactly-once processing semantics.
- Understand the relationship between producer acknowledgements, retries, consumer offset commits, and duplicate processing.
- Design idempotent consumers for business events.
- Explain why Kafka exactly-once features do not automatically make external database side effects exactly once.
- Choose delivery behavior based on banking business requirements.

## 1. What are delivery semantics?

Delivery semantics describe the behavior a system aims to provide when records are sent, retried, consumed, and processed in the presence of failures.

Three common models:

| Semantic | Typical behavior | Risk / trade-off |
|---|---|---|
| At-most-once | A record is processed zero or one time | A failure can cause loss |
| At-least-once | A record is retried until processing/acknowledgement succeeds | Duplicate processing is possible |
| Exactly-once | A defined processing boundary produces one committed result | Requires coordinated transactional design; scope matters |

Avoid claiming that a Kafka configuration alone guarantees exactly-once business processing across arbitrary databases and external APIs.

## 2. At-most-once

A consumer commits its offset before processing the record.

```mermaid
sequenceDiagram
  participant C as Consumer
  participant K as Kafka
  participant DB as Business DB
  C->>K: poll record at offset 10
  C->>K: commit offset 11
  Note over C: Consumer crashes before processing
  Note over DB: Business action never happens
```

The record may not be processed after restart because progress was already committed. This can be acceptable for some lossy telemetry use cases, but is usually unsuitable for critical payment or ledger events.

## 3. At-least-once

A consumer processes the record first and commits the offset after successful processing.

```mermaid
sequenceDiagram
  participant C as Consumer
  participant K as Kafka
  participant DB as Business DB
  C->>K: poll record at offset 10
  C->>DB: apply business update
  DB-->>C: commit succeeds
  Note over C: Consumer crashes before Kafka offset commit
  C->>K: restart and poll offset 10 again
  C->>DB: same event delivered again
```

This avoids losing the record due to an early offset commit, but the business operation can be repeated. The handler must be idempotent.

## 4. Exactly-once semantics — define the boundary

Kafka supports idempotent producers and transactions that can provide exactly-once processing for certain Kafka-to-Kafka workflows when producers, consumers, and transaction boundaries are configured correctly.

Example: consume records, produce derived records, and commit consumed offsets as part of a Kafka transaction. Downstream consumers that use `read_committed` avoid seeing aborted transactional records.

```mermaid
flowchart LR
  IN["Input topic"] --> C["Consumer"]
  C --> TX["Kafka transaction"]
  TX --> OUT["Output topic"]
  TX --> OFF["Input offsets committed in transaction"]
```

This does not automatically include a relational database, payment gateway, email provider, or other external side effect. Those systems need their own transaction coordination, idempotency, or outbox/inbox design.

## 5. Producer acknowledgement and delivery reliability

Producer `acks` determines what acknowledgement the producer waits for:

- `acks=0`: no broker acknowledgement is awaited.
- `acks=1`: leader acknowledgement.
- `acks=all`: acknowledgement from the current in-sync replica set, subject to Kafka replication rules and `min.insync.replicas`.

For important business events, evaluate `acks=all`, idempotence, replication factor, and minimum ISR together. Acknowledgements do not prove that a consumer has processed the event.

## 6. Idempotent consumer design

An idempotent operation can be applied more than once while producing the same effective business result.

For a payment event, use a stable `eventId` and persist an inbox/deduplication record in the same database transaction as the business update.

Conceptual relational schema:

```sql
CREATE TABLE processed_event (
    event_id       VARCHAR(100) PRIMARY KEY,
    processed_at   TIMESTAMP NOT NULL
);
```

Conceptual processing transaction:

```text
BEGIN DATABASE TRANSACTION

1. Insert eventId into processed_event.
2. If unique-key conflict: event was already processed; do not repeat effect.
3. Otherwise apply business update.
4. Commit both changes together.

After successful database commit:
5. Commit Kafka consumer offset.
```

If the process crashes after database commit but before offset commit, Kafka may redeliver the record. The unique event ID prevents the business update from being applied twice.

The deduplication record retention period must cover the maximum replay/reprocessing window. Define behavior for event ID collisions, schema changes, and business correction events.

## 7. Retry strategy and dead-letter topics

Retries are appropriate for transient failures, but retry design must preserve required ordering and avoid infinite loops.

Common categories:

- Transient: temporary database outage, network timeout, rate limit.
- Permanent: invalid schema, missing mandatory business field, unsupported event version.
- Poison message: repeatedly fails due to content or deterministic processing defect.

A dead-letter topic (DLT/DLQ) can isolate records that exceed the retry policy. Include original topic, partition, offset, exception classification, timestamp, and correlation/event ID in controlled headers or metadata. Avoid exposing sensitive payload data in logs or DLT metadata.

For strict per-key ordering, moving a failed record aside and continuing with later records can violate business order. Decide whether to block the partition, retry in place, or use a sequence-aware recovery workflow.

## 8. Banking example: preventing duplicate debit

Requirement: a payment debit event must not debit an account twice if Kafka redelivers it.

Suggested design:

- Event includes stable `eventId`, `paymentId`, and `accountId`.
- Consumer stores processed event identity with the ledger update in one DB transaction.
- Duplicate event ID is treated as already applied.
- Offset is committed only after successful database transaction.
- Reconciliation identifies missing or inconsistent events.
- Retry and DLT policies distinguish transient technical errors from permanent business/data errors.

For financial systems, idempotency should be enforced at the business boundary, not only assumed from broker delivery behavior.

## 9. Spring Kafka configuration illustration

```yaml
spring:
  kafka:
    producer:
      acks: all
      properties:
        enable.idempotence: true
    consumer:
      enable-auto-commit: false
      properties:
        isolation.level: read_committed
```

`isolation.level=read_committed` is relevant when consuming transactional producer output. It does not create transactions or make an arbitrary consumer database update atomic.

## 10. Common interview questions

1. What is the difference between at-most-once and at-least-once?
2. Why can at-least-once processing create duplicates?
3. What does exactly-once mean in Kafka, and what is its boundary?
4. How do idempotent producers differ from idempotent consumers?
5. How would you prevent duplicate ledger entries?
6. Why should a consumer commit offsets after successful processing?
7. What is the purpose of `read_committed`?
8. How do retries and DLTs affect per-key ordering?
9. How would you handle a poison message?
10. How do you handle database commit success followed by offset commit failure?

## 11. Hands-on exercises

- Draw the crash window for at-most-once processing.
- Draw the duplicate window for at-least-once processing.
- Design an inbox table and transaction for a payment consumer.
- Explain Kafka-to-Kafka exactly-once processing at a high level.
- Define a retry and DLT policy for fraud events.
- Explain why `read_committed` does not make a database write exactly once.
- Define a reconciliation process for financial events.

## Solution Architect checklist

- State the required delivery semantic per event type.
- Define the exact boundary of any exactly-once claim.
- Set producer acknowledgements and replication policy intentionally.
- Use stable event IDs and consumer-side idempotency.
- Commit offsets only after the intended processing boundary succeeds.
- Design retry/DLT behavior with ordering requirements in mind.
- Protect sensitive event data in logs and dead-letter topics.
- Define replay, deduplication retention, and reconciliation procedures.
- Test failures between every pair of side-effect/offset operations.

## Further reading

- [Kafka design documentation](https://kafka.apache.org/documentation/#design)
- [Producer configuration reference](https://kafka.apache.org/documentation/#producerconfigs)
- [Consumer configuration reference](https://kafka.apache.org/documentation/#consumerconfigs)

## Next section

**07 — Replication, ISR and Fault Tolerance**
