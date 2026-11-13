# 08 - Distributed Transactions and Saga

## 1. Why distributed transactions are difficult

In a monolith, several database changes may be committed in one local ACID transaction. In microservices, each service owns its data and commits independently. A business workflow that spans services therefore cannot normally rely on one local database transaction to make every participant succeed or fail together.

Example: a customer transfers money from Account A to Account B. The workflow may involve transfer orchestration, debit, credit, ledger posting, fraud controls, and notifications. A failure after the debit but before the credit must be handled as a business process—not by pretending the two databases share one transaction.

Core distinction:
- **Local transaction:** atomic work inside one service's transactional resource.
- **Distributed business transaction:** a sequence of local transactions across service boundaries, with explicit progress and recovery behavior.
- **Saga:** a sequence of local transactions with compensating actions for business recovery when a later step cannot complete.

A Saga does not provide global ACID isolation. Intermediate states may be visible, and compensation is a new business action rather than a time machine that erases history.

## 2. Why not share one database transaction?

Possible approaches and trade-offs:

| Approach | Benefits | Limitations |
|---|---|---|
| Shared database/schema | Simple initial joins and transactions | Tight coupling, shared release and ownership boundaries |
| Distributed two-phase commit (2PC) | Atomic commit across supported transactional participants | Coordination, blocking/availability concerns, operational complexity, limited support across modern service resources |
| Saga | Services retain local ownership; supports long-running workflows | Eventual consistency, compensation design, duplicate handling, workflow state and recovery complexity |
| Outbox + messaging | Reliable publication from a service's local transaction | Does not alone make a multi-service workflow atomic |

Use a shared database or distributed transaction only when the consistency requirement and technology support justify the coupling. Do not select Saga merely because it is fashionable.

## 3. Two-phase commit (2PC)

2PC uses a coordinator and participants:

```mermaid
sequenceDiagram
    participant C as Transaction Coordinator
    participant P1 as Participant A
    participant P2 as Participant B
    C->>P1: PREPARE
    C->>P2: PREPARE
    P1-->>C: YES / prepared
    P2-->>C: YES / prepared
    C->>P1: COMMIT
    C->>P2: COMMIT
```

If a participant votes no, the coordinator requests rollback. If a coordinator or network failure occurs after participants prepare, participants may remain prepared while waiting for the final decision. This can hold resources and affect availability.

Architectural cautions:
- Participants and resources must support the protocol.
- Coordinator recovery and durable decision logging are essential.
- Network partitions and timeouts need explicit treatment.
- Long-running workflows are generally a poor fit.
- Do not assume a Kafka transaction, HTTP call, and relational database transaction automatically participate in one 2PC transaction.

2PC is a commit protocol, not the same thing as a Saga.

## 4. Saga pattern fundamentals

A Saga is a business workflow made of local transactions. Each successful step advances the workflow. If a later step cannot proceed, the system invokes compensating actions for completed steps where business semantics allow.

Example transfer:

| Step | Forward action | Possible compensation |
|---|---|---|
| 1 | Reserve/debit source funds | Release reservation or credit back |
| 2 | Credit destination account | Reverse credit with a traceable adjustment |
| 3 | Post ledger entries | Post correcting/reversal entries, never erase audit history |
| 4 | Mark transfer complete | Move workflow to a failed/reversed terminal state if business rules require |

The exact sequence depends on the ledger and accounting model. A financial correction should normally be represented by a new auditable entry, not by deleting the original record.

### Saga lifecycle

```mermaid
flowchart TD
    S[Start Saga] --> T1[Local transaction 1]
    T1 -->|Success| T2[Local transaction 2]
    T1 -->|Failure| F[Failure handling]
    T2 -->|Success| T3[Local transaction 3]
    T2 -->|Failure| C1[Compensate step 1]
    C1 --> F
    T3 -->|Success| D[Completed]
    T3 -->|Failure| C2[Compensate step 2]
    C2 --> C1
    C1 --> F
```

Compensation is not always a literal inverse. For example, a notification already delivered cannot be unsent; a settlement may require a separate reversal process. Define a business response for every failure point.

## 5. Choreography vs orchestration

### Choreography

Services react to events and publish the next event.

```mermaid
flowchart LR
    T[Transfer Service] -->|TransferRequested| B[(Broker)]
    B --> D[Debit Service]
    D -->|FundsDebited| B
    B --> C[Credit Service]
    C -->|FundsCredited| B
    B --> L[Ledger Service]
    L -->|TransferLedgerPosted| B
    B --> T
```

Advantages:
- No central workflow coordinator.
- Participants are loosely coupled through event contracts.
- Suitable for a small number of straightforward reactions.

Challenges:
- End-to-end flow is distributed across services.
- Workflow state and failure diagnosis can be difficult.
- Event chains can become hard to reason about as participants grow.
- Ownership of timeout and compensation decisions must remain clear.

### Orchestration

A Saga orchestrator tracks workflow state and sends commands to participants.

```mermaid
flowchart TB
    API[Transfer API] --> O[Transfer Saga Orchestrator]
    O -->|Reserve funds| D[Debit Service]
    D -->|Result| O
    O -->|Credit destination| C[Credit Service]
    C -->|Result| O
    O -->|Post transfer entries| L[Ledger Service]
    L -->|Result| O
    O -->|Complete| API
```

Advantages:
- Central view of workflow state and transitions.
- Explicit timeout, retry, and compensation decisions.
- Easier to inspect long-running process progress.

Challenges:
- Orchestrator is a critical component to make highly available and recoverable.
- It must not become a domain monolith.
- Command and result contracts still need independent versioning.
- Persist workflow state before relying on it for recovery.

Choose choreography for simple, well-understood event reactions. Choose orchestration when the workflow has many steps, branching, deadlines, compensation, or a need for an explicit operational view.

## 6. Compensation design

For each forward action, specify:
- What durable state was changed?
- Is the action reversible, compensatable, or irreversible?
- What is the compensating business action?
- Can compensation itself fail or time out?
- Is it safe to retry compensation?
- How is the correction audited?
- What happens if a downstream event has already escaped?
- Who handles manual repair or escalation?

Examples:
- Release a reserved balance.
- Create a compensating credit or debit entry.
- Cancel a pending instruction.
- Issue a refund rather than deleting a completed payment.
- Send a corrective notification if a prior notification was misleading.

Never use compensation to erase an immutable financial audit trail.

## 7. Reliability: outbox, inbox, idempotency

A Saga depends on reliable command/event delivery and safe retry behavior.

### Transactional outbox

The service writes its business state and an outbox row in one local database transaction. A relay publishes the outbox record. This prevents the dual-write failure where the database commits but event publication is lost, or the event is published before the database commit.

### Inbox and idempotent processing

A participant may receive the same command or event more than once. Use a stable message/command ID and record processed IDs transactionally with the local business update. A duplicate should return or reproduce the prior result rather than repeat the financial effect.

### Idempotency key

For an externally initiated transfer, accept a client-supplied or server-issued idempotency key scoped to the caller and operation. Persist the key, request fingerprint, and outcome. Reusing a key with a materially different request should be rejected.

Do not assume broker-level exactly-once features make an external database update and a downstream side effect exactly once.

## 8. Workflow state, timeouts, and retries

Persist enough state to recover after process restart:
- Saga ID and business reference.
- Current state and completed steps.
- Command/event IDs and correlation/causation IDs.
- Attempt count and next retry time.
- Deadlines and timeout status.
- Compensation progress and errors.
- Final outcome and audit metadata.

Retry only transient failures, with bounded exponential backoff and jitter. Use a deadline so a workflow cannot remain pending forever. Distinguish:
- Business rejection (for example, insufficient funds): normally not retried.
- Transient technical failure: may be retried.
- Unknown outcome (timeout after request may have succeeded): query/reconcile using an idempotent operation ID before issuing a new action.
- Permanent technical failure: move to a controlled failure/compensation or manual-review path.

## 9. Transfer workflow example

Illustrative orchestrated flow:

1. Client submits transfer with an idempotency key.
2. Transfer service creates a `PENDING` transfer and starts a Saga.
3. Debit service reserves or debits source funds using a unique command ID.
4. On success, the orchestrator records the result and requests destination credit.
5. Credit service applies the credit idempotently.
6. Ledger service records the required balanced entries.
7. Transfer is marked `COMPLETED`.
8. If credit fails permanently after debit, the orchestrator initiates a compensating source credit or release according to the accounting design.
9. If compensation fails, the workflow enters `COMPENSATION_PENDING` and raises an operational alert for retry or manual intervention.

Example state model:

```text
RECEIVED
  -> DEBIT_PENDING
  -> DEBITED
  -> CREDIT_PENDING
  -> CREDITED
  -> LEDGER_PENDING
  -> COMPLETED

Failure paths:
  -> COMPENSATION_PENDING
  -> COMPENSATING
  -> COMPENSATED

Exceptional terminal/operational states:
  -> REJECTED
  -> MANUAL_REVIEW
  -> FAILED
```

A state name must have a precise business meaning. For example, `DEBITED` must specify whether funds are reserved, available balance is reduced, and/or a ledger entry is posted.

## 10. Consistency and concurrency hazards

Saga does not isolate intermediate states from other business operations. Design for:
- Concurrent transfers against the same account.
- Duplicate requests and out-of-order messages.
- Balance reservations and available-balance calculations.
- Competing updates to the same aggregate.
- Stale read models.
- Compensation racing with a late success response.
- Timeout where the participant completed but the reply was lost.

Use local database constraints, optimistic/pessimistic concurrency controls, aggregate versioning, reservations, and explicit workflow state transitions. A Saga is not a substitute for atomic invariants inside the service that owns the data.

## 11. Monitoring and operational recovery

Measure:
- Active Sagas by state and age.
- Workflow completion and failure rates.
- Time spent in each step.
- Retry and timeout counts.
- Compensation success/failure rates.
- Workflows past business deadlines.
- Duplicate command/event rates.
- Manual-review queue size and age.

Runbooks should cover:
- Finding a Saga by transfer/payment ID.
- Inspecting step history and correlation IDs.
- Determining whether a timed-out command succeeded.
- Safely retrying a step or compensation.
- Pausing a broken workflow version.
- Replaying messages without duplicating effects.
- Reconciling workflow state with authoritative ledger/account records.
- Escalating unresolved financial differences.

Never manually change a Saga state without reconciling the authoritative business records and preserving an audit trail.

## 12. NFR design considerations

| NFR | Design question |
|---|---|
| Throughput | How many new workflows and step messages per second at peak? |
| Latency | What is the target time for synchronous acceptance and final completion? |
| Durability | Is workflow state durable before commands are dispatched? |
| Availability | Can the orchestrator fail over without losing workflow progress? |
| Recovery | How quickly can pending workflows resume after an outage? |
| Consistency | Which intermediate states may be visible to customers or other services? |
| Correctness | How are duplicate, late, and out-of-order results handled? |
| Auditability | Can every forward and compensating action be reconstructed? |
| Security | Are commands authenticated, authorized, and protected from tampering? |
| Operability | Are stuck workflows and failed compensations detected promptly? |

Define separate SLOs for request acceptance and end-to-end business completion. A fast HTTP 202 response does not mean the transfer has completed.

## 13. Anti-patterns

- **Pretend global transaction:** assume independent databases commit atomically.
- **Compensation as delete:** erase financial history rather than post a correction.
- **No durable workflow state:** lose progress when an orchestrator restarts.
- **Blind retry:** repeat a debit or credit without idempotency.
- **No timeout policy:** leave workflows pending forever.
- **Unbounded compensation chain:** create an uncontrolled cascade of corrective actions.
- **Over-centralized orchestrator:** move all business rules into one coordinator.
- **Event maze:** use choreography for a complex process with no clear owner.
- **Ignore late responses:** compensate a step and later accept a delayed success as if nothing changed.
- **No reconciliation:** trust workflow status without checking authoritative financial records.

## 14. Architecture decision record exercise

Create an ADR for a bank transfer workflow.

Include:
- Business invariants and acceptable intermediate states.
- Local transaction boundaries and data owners.
- Choreography versus orchestration decision.
- Saga state model and durable persistence.
- Forward commands and compensating actions.
- Idempotency keys and duplicate handling.
- Timeout, retry, unknown-outcome, and manual-review policies.
- Outbox/inbox implementation.
- Audit and reconciliation approach.
- Availability, latency, throughput, and recovery objectives.
- Alternatives considered, including 2PC and a single transactional service.

## 15. Hands-on exercises

1. Model a transfer Saga with debit, credit, ledger posting, and completion.
2. Draw both choreography and orchestration diagrams for the same workflow.
3. Define forward and compensating actions for each step.
4. Implement an idempotent debit command handler using a unique command ID.
5. Persist Saga state and resume an in-progress workflow after restart.
6. Simulate a timeout where the debit succeeded but the response was lost.
7. Simulate a credit failure and execute compensation.
8. Simulate compensation failure and route the workflow to manual review.
9. Add correlation IDs and a step-history audit record.
10. Write reconciliation checks comparing Saga state with authoritative account and ledger records.

## 16. Architect-level interview questions

1. Why are distributed transactions difficult in microservices?
2. Explain 2PC and why it can be unsuitable for long-running workflows.
3. What is a Saga and what consistency guarantees does it provide?
4. What is a compensating transaction? Is it always the inverse of the forward action?
5. Compare Saga choreography and orchestration.
6. How do you make debit and credit commands idempotent?
7. How do you handle a timeout when the participant may have completed the operation?
8. What happens if compensation fails?
9. How do you recover an orchestrator after a crash?
10. How do you handle duplicate and out-of-order messages?
11. How do you prevent concurrent transfers from violating balance invariants?
12. Why is an outbox useful in a Saga?
13. How do you expose intermediate workflow states to clients?
14. What operational metrics identify stuck Sagas?
15. How would you reconcile a transfer marked completed when the ledger posting is missing?

## 17. Suggested interview answer

**Question: How would you design a reliable inter-service fund transfer?**

“I would model the transfer as a Saga because debit, credit, and ledger services own independent data stores and cannot be assumed to share one ACID transaction. I would define the business invariants first, including how funds are reserved, when they become available, and what constitutes final completion.

For a multi-step workflow with explicit deadlines and compensation, I would generally use a durable orchestrator. It would persist each state transition before dispatching the next command. Each participant would process commands idempotently using stable command IDs, and reliable event publication would use an outbox. The orchestrator would distinguish business rejection, transient failure, and unknown outcome.

If the destination credit fails after the source debit, the workflow would execute a business-approved compensation, such as releasing a reservation or posting a compensating credit. If compensation also fails, the transfer would enter a visible manual-review state with alerts and reconciliation. I would never delete ledger history to simulate rollback.

Finally, I would monitor workflow age, completion time, retries, timeouts, compensation failures, and reconciliation differences. The design would explicitly document intermediate states and customer-facing status so that an accepted transfer is not incorrectly presented as a completed transfer.”

## 18. Completion criteria

- [ ] Local transaction boundaries and service data ownership are clear.
- [ ] Business invariants and allowed intermediate states are documented.
- [ ] Saga choreography/orchestration choice is justified.
- [ ] Every forward step has failure and compensation semantics.
- [ ] Workflow state is durable and restart-safe.
- [ ] Commands and consumers are idempotent.
- [ ] Unknown outcomes and late responses are handled.
- [ ] Retries, deadlines, and manual-review paths are defined.
- [ ] Financial corrections preserve audit history.
- [ ] Monitoring and reconciliation can detect stuck or inconsistent workflows.
