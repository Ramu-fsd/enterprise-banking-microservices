# 04 – Database per Service and Data Management

Architect-level guidance for data ownership, persistence choices, cross-service data access, and consistency in distributed systems. Examples use banking and payment workloads.

## Learning objectives

- Explain the database-per-service pattern and what "private data" means.
- Select persistence technology based on access patterns and domain needs.
- Understand polyglot persistence without introducing unnecessary technology sprawl.
- Design cross-service queries and read models.
- Compare synchronous composition, API aggregation, CQRS projections, and data platforms.
- Understand eventual consistency, outbox/inbox, CDC, and reconciliation.
- Plan schema evolution, migrations, backups, and data lifecycle controls.

## 1. Database per service

The database-per-service pattern means each service owns its persistence model and is the authority for its data. Other services must not directly read or write its private tables as part of normal application behavior.

```mermaid
flowchart TB
    P[Payment Service] --> PDB[(Payment DB)]
    A[Account Service] --> ADB[(Account DB)]
    L[Ledger Service] --> LDB[(Ledger DB)]
    R[Risk Service] --> RDB[(Risk DB)]
    P -- API / Events --> A
    P -- Events --> L
    P -- Events --> R
```

The pattern is about logical ownership and encapsulation, not necessarily a separate physical database server for every service. In early stages, services may share a database cluster while using separate databases/schemas, credentials, migration ownership, and access controls. The key rule is that one service does not bypass another service's contract to manipulate its data.

### Benefits
- Independent schema evolution.
- Clear ownership and accountability.
- Reduced accidental coupling.
- Freedom to choose storage based on access patterns.
- Service-level scaling and operational policies.

### Costs
- Cross-service joins become harder.
- Data duplication and eventual consistency become common.
- More database operations, backups, credentials, and migrations.
- Distributed transactions are not automatically available.
- Reporting requires deliberate data integration.

## 2. Ownership rules

For each data entity or fact, document:
- Authoritative owner.
- Write API or command boundary.
- Published events and consumers.
- Read models and freshness expectations.
- Data classification and retention.
- Backup, restore, and recovery owner.

Example ownership:

| Data | Authoritative owner | Other services should |
|---|---|---|
| Payment lifecycle/status | Payment | Query Payment API or consume payment events |
| Accounting journal entries | Ledger | Consume approved ledger events or use a read API |
| Account lifecycle/status | Account | Use Account contract or a published account event |
| Risk decision/case | Risk | Use Risk API or consume decision event |
| Notification delivery state | Notification | Query Notification API where needed |

Avoid a shared `common-database` where all services have write access. That creates hidden coupling and makes independent deployments unsafe.

## 3. Choosing persistence technology

Choose technology based on domain semantics, consistency requirements, query patterns, scale, team capability, and operational support.

| Storage type | Suitable patterns | Example use |
|---|---|---|
| Relational (PostgreSQL, Oracle) | Transactions, constraints, joins within one owner, structured data | Payments, ledger, customer/account records |
| Key-value (DynamoDB, Redis) | Key-based access, low-latency lookup, high throughput | Idempotency keys, session/cache data, selected account lookup |
| Document (MongoDB) | Aggregate-oriented documents with flexible structure | Product/catalog metadata or bounded-context documents |
| Wide-column | High write throughput and predictable key-based queries | Large time-series/event access patterns where justified |
| Search engine | Full-text search and relevance | Operational search over customer support records |
| Object storage | Large immutable files and data lake objects | Statements, exports, archival datasets |

This is a decision guide, not a prescription. A relational database is often the right choice for financial data because constraints and transactions are valuable. Polyglot persistence should solve a concrete problem, not demonstrate technology variety.

## 4. Polyglot persistence

Polyglot persistence means different services or bounded contexts can use different persistence technologies when their requirements differ.

Example:
- Payment service: PostgreSQL for transactional payment state.
- Ledger service: relational database with strong constraints and audit controls.
- Risk service: relational store plus specialized analytical/feature stores as required.
- Notification service: relational delivery state plus a queue for work distribution.
- Search capability: search index populated from authoritative events.

Trade-offs:
- Teams need skills and operational support for each technology.
- Backup, restore, security, monitoring, and patching become more complex.
- Data synchronization between stores must be designed.
- Do not duplicate the authoritative write model without clear ownership.

## 5. Cross-service queries

A service should not join another service's private database tables. Common alternatives:

### 5.1 API composition

An API gateway or backend-for-frontend calls multiple service APIs and combines results.

```mermaid
flowchart LR
    C[Client] --> BFF[API Aggregator]
    BFF --> P[Payment API]
    BFF --> A[Account API]
    BFF --> R[Risk API]
    BFF --> C
```

Advantages:
- Data remains owned by source services.
- Results can be fresh at request time.

Risks:
- Latency accumulates across calls.
- Partial failure must be handled.
- Fan-out can overload dependencies.
- Pagination and sorting across services can be difficult.

Use bounded parallelism, timeouts, partial-result rules, and caching only where business semantics allow it.

### 5.2 CQRS read model / materialized view

A consumer subscribes to events from multiple owners and builds a query-optimized projection.

```mermaid
flowchart LR
    P[Payment Service] -->|Payment events| K[(Kafka)]
    A[Account Service] -->|Account events| K
    L[Ledger Service] -->|Ledger events| K
    K --> PROJ[Projection Consumer]
    PROJ --> VIEW[(Read Model DB)]
    Q[Statement / Dashboard API] --> VIEW
```

Advantages:
- Fast query path without synchronous fan-out.
- Query model can be optimized for a screen or report.
- Source services remain authoritative.

Risks:
- Eventual consistency and projection lag.
- Projection rebuild and replay must be supported.
- Schema evolution and event ordering need governance.
- Read model is derived data, not the authoritative source.

### 5.3 Data platform / analytical store

For enterprise analytics, regulatory reporting, and historical analysis, replicate governed data to a warehouse or lakehouse through controlled ingestion. Do not run large analytical joins against production OLTP databases.

## 6. Eventual consistency

When data changes in one service and is propagated asynchronously, other services may temporarily see an older value.

Example:
1. Payment service accepts a payment and commits `ACCEPTED`.
2. It publishes `PaymentAccepted`.
3. Ledger consumes the event and posts the journal.
4. A payment read model receives the status/posting event later.

During propagation, Payment may show `ACCEPTED` while the ledger posting is still pending. The UI and business process must represent this state honestly.

Questions to answer:
- How stale can the read model be?
- Does the user need read-your-writes behavior?
- What happens if an event is delayed?
- How is projection lag monitored?
- Can the projection be rebuilt?
- How are missing events detected and reconciled?

Do not promise strong consistency if the implementation is asynchronous.

## 7. Reliable data publication: Outbox and CDC

The dual-write problem occurs when an application updates a database and separately publishes a message. Either operation can succeed while the other fails.

The transactional outbox pattern stores the business change and an event record in the same local database transaction. A publisher or CDC connector forwards the outbox event to the broker.

```mermaid
flowchart LR
    S[Service] --> TX[One DB transaction]
    TX --> D[(Business tables)]
    TX --> O[(Outbox table)]
    O --> PUB[Poller / CDC]
    PUB --> K[(Kafka)]
```

Important:
- Outbox avoids losing the event between database commit and event publication.
- Publication can still be at-least-once; duplicate delivery is possible.
- Consumers must be idempotent.
- Pollers need safe multi-instance claiming, leases, or row locking.
- CDC tools such as Debezium can publish changes from the transaction log, but require operational ownership and connector monitoring.

## 8. Inbox and idempotent consumer

A consumer may receive the same event more than once. Persist the event ID and the business effect in one local transaction.

```mermaid
flowchart TD
    E[Incoming event] --> C{Event ID already processed?}
    C -->|Yes| ACK[Acknowledge / ignore duplicate]
    C -->|No| TX[Local DB transaction]
    TX --> I[Insert inbox marker]
    TX --> B[Apply business effect]
    B --> COMMIT[Commit]
```

Use a database primary key or unique constraint on `eventId` as the final concurrency guard. A pre-check such as `existsById` alone is not safe under concurrent duplicate delivery.

For financial posting, define a stable business posting reference and enforce uniqueness at the database layer. Document how duplicate-key races are classified and acknowledged.

## 9. Distributed transactions and consistency choices

A local ACID transaction protects one service's database boundary. It does not automatically span multiple services/databases.

Typical approaches:
- Keep invariants inside one service/aggregate.
- Use outbox/inbox for reliable event propagation.
- Use Saga for multi-step business workflows with compensating actions.
- Use reconciliation for detecting and repairing drift.
- Use a distributed transaction only when the business and infrastructure justify its coupling and operational complexity.

Kafka transactions can provide atomic writes across Kafka partitions/topics within Kafka's transaction boundary; they do not automatically make Kafka and PostgreSQL one atomic transaction.

## 10. Schema and database migration strategy

- Version database schema changes with Flyway or Liquibase.
- Prefer expand-and-contract for zero/low-downtime changes:
  1. Add new nullable column/table or compatible structure.
  2. Deploy code that can read old and new forms.
  3. Backfill data in controlled batches.
  4. Switch writes/reads.
  5. Remove old structures only after all consumers are migrated.
- Avoid breaking changes in one deployment when multiple application versions may run.
- Test migration on production-like data volumes.
- Define rollback and forward-fix procedures.
- Keep schema ownership with the service team.

## 11. Banking example: customer account dashboard

Requirement: display customer profile, account summary, recent payments, and available balance.

Possible design:
- Customer API owns profile.
- Account API owns account product/status.
- Ledger owns financial entries and balance semantics.
- Payment owns payment lifecycle.
- A dashboard read model consumes selected events to build a query-optimized view.

Choose between API composition and a read model based on freshness, latency, failure behavior, and query complexity. If the view is used for an authoritative financial decision, do not rely on a potentially stale projection without an explicit validation step against the authoritative owner.

## 12. NFR and architecture considerations

| Concern | Design question |
|---|---|
| Consistency | Which facts require strong consistency and which can be eventual? |
| Freshness | What is the maximum acceptable projection lag? |
| Availability | Can a read endpoint return partial data if one source is down? |
| Latency | How many synchronous dependencies are on the critical path? |
| Throughput | Can consumers and projections scale with partition count? |
| Recovery | Can a projection be rebuilt from retained events/snapshots? |
| Security | Are data access and event payloads least-privilege and classified? |
| Compliance | What are retention, deletion, audit, and residency requirements? |
| DR | Are databases and event streams recoverable to compatible points? |

## 13. Common mistakes

1. Multiple services write to the same tables.
2. A shared database is mistaken for a shared ownership model.
3. Every service uses a different database technology without a need.
4. Cross-service joins are performed against production databases.
5. A CQRS projection is treated as authoritative without freshness controls.
6. Outbox publication is assumed to be exactly once.
7. Consumer idempotency relies only on an application-level pre-check.
8. Database migrations break old application versions during rolling deployments.
9. Backups exist but restore has never been tested.
10. Sensitive data is copied into events and read models without classification or retention rules.

## 14. Architecture review checklist

- Who owns each data element and write path?
- Are private tables protected from other service identities?
- Which use cases need strong consistency?
- Which read paths can tolerate eventual consistency?
- Is the query better served by API composition, a projection, or a data platform?
- How are outbox events published and monitored?
- How are duplicate events handled under concurrency?
- Can read models be rebuilt and reconciled?
- How are schema changes deployed compatibly?
- Are backup, restore, retention, and deletion tested?

## 15. Interview questions

1. Explain database-per-service. Does it require a separate database server per service?
2. How do services query data owned by other services?
3. What is polyglot persistence? When would you avoid it?
4. How do you implement a customer dashboard across multiple services?
5. What is eventual consistency and how do you expose it to users?
6. Explain the dual-write problem and transactional outbox.
7. Why is an inbox table useful?
8. How do you rebuild a CQRS read model?
9. How do you perform zero-downtime database schema changes?
10. How do you prevent duplicate financial postings?

### Model answer: How do you handle cross-service joins?

I avoid direct joins across service-owned databases because they couple services to each other's schemas and undermine data ownership. For a low-volume request that needs fresh data, I may use API composition with strict timeouts, bounded parallelism, and a partial-failure policy. For high-volume dashboards or complex queries, I prefer a CQRS projection populated by events, with explicit freshness and replay controls. For analytical workloads, I use a governed data platform. If a decision has financial or regulatory impact, I validate against the authoritative owner rather than trusting a stale projection.

## 16. Hands-on exercises

1. Create a data ownership matrix for Customer, Account, Payment, Ledger, Risk, and Notification.
2. Design separate logical schemas and database credentials for three services.
3. Draw API composition and CQRS read-model alternatives for an account dashboard.
4. Define a maximum projection lag and behavior when it is exceeded.
5. Design an outbox table with event ID, aggregate ID, event type, payload, status, and timestamps.
6. Design an inbox table with a unique event ID and a business-effect transaction.
7. Describe how to rebuild a read model after accidental corruption.
8. Write an expand-and-contract migration for renaming a payment field.
9. Define backup, restore, retention, and reconciliation responsibilities.
10. Explain which banking operations cannot safely use a stale balance projection.

## Completion criteria

You should be able to explain ownership, choose a cross-service query pattern, design reliable event propagation, define consistency semantics, and discuss schema evolution and recovery with concrete trade-offs.

## Next section

`05-inter-service-communication/` – REST, gRPC, messaging, synchronous call design, API contracts, timeouts, retries, and communication trade-offs.
