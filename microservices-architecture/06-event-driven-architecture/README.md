# 06 - Event-Driven Architecture

## 1. Purpose

Event-driven architecture (EDA) lets independently owned components communicate by publishing facts about things that have happened. Consumers react to those facts without the producer needing to know every downstream service.

In a banking platform, a payment service can publish `PaymentAuthorized`. The ledger, notification, fraud analytics, and reconciliation capabilities can consume that event according to their own responsibilities.

EDA is not a goal by itself. Use it when decoupled workflows, independent scaling, fan-out, or asynchronous processing provide a measurable benefit. Keep a synchronous API when the caller needs an immediate decision or response.

## 2. Core building blocks

- **Producer:** owns the action that creates an event and publishes it.
- **Event broker:** transports and stores events, often with partitioning and retention.
- **Consumer:** subscribes to events and performs a local action.
- **Topic/stream:** named logical channel for related events.
- **Consumer group:** a set of consumer instances sharing work for a subscription.
- **Schema/contract:** defines the event's meaning and payload structure.
- **Dead-letter topic (DLT):** holds messages that could not be processed after the defined recovery policy.

A broker provides transport; it does not automatically provide correct business semantics, exactly-once business effects, or a valid service boundary.

## 3. Messaging models and event styles

### Pub/sub versus point-to-point

- **Publish/subscribe:** multiple independent subscribers can receive the same event.
- **Point-to-point / competing consumers:** instances in one logical consumer group share processing of a message stream.
- A queue-like work distribution model is useful for one logical task; pub/sub is useful when several capabilities independently react to a business fact.

### Command versus event

| Command | Event |
|---|---|
| Requests that a receiver do something | States that something has happened |
| Usually imperative: `AuthorizePayment` | Past-tense fact: `PaymentAuthorized` |
| Has an intended handler | May have many independent consumers |
| Can be rejected by the handler | Describes an outcome that has already occurred |

Do not publish a command and label it as an event merely because it travels through Kafka.

### Event notification versus event-carried state transfer

- **Event notification:** carries an identifier and minimal facts; consumers may call the owner for more details. Payloads stay small, but consumers become dependent on the owner's API availability.
- **Event-carried state transfer:** carries the data consumers need to update their local view. This reduces follow-up calls, but requires careful data minimization, schema governance, and handling of stale copies.

Choose deliberately. Avoid placing an entire database record in every event by default.

## 4. Domain events and integration events

A **domain event** represents a meaningful occurrence inside a bounded context, such as `PaymentAuthorized` within Payments. An **integration event** is a stable contract intentionally published for other bounded contexts or external consumers.

Do not expose every internal domain event as a public integration contract. Translate internal concepts into a consumer-safe contract, and let the owning team evolve internal implementation details independently.

Example:
- Internal domain event: `PaymentAuthorizationRuleEvaluated`
- External integration event: `PaymentAuthorized`

## 5. Event contract design

An event should describe an immutable fact in business language. Prefer past-tense names such as `PaymentSettled`, `AccountFrozen`, or `LedgerEntryPosted`.

A practical envelope:

```json
{
  "eventId": "evt-01J...",
  "eventType": "PaymentAuthorized",
  "eventVersion": 1,
  "occurredAt": "2026-11-07T10:15:30Z",
  "producer": "payments-service",
  "aggregateType": "Payment",
  "aggregateId": "pay-78421",
  "correlationId": "corr-...",
  "causationId": "cmd-...",
  "data": {
    "paymentId": "pay-78421",
    "accountReference": "acct-token-91",
    "amount": "1250.00",
    "currency": "INR",
    "authorizationStatus": "AUTHORIZED"
  }
}
```

Design considerations:
- `eventId` supports deduplication and audit.
- `eventType` and `eventVersion` identify the contract.
- `occurredAt` is the business occurrence time, not necessarily broker arrival time.
- `producer` identifies the publishing capability.
- `aggregateId` helps partition related events and reason about ordering.
- `correlationId` links a business flow across services.
- `causationId` identifies the command or event that caused this event.
- `data` contains only the fields consumers genuinely need.

Use decimal strings or a well-defined decimal representation for money; do not use binary floating-point for financial amounts. Do not put credentials, authentication tokens, full card numbers, or unnecessary personal data in event payloads.

## 6. Ordering, keys, and partitioning

Ordering is usually guaranteed only within a partition, not across an entire topic. If all events for one payment must be processed in order, use a stable key such as `paymentId`. For account-level sequencing, an `accountId` key may be more appropriate.

Trade-offs:
- A high-cardinality key can distribute load well.
- A single hot account or merchant can create a hot partition.
- A random key may improve distribution but lose per-aggregate ordering.
- Changing partition count can affect key-to-partition mapping and should be planned.
- Consumers must not assume global ordering across partitions.

Define the ordering requirement in business terms first. “Preserve order” is incomplete unless the aggregate and the events that require order are identified.

## 7. Schema evolution and compatibility

Treat event schemas as long-lived APIs.

- Prefer additive optional fields with safe defaults.
- Do not change the meaning or type of an existing field in place.
- Do not reuse a field name for a different business meaning.
- Decide whether compatibility is backward, forward, or full, and enforce the policy in CI.
- Version deliberately when a change cannot be made compatibly.
- Keep examples and consumer contract tests with the schema.
- Coordinate breaking changes with consumer owners and a deprecation window.

Avro, JSON Schema, and Protobuf can all be appropriate. Select based on ecosystem, governance, tooling, payload needs, and compatibility requirements—not fashion. A schema registry can centralize schema versions and compatibility checks; it does not replace domain ownership.

## 8. Delivery semantics and reliable consumers

Common broker delivery behavior includes at-most-once, at-least-once, and broker-level exactly-once features. In real business workflows, assume a consumer may see a duplicate and design the business effect to be idempotent.

A robust consumer typically:
1. Validates the envelope and schema.
2. Checks whether `eventId` has already been processed.
3. Applies the local database change in a transaction.
4. Records the processed event ID in the same transaction.
5. Commits the broker offset only after the durable work succeeds.

The exact transaction boundary depends on the broker and database integration. A broker transaction alone does not make an external database update exactly once.

For reliable publication from a database-backed service, use the transactional outbox pattern: commit the business change and outbox row in one database transaction, then publish the outbox record asynchronously. Consumers can use an inbox/deduplication table. See Section 04 for deeper data-management treatment.

## 9. Failure handling, replay, and retention

Plan explicit behavior for:
- Transient failures: bounded retry with backoff and jitter.
- Poison messages: quarantine or DLT after a defined retry policy.
- Deserialization failures: preserve the raw message and diagnostic context safely.
- Consumer outage: retain events long enough for recovery and replay.
- Duplicate delivery: idempotent processing.
- Slow consumers: monitor lag and scale or optimize appropriately.
- Replay: make handlers safe to reprocess, and distinguish operational replay from a new business action.

Define retention and compaction according to business, audit, privacy, and recovery requirements. A compacted topic is not automatically a complete audit history. DLTs need ownership, alerting, inspection, redrive controls, and retention policies.

## 10. Choreography and orchestration

**Choreography:** services react to events and publish subsequent events without a central coordinator. It reduces central workflow coupling but can make end-to-end flow and failure diagnosis harder as participants grow.

**Orchestration:** a workflow coordinator directs participants through commands and records progress. It makes process state and decision points more explicit, but introduces a component that must be operated and evolved.

Use choreography for simple, loosely coupled reactions. Prefer orchestration when a long-running business process has explicit stages, deadlines, compensations, or complex branching. Section 08 covers Saga and distributed transaction patterns in depth.

## 11. Banking payment example

A simplified event flow:

```mermaid
flowchart LR
    P[Payment Service] -->|PaymentAccepted| B[(Event Broker)]
    B --> L[Ledger Service]
    B --> F[Fraud Analytics]
    B --> N[Notification Service]
    B --> R[Reconciliation]
    L -->|LedgerEntryPosted| B
    B --> A[Account Read Model]
    B --> O[Operations Monitoring]
```

Illustrative lifecycle:
1. Payments validates and accepts a payment request.
2. Payments publishes `PaymentAccepted`.
3. Fraud consumes the event and may raise `FraudAlertRaised`.
4. Authorization publishes `PaymentAuthorized` or `PaymentDeclined`.
5. Ledger consumes the authorized event and publishes `LedgerEntryPosted` after its durable posting succeeds.
6. Settlement publishes `PaymentSettled` when settlement is confirmed.
7. A later correction may publish `PaymentReversed` with a reference to the original payment and reason.

Do not treat event arrival as proof that a downstream business operation has completed. For example, `PaymentAccepted` is not the same as `PaymentSettled`.

## 12. Security, privacy, and governance

- Authenticate and authorize producers and consumers at the broker.
- Use TLS in transit and encryption at rest where supported.
- Grant topic-level least-privilege access; separate read and write permissions.
- Minimize personal and financial data; tokenize or reference sensitive data where possible.
- Apply retention, deletion, legal-hold, and audit policies to event stores and DLTs.
- Classify event data and document data owners and approved consumers.
- Avoid logging full payloads; redact sensitive fields in diagnostics.
- Review cross-region replication and residency obligations.
- Establish ownership for topic naming, schema changes, compatibility, and deprecation.

## 13. Event-driven NFRs and operational metrics

| Concern | Example measure / design question |
|---|---|
| Throughput | Events/second by topic and partition; peak and sustained rates |
| Latency | Publish-to-consume delay; p95/p99 end-to-end processing time |
| Freshness | Maximum acceptable age of a read-model projection |
| Reliability | Publish failures, processing failures, duplicate rate |
| Backlog | Consumer lag, oldest unprocessed event age |
| Recovery | Time to restore consumers and drain backlog |
| Ordering | Per-aggregate ordering guarantees and violation handling |
| Durability | Replication, acknowledgement, retention, recovery objectives |
| Security | Unauthorized access, schema/data classification violations |
| Operability | DLT volume, retry rate, replay success, alert quality |

Define SLOs for business outcomes, not just broker uptime. A broker can be healthy while payment notifications or ledger projections are hours behind.

## 14. Anti-patterns

- **Event soup:** unclear event ownership and undocumented topics.
- **Internal-event leakage:** consumers depend on private implementation details.
- **Everything is asynchronous:** user-facing flows become eventually consistent without a business reason.
- **Oversized payloads:** events become database dumps and increase privacy exposure.
- **No idempotency:** duplicates create duplicate ledger entries or notifications.
- **Global-order assumption:** consumers assume order across partitions.
- **Unbounded retries:** poison messages block progress or overload dependencies.
- **Unowned DLT:** failed events accumulate without an operational process.
- **No consumer inventory:** producers break unknown downstream consumers.
- **Event as command:** a request is disguised as a fact and has ambiguous ownership.

## 15. Architecture decision record exercise

Create an ADR for a banking payment platform deciding whether Payment Service should publish integration events to a broker.

Include:
- Context and business drivers.
- Which workflows require asynchronous fan-out.
- Event ownership and consumer inventory.
- Event names, envelope, key, and schema format.
- Ordering and delivery expectations.
- Outbox/inbox and idempotency approach.
- Retention, replay, DLT, and recovery policies.
- Security classification and access controls.
- Alternatives considered: synchronous REST, direct database sharing, and broker-based events.
- Consequences, costs, and operational ownership.

## 16. Hands-on exercises

1. Define JSON schemas for `PaymentAccepted` and `PaymentAuthorized`.
2. Choose a partition key for payment events and explain the ordering boundary.
3. Implement a consumer that deduplicates using `eventId`.
4. Simulate a consumer crash after database commit but before offset commit. Prove the retry does not duplicate the business effect.
5. Add a poison-message policy and a DLT redrive procedure.
6. Add correlation and causation IDs to logs and traces.
7. Introduce an optional schema field and test compatibility with an older consumer.
8. Draw the payment event flow and mark which events are internal versus integration contracts.

## 17. Architect-level interview questions

1. When would you choose event-driven communication over synchronous REST?
2. What is the difference between a command and an event?
3. How do domain events differ from integration events?
4. How do you preserve ordering for events belonging to one payment?
5. Why is exactly-once processing difficult across a broker and relational database?
6. How do outbox and inbox patterns work together?
7. How would you evolve an event schema with independently deployed consumers?
8. What is the difference between event notification and event-carried state transfer?
9. When would you choose choreography versus orchestration?
10. How do you handle poison messages and replay safely?
11. What metrics would reveal that a payment read model is stale?
12. How do you protect PII and financial information in event payloads?
13. How do you prevent a new consumer from breaking the producer's contract?
14. What would you do if one partition is consistently lagging?
15. How do you distinguish `PaymentAccepted`, `PaymentAuthorized`, and `PaymentSettled`?

## 18. Suggested interview answer

**Question: How would you design event-driven communication for a high-volume payment platform?**

“I would first identify the business workflows that benefit from asynchronous fan-out and separate them from interactions requiring an immediate response. The Payments bounded context would own payment lifecycle events and publish stable integration contracts through an event broker. I would use an aggregate-aware key such as payment ID where per-payment ordering is required, while monitoring for hot partitions.

For reliable publication, I would commit the payment state and outbox record in one database transaction. Consumers would validate schemas, deduplicate by event ID, apply local changes transactionally, and commit offsets only after durable processing. I would define schema compatibility rules, bounded retries, DLT ownership, replay procedures, retention, and security classification before production rollout.

Operationally, I would monitor publish-to-consume latency, consumer lag, oldest event age, processing failures, DLT volume, and business-level freshness SLOs. I would also ensure events distinguish accepted, authorized, posted, and settled states so downstream systems do not infer a business outcome from the wrong lifecycle event.”

## 19. Completion criteria

- Event contracts have an owner and documented meaning.
- Producer and consumer responsibilities are clear.
- Ordering requirements are stated per aggregate.
- Consumers are idempotent and safely recoverable.
- Schema compatibility is enforced.
- Retries, DLT, replay, retention, and alerting are operationally owned.
- Sensitive data is minimized and access is least-privilege.
- Business-level freshness and processing SLOs are measurable.
