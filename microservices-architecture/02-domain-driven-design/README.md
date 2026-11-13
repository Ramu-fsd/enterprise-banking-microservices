# 02 – Domain-Driven Design (DDD) for Microservices

A practical, architect-level introduction to using Domain-Driven Design (DDD) to discover business boundaries and design cohesive services. Examples use a banking and payment domain.

## Learning objectives

- Understand the domain, subdomains, and bounded contexts.
- Use a ubiquitous language with business and engineering teams.
- Distinguish entities, value objects, aggregates, and domain services.
- Define aggregate roots and transactional invariants.
- Model domain events and distinguish them from integration events.
- Use context maps to describe relationships between bounded contexts.
- Apply DDD to microservice decomposition without turning every entity into a service.

## 1. Why DDD matters in microservices

A common microservices failure is decomposing a system around technical layers or database tables rather than business capabilities. DDD provides a way to understand the business domain, model its rules, and identify boundaries where language, data, and behavior are cohesive.

DDD does not prescribe a particular number of services. A bounded context is a model boundary; it may map to one service, several services, or a module inside a modular monolith. Deployment boundaries should be chosen after considering ownership, scale, operational cost, and independent change needs.

## 2. Domain and subdomains

The **domain** is the business area the software supports. A **subdomain** is a distinct part of that business problem.

Example banking domain:

| Subdomain | Business purpose | Typical classification |
|---|---|---|
| Customer Management | Maintain customer identity and profile | Supporting or core, depending on institution |
| Account Management | Manage account lifecycle and status | Core |
| Payments | Initiate and manage payment lifecycle | Core |
| Ledger | Record authoritative financial postings | Core |
| Fraud and Risk | Assess suspicious activity and risk | Core or supporting |
| Notifications | Deliver customer communications | Generic/supporting |
| Reporting | Provide regulatory and operational reports | Supporting |

Classification is contextual. The business strategy and competitive differentiation determine whether a subdomain is core, supporting, or generic.

### Three common subdomain categories

- **Core:** provides strategic differentiation; deserves deep domain investment.
- **Supporting:** necessary to the business but not the main differentiator.
- **Generic:** common capability that may be bought, reused, or implemented with standard solutions.

## 3. Bounded contexts

A bounded context is an explicit boundary within which a domain model and its language have a consistent meaning.

For example, the word `Account` may mean different things:

- In Customer Management, it may be a relationship or customer-facing product association.
- In Payments, it may be a source or destination for a transfer.
- In Ledger, it may be an accounting account used to classify debit and credit entries.

Do not force all contexts to share one giant `Account` class or database schema. Model each context according to its own business rules and integrate through explicit contracts.

### Illustrative context boundaries

```mermaid
flowchart TB
    C[Customer Context]
    A[Account Context]
    P[Payment Context]
    L[Ledger Context]
    R[Risk Context]
    N[Notification Context]

    C --> A
    P --> A
    P --> R
    P --> L
    P --> N
    L --> N
```

The arrows represent illustrative dependencies or information flows, not direct database access. The actual direction and interaction style must be defined by each use case.

## 4. Ubiquitous language

Ubiquitous language is the shared vocabulary used by domain experts, product owners, analysts, developers, testers, and architects within a bounded context.

Example for Payments:

| Term | Agreed meaning |
|---|---|
| Payment Request | A command asking the system to initiate a payment |
| Payment | A business process with a lifecycle and status |
| Authorization | Approval to proceed under defined controls |
| Posting | Recording financial entries in the ledger |
| Settlement | Completion of an obligation between financial institutions |
| Reversal | A compensating financial operation that offsets an earlier posting |

Do not assume these terms mean the same thing across every organization. Run domain workshops and document the language with business stakeholders.

Good practices:
- Use business terms in code, API contracts, event names, and tests.
- Record synonyms and ambiguous terms.
- Resolve conflicting definitions within the relevant context.
- Avoid technical terms such as `DataObject1` as substitutes for business concepts.

## 5. Building blocks of a domain model

### 5.1 Entity

An entity has a stable identity and lifecycle. Its attributes may change while its identity remains the same.

Example: `Payment` identified by `paymentId`.

Two Payment objects with the same ID represent the same business entity even if their mutable status or metadata differs.

### 5.2 Value object

A value object is defined by its attributes rather than a unique identity. It is typically immutable and compared by value.

Examples:
- `Money(amount, currency)`
- `AccountNumber` (when modeled as a validated value)
- `PaymentReference`
- `Address`

For financial systems, represent money with decimal arithmetic and an explicit currency. Do not use binary floating-point types for monetary values.

### 5.3 Aggregate and aggregate root

An aggregate is a consistency boundary containing related domain objects. The aggregate root is the only entry point for changes that must preserve the aggregate's invariants.

Example:
- Aggregate root: `Payment`
- Internal objects: payment instructions and lifecycle details

Possible invariants:
- A payment amount must be positive.
- A completed payment cannot transition back to `INITIATED`.
- A payment cannot be posted twice for the same posting reference.

These are illustrative. Real payment lifecycle rules require domain approval.

### 5.4 Domain service

A domain service expresses domain logic that does not naturally belong to one entity or value object.

Example: a payment eligibility policy that evaluates multiple domain concepts. Keep orchestration and infrastructure calls out of pure domain logic where possible.

### 5.5 Repository

A repository provides an abstraction for retrieving and persisting aggregate roots. It should express domain-oriented operations rather than expose arbitrary database mechanics to the domain model.

### 5.6 Domain event

A domain event records something meaningful that happened within a bounded context, typically named in the past tense:
- `PaymentInitiated`
- `PaymentAuthorized`
- `PaymentRejected`
- `LedgerEntryPosted`

A domain event can be internal to the context. It is not automatically a public integration contract.

## 6. Aggregate design and consistency

Aggregates should be small enough to protect a meaningful set of invariants without requiring large object graphs or high-contention locks.

Rules of thumb:
- Keep strong transactional invariants inside one aggregate where practical.
- Reference another aggregate by identity, not by embedding its entire object graph.
- Do not make every database relationship an aggregate boundary.
- Use eventual consistency and domain/integration events between aggregates when the business allows it.
- Revisit aggregate boundaries when contention, transaction scope, or invariant ownership becomes problematic.

Example: Payment aggregate owns payment lifecycle state. Ledger owns accounting postings. Payment should not directly mutate Ledger's aggregate or tables.

## 7. Domain events vs integration events

| Aspect | Domain event | Integration event |
|---|---|---|
| Scope | Inside a bounded context | Shared across context/service boundary |
| Purpose | Express a domain fact to local handlers | Communicate a business fact to other systems |
| Contract | Can evolve with internal model | Requires compatibility and governance |
| Payload | May contain rich internal details | Should expose only required, stable information |
| Publication | May remain in-process | Commonly published through Kafka or another broker |

Example:
- Internal domain event: `PaymentAuthorizationPolicyEvaluated`.
- Integration event: `PaymentAuthorized`.

Do not publish every internal domain event. Define a deliberate integration contract and avoid exposing private domain model structures.

## 8. Context mapping

A context map describes how bounded contexts relate and integrate.

Common patterns:

- **Customer/Supplier:** downstream context depends on an upstream context; teams coordinate priorities and contracts.
- **Conformist:** downstream adopts the upstream model because it cannot influence it.
- **Anti-Corruption Layer (ACL):** translates an external model into the local domain model.
- **Open Host Service:** upstream exposes a well-defined protocol for multiple consumers.
- **Published Language:** shared, documented interchange model.
- **Shared Kernel:** two contexts deliberately share a small model subset; requires tight governance and is best kept small.
- **Separate Ways:** contexts remain independent when integration has insufficient value.

### Example context map

```mermaid
flowchart LR
    EXT[External Payment Network]
    ACL[Payment Network ACL]
    PAY[Payment Context]
    ACC[Account Context]
    LED[Ledger Context]

    EXT --> ACL --> PAY
    PAY --> ACC
    PAY --> LED
```

The ACL protects the Payment domain from external network terminology, formats, and protocol changes.

## 9. DDD and microservice boundaries

A practical service-boundary discovery process:

1. Identify business capabilities and major workflows.
2. Discover subdomains and classify core/supporting/generic areas.
3. Identify bounded contexts and define their language.
4. Assign ownership of business rules and authoritative data.
5. Map dependencies and integration relationships.
6. Identify consistency boundaries and transaction requirements.
7. Evaluate team ownership, deployment independence, scaling, and operational cost.
8. Choose which contexts should become deployable services now; keep others modular if appropriate.

Avoid these mistakes:
- One microservice per entity or table.
- A single shared domain model used by all services.
- A bounded context automatically becoming a separate deployment.
- Splitting a business invariant across multiple services without a consistency strategy.
- Treating a context map as merely a network topology diagram.

## 10. Banking example: payment lifecycle

An illustrative Payment context might own:

- Payment ID and customer request reference.
- Source and destination account references.
- Amount and currency.
- Payment lifecycle state.
- Business validation and state-transition rules.

An illustrative lifecycle:

```mermaid
stateDiagram-v2
    [*] --> INITIATED
    INITIATED --> VALIDATING
    VALIDATING --> REJECTED
    VALIDATING --> AUTHORIZED
    AUTHORIZED --> PROCESSING
    PROCESSING --> COMPLETED
    PROCESSING --> FAILED
    COMPLETED --> REVERSAL_PENDING
    REVERSAL_PENDING --> REVERSED
```

This is an example, not a canonical payment state machine. Distinguish authorization, posting, clearing, settlement, and reversal according to the payment rail and business process.

Potential context ownership:
- Account context: account eligibility and status.
- Risk context: fraud/risk decision.
- Payment context: payment orchestration and lifecycle.
- Ledger context: debit/credit accounting entries.
- Notification context: delivery and communication status.

## 11. ADR exercise: who owns the payment balance?

**Question:** Should Payment service calculate and persist the authoritative account balance?

Options:
- A. Payment owns account balance.
- B. Account owns account balance and exposes balance/availability capabilities.
- C. Ledger owns accounting entries and derives balances; Account exposes business-facing balance views.

**Suggested direction:** Keep accounting ownership in Ledger and account lifecycle/availability rules in the appropriate Account or ledger domain boundary. The precise split depends on the bank's accounting model, performance requirements, and product semantics. Payment should not silently become the owner of account balances.

Document:
- Context and business invariants.
- Options considered.
- Decision and rationale.
- Consistency and latency implications.
- Operational and migration consequences.

## 12. Interview questions

1. What is a bounded context?
2. How do you identify bounded contexts in a banking application?
3. What is the difference between a subdomain and a bounded context?
4. Explain entity vs value object with a payment example.
5. What is an aggregate root and why is it important?
6. How do you choose aggregate boundaries?
7. What is the difference between a domain event and an integration event?
8. What is an Anti-Corruption Layer?
9. Does every bounded context need to become a microservice?
10. How does DDD help prevent a distributed monolith?

### Model answer: Does every bounded context become a microservice?

No. A bounded context defines a model and language boundary, not necessarily a deployment boundary. I use DDD to discover ownership and consistency boundaries first. Then I evaluate independent deployment, scaling, team ownership, failure isolation, and operational cost. A context can initially be a module in a modular monolith and be extracted later when there is a measurable reason. This avoids creating distributed-system complexity before it provides business value.

## 13. Hands-on exercises

1. List the subdomains for a retail banking platform and classify them as core, supporting, or generic.
2. Define bounded contexts for Customer, Account, Payment, Ledger, Risk, and Notification.
3. Create a ubiquitous-language glossary for Payment.
4. Model `Payment`, `Money`, and `PaymentReference` as entity/value-object candidates.
5. Define three invariants for the Payment aggregate.
6. Draw a context map including an external payment network and an Anti-Corruption Layer.
7. Identify domain events and integration events for a payment lifecycle.
8. Decide whether each bounded context should be a module or independently deployed service and justify the decision.

## Completion criteria

You should be able to facilitate a domain discovery discussion, explain context boundaries, model aggregates and invariants, design integration contracts, and defend why a bounded context should or should not become a microservice.

## Next section

`03-service-decomposition-patterns/` – decomposition by business capability, subdomain, team ownership, data boundaries, and workflow; extraction strategies and anti-patterns.
