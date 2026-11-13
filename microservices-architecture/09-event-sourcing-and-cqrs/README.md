# 09 - Event Sourcing and CQRS

## 1. Purpose and relationship

Event Sourcing and Command Query Responsibility Segregation (CQRS) are distinct patterns that can be used together:

- **Event Sourcing:** stores the sequence of accepted domain events as the authoritative history of an aggregate's state.
- **CQRS:** separates the model used to process commands from the model used to answer queries.

CQRS does not require Event Sourcing. Event Sourcing does not require separate physical databases or a distributed broker. Combine them only when the business needs justify the additional operational and development complexity.

A conventional CRUD service stores current state and updates rows. An event-sourced service stores accepted facts such as `MoneyDeposited` and `MoneyWithdrawn`, then derives current state by replaying those facts or loading a snapshot and applying later events.

## 2. CQRS fundamentals

CQRS separates two responsibilities:

- **Command side:** accepts intent to change state, validates business rules, and persists accepted changes.
- **Query side:** serves read requests from a model shaped for the query use cases.

```mermaid
flowchart LR
    C[Client] --> CMD[Command API]
    CMD --> CM[Command Model / Domain]
    CM --> ES[(Event Store)]
    ES --> P[Projection Handler]
    P --> RM[(Read Model)]
    C --> Q[Query API]
    Q --> RM
```

A command expresses intent, for example `WithdrawMoney`. A query asks for information, for example `GetAccountBalance`. A command should not be treated as an event: a command may be rejected; an event records a fact that was accepted.

### CQRS without Event Sourcing

The command model can update a conventional relational database and publish an event through an outbox. A projection consumer can update a query-optimized read model. This gives separate read/write models without storing every domain event as the source of truth.

### When CQRS helps

- Read and write workloads have substantially different scaling needs.
- Query views combine or reshape data from multiple sources.
- Complex domain write rules should not be distorted to serve reporting queries.
- Read models need to be optimized independently for different consumers.

Avoid CQRS when a simple CRUD model is clear, traffic is modest, and read/write needs are similar. Extra models introduce synchronization, deployment, and operational work.

## 3. Event Sourcing fundamentals

An event store records an append-only sequence of accepted events for a stream or aggregate. Current state is derived by applying those events in order.

Example account history:

```text
AccountOpened(accountId, currency)
MoneyDeposited(accountId, amount=1000)
MoneyWithdrawn(accountId, amount=250)
MoneyDeposited(accountId, amount=400)
```

Derived balance:

```text
1000 - 250 + 400 = 1150
```

The event is a historical fact. Do not edit or delete an event to change the current business outcome. Record a new corrective event, with the original event reference and reason.

### Event-sourced write flow

```mermaid
sequenceDiagram
    participant C as Client
    participant A as Account Command Handler
    participant E as Event Store
    participant P as Projector
    participant R as Read Model
    C->>A: WithdrawMoney command
    A->>E: Load stream / current version
    E-->>A: Prior events or snapshot + events
    A->>A: Rehydrate aggregate and validate
    A->>E: Append MoneyWithdrawn (expected version)
    E-->>A: Append accepted
    E->>P: New event
    P->>R: Update account balance view
```

The command handler must validate the domain invariant before appending. The append should use an expected stream version or equivalent concurrency check so two concurrent commands do not both make decisions against the same stale state.

## 4. Aggregate rehydration and event application

An aggregate is reconstructed by:
1. Loading its snapshot, if available.
2. Loading subsequent events from the event stream.
3. Applying events in sequence to rebuild current state.
4. Evaluating the new command against that state.
5. Appending new events with optimistic concurrency protection.

Illustrative Java-style pseudocode:

```java
Account account = eventStore.load(accountId); // snapshot + later events
List<DomainEvent> newEvents = account.withdraw(command.amount());

eventStore.append(
    accountId,
    account.version(),
    newEvents
);
```

The `expectedVersion` protects against concurrent writes. If another command appended first, the append should fail with a concurrency conflict. The application then reloads and re-evaluates the command; it must not blindly append the stale decision.

Event handlers should be deterministic where practical. Avoid depending on current wall-clock time, random values, or external service responses during historical replay. Capture the facts needed to reproduce the accepted decision in the event.

## 5. Event store design concepts

An event store typically needs:
- Stream or aggregate identifier.
- Event ID and event type.
- Stream version / sequence number.
- Event payload and schema version.
- Occurrence timestamp.
- Metadata such as correlation and causation IDs.
- Append-only semantics and expected-version concurrency.
- Read by stream and, where needed, subscription or global position.
- Retention, backup, restore, access control, and audit procedures.

A generic relational table can store events, but a purpose-built event store may provide stream concurrency, subscriptions, and replay capabilities. Kafka is a distributed event log/broker, but it is not automatically a complete event store for aggregate rehydration and transactional stream semantics. Evaluate requirements before treating a broker topic as the authoritative event store.

## 6. Snapshots

Replaying a very long stream for every command or query can become expensive. A snapshot stores the aggregate state at a known stream version. Rehydration then loads the snapshot and applies only later events.

```mermaid
flowchart LR
    S[(Snapshot at version 500)] --> A[Load aggregate]
    E[(Events 501 to 520)] --> A
    A --> ST[Current state at version 520]
```

Snapshot guidance:
- A snapshot is a performance optimization, not the source of truth.
- Store the snapshot's stream version and schema/serialization version.
- Validate snapshots and retain the ability to rebuild them from events.
- Create snapshots based on measured stream length and load cost.
- Test recovery when a snapshot is missing or invalid.

Do not snapshot every event by default; measure the cost and choose a policy.

## 7. Projections and read models

A projection consumes events and builds a query-optimized representation.

Examples:
- Account balance and recent activity.
- Customer portfolio summary.
- Payment status dashboard.
- Daily transaction totals.
- Operations and reconciliation views.

A projection should be rebuildable from the event history if the event store and projection logic are retained. It should handle duplicates and ordering according to its subscription model.

### Projection processing

```mermaid
flowchart TB
    ES[(Event Store)] --> SUB[Event Subscription]
    SUB --> V[Validate / Deduplicate]
    V --> P[Projection Handler]
    P --> RM[(Read Database)]
    RM --> API[Query API]
```

A projection can lag behind the write side. Expose freshness information where it matters, and define how clients behave when a query view has not caught up.

## 8. Eventual consistency and read-your-writes

After a command is accepted, its projection may not be updated immediately. A subsequent query can temporarily return the previous state.

Possible strategies:
- Return the command result and accepted aggregate version.
- Return a `202 Accepted` plus operation/status resource for asynchronous processing.
- Let the client poll or subscribe until the read model reaches the required version.
- Use a command response view for immediate confirmation and the query model for later reads.
- For critical reads, query the authoritative command-side state when justified, while avoiding coupling all queries to the write model.

Do not promise immediate consistency if projections are asynchronous. Define the maximum acceptable projection lag and monitor it.

## 9. Event schema evolution

Events can outlive the application version that created them. Schema design must support historical data.

- Add optional fields with safe defaults where possible.
- Preserve the meaning of existing fields.
- Version event types deliberately for breaking changes.
- Keep upcasters or transformation logic for older event formats.
- Test old event payloads against current aggregate and projection code.
- Do not rely on the current database schema to interpret old event payloads.
- Document ownership, compatibility, and retention.

An upcaster transforms an older stored event representation into the current in-memory representation during reading; it does not rewrite the original historical fact.

## 10. Corrections, privacy, and audit

Event Sourcing creates strong auditability, but append-only history introduces governance challenges:
- Correct errors by appending compensating or corrective events.
- Restrict access to event streams and sensitive metadata.
- Avoid storing unnecessary PII or secrets in immutable event payloads.
- Prefer tokens or references for sensitive data where appropriate.
- Define retention, legal hold, deletion, and data minimization policies before adopting the pattern.
- Consider whether sensitive data must be held separately so it can be governed without rewriting historical business facts.
- Encrypt data at rest and in transit, and audit reads as well as writes where required.

Append-only does not mean unrestricted access or indefinite retention. Legal, privacy, and regulatory requirements must be reconciled with the storage design.

## 11. Banking account example

A simple event-sourced account might record:

| Event | Meaning | Balance effect |
|---|---|---:|
| `AccountOpened` | Account established with currency | Establish initial state |
| `MoneyDeposited` | Deposit accepted and posted to account | + amount |
| `MoneyWithdrawn` | Withdrawal accepted and posted | - amount |
| `FundsReserved` | Funds earmarked for a pending operation | Reduce available balance |
| `FundsReleased` | Reservation released | Increase available balance |
| `TransferCompleted` | Transfer business process completed | Depends on ledger/accounting model |
| `AccountFrozen` | Account restricted | No direct balance effect |

Do not infer ledger accounting solely from a UI balance event. The ledger remains governed by its own accounting model and invariants. Be explicit whether an event describes a request, authorization, reservation, posting, or final settlement.

## 12. Operational concerns and NFRs

| Concern | Design question / metric |
|---|---|
| Command latency | p95/p99 command validation and append time |
| Stream growth | Events per aggregate and replay duration |
| Concurrency | Expected-version conflicts and retry rate |
| Projection freshness | Event-to-read-model lag |
| Projection health | Processing errors, retries, backlog, checkpoint position |
| Rebuild | Time to rebuild a projection from history |
| Availability | Event-store read/write availability and recovery behavior |
| Durability | Replication, backup, restore, and RPO/RTO |
| Audit | Ability to reconstruct a business decision and its causation |
| Security | Access to event payloads and sensitive metadata |

Plan for projection rebuild capacity separately from normal production consumption. A full replay can create load on the event store and downstream databases.

## 13. Anti-patterns

- **Event Sourcing everywhere:** use it for simple CRUD without a business need.
- **CQRS equals two databases:** separation is about models; physical stores are a choice.
- **Mutable history:** edit or delete historical events to correct current state.
- **Unversioned events:** change payload meaning and break old streams.
- **Nondeterministic replay:** call external services or use current time while rebuilding state.
- **No concurrency control:** append decisions based on stale aggregate state.
- **Unbounded streams:** never snapshot or measure replay cost.
- **Projection as source of truth:** trust a lagging read model for a critical invariant.
- **No rebuild test:** assume projections can be recreated without testing.
- **PII in immutable events:** store sensitive data without a lifecycle and access plan.
- **Broker equals event store:** assume a transport log automatically provides all event-store semantics.

## 14. Architecture decision record exercise

Create an ADR deciding whether a bank account or payment capability should use Event Sourcing, CQRS, both, or neither.

Include:
- Business audit and history requirements.
- Domain invariants and aggregate boundaries.
- Command model and event store requirements.
- Event naming, schema evolution, and version policy.
- Optimistic concurrency strategy.
- Snapshot policy.
- Projection/read-model design and rebuild strategy.
- Read-your-writes and freshness expectations.
- Privacy, retention, and deletion requirements.
- Operational costs, recovery, and team capability.
- Alternatives: CRUD with audit table, CDC/outbox, and CQRS without Event Sourcing.

## 15. Hands-on exercises

1. Define an `Account` aggregate and events for opening, depositing, withdrawing, and reserving funds.
2. Implement event application to rehydrate aggregate state.
3. Add an expected-version check to event append.
4. Simulate two concurrent withdrawals and prove the balance invariant is preserved.
5. Create a snapshot at a chosen stream version and load later events.
6. Build an account-balance projection and recent-activity projection.
7. Make the projection idempotent and restartable from a checkpoint.
8. Rebuild a projection from the event history and compare results.
9. Add a new optional event field and support old payloads.
10. Measure projection lag and replay duration with realistic event volumes.

## 16. Architect-level interview questions

1. What is Event Sourcing, and when would you avoid it?
2. How is Event Sourcing different from audit logging?
3. What is CQRS, and can you use it without Event Sourcing?
4. How do you rebuild aggregate state from events?
5. Why is optimistic concurrency needed for event append?
6. What are snapshots and why are they not the source of truth?
7. How do you build and rebuild projections?
8. How do you handle eventual consistency and read-your-writes?
9. How do you evolve event schemas without breaking historical streams?
10. How do you correct an incorrect financial event?
11. Why is Kafka not automatically a complete event store?
12. How do you protect PII in immutable event histories?
13. How would you handle a projection that is several hours behind?
14. How do you test deterministic replay?
15. How would you decide between CRUD + audit table and Event Sourcing for a banking ledger?

## 17. Suggested interview answer

**Question: Would you use Event Sourcing and CQRS for a banking account platform?**

“I would not apply both patterns by default. I would first establish whether the account capability has a strong need for complete business history, reconstruction of past decisions, and complex state transitions. If those needs justify Event Sourcing, I would model an aggregate with immutable events, use expected-version concurrency checks, and define event schema evolution and snapshot policies.

For read-heavy use cases such as account summaries and transaction history, I would use CQRS projections shaped for each query. Those projections would be rebuildable and idempotent, with explicit freshness SLOs because they may lag behind the write side. Commands would validate financial invariants against authoritative aggregate state rather than a stale projection.

I would also evaluate privacy and retention carefully because immutable event history is difficult to change. If complete event history is not a real business requirement, a conventional relational model with an audit trail and outbox may be simpler and safer. The choice should be driven by domain needs, not by pattern popularity.”

## 18. Completion criteria

- [ ] Event Sourcing and CQRS are understood as separate patterns.
- [ ] Command and query responsibilities are clearly separated.
- [ ] Aggregate rehydration and expected-version concurrency are defined.
- [ ] Event schema evolution and replay compatibility are planned.
- [ ] Snapshot and projection rebuild strategies are tested.
- [ ] Read-model freshness and read-your-writes behavior are explicit.
- [ ] Corrections preserve historical audit facts.
- [ ] Privacy, retention, and sensitive data handling are addressed.
- [ ] Operational replay, recovery, and monitoring are measurable.
- [ ] Pattern adoption is justified against simpler alternatives.
