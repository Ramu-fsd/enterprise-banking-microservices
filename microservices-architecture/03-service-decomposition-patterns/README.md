# 03 – Service Decomposition Patterns

Architect-level guidance for deciding how to split a system into services, how to avoid poor boundaries, and how to extract services safely. Examples use an enterprise banking and payment platform.

## Learning objectives

- Compare decomposition by business capability, subdomain, workflow, and data ownership.
- Identify service boundaries using business cohesion and change patterns.
- Understand team ownership and the impact of Conway's Law.
- Recognize service decomposition anti-patterns.
- Choose between a modular monolith and independently deployable services.
- Plan incremental extraction using the Strangler Fig pattern.
- Evaluate service boundaries using NFRs, operational cost, and dependency analysis.

## 1. Why service decomposition is difficult

Decomposition is not primarily a code-packaging exercise. A good boundary should align:
- Business responsibility and language.
- Data ownership and consistency invariants.
- Change frequency and release cadence.
- Team ownership and operational accountability.
- Scaling and availability characteristics.

A poor boundary creates chatty calls, shared database access, synchronized releases, and unclear ownership. These symptoms often produce a distributed monolith: many deployables, but one tightly coupled system.

## 2. Decomposition by business capability

A business capability describes what an organization does, not how it implements the function.

Example banking capabilities:

| Capability | Candidate service | Responsibility |
|---|---|---|
| Customer management | Customer Service | Customer profile and lifecycle |
| Account management | Account Service | Account status and product association |
| Payment processing | Payment Service | Payment initiation and lifecycle |
| Financial accounting | Ledger Service | Authoritative financial postings |
| Fraud assessment | Risk Service | Risk decision and case management |
| Customer communication | Notification Service | Delivery orchestration and status |

Do not create one service for every verb or table. Group behavior that changes together and belongs to one domain model.

## 3. Decomposition by subdomain and bounded context

Use DDD to identify core, supporting, and generic subdomains, then define bounded contexts with consistent language and model ownership.

Example:
- Payment context owns payment lifecycle rules.
- Ledger context owns accounting entries and posting invariants.
- Risk context owns risk assessment rules.
- Notification context owns communication delivery.

A bounded context is a domain boundary, not automatically a deployment boundary. Multiple contexts may initially be modules in one deployable application. Extract only when independent ownership, deployment, scaling, or isolation justifies the cost.

## 4. Decomposition by workflow

Map a business workflow and identify which capabilities own each decision and state transition.

Illustrative payment workflow:

```mermaid
flowchart TD
    A[Receive payment request] --> B[Validate payment]
    B --> C[Check account eligibility]
    C --> D[Evaluate fraud risk]
    D --> E[Authorize payment]
    E --> F[Post ledger entries]
    F --> G[Notify customer]
```

Possible ownership:
- Payment owns the orchestration and payment lifecycle.
- Account owns account eligibility and account rules.
- Risk owns risk decisions.
- Ledger owns financial postings.
- Notification owns delivery.

The workflow does not imply that each step must be a synchronous REST call. Choose APIs or events based on latency, consistency, and business requirements.

## 5. Decomposition by data ownership

Data ownership is a strong boundary signal.

Principles:
- Each service owns its authoritative write model.
- Other services do not update its tables directly.
- Consumers use APIs, published events, or purpose-built read models.
- Data duplication for local reads is acceptable when ownership and freshness semantics are explicit.
- Cross-service reporting should use governed data products or read models, not uncontrolled joins against operational databases.

Example:
- Payment owns payment state.
- Ledger owns ledger entries.
- Account owns account lifecycle and product details.

A service boundary is weak if two services routinely need to update the same rows to complete one business operation.

## 6. Decomposition by change cadence and scaling profile

Consider whether capabilities:
- Change for different business reasons.
- Have different release approval requirements.
- Need different runtime resources.
- Have different peak traffic patterns.
- Need different availability or security boundaries.

Example:
- Notification delivery may experience bursts and scale independently.
- Ledger posting may prioritize correctness, auditability, and controlled throughput.
- Fraud scoring may require CPU-intensive model inference or specialized infrastructure.

Different scaling profiles can justify separate deployment, but do not split a service based on hypothetical scale without evidence.

## 7. Team ownership and Conway's Law

Conway's Law observes that system designs tend to reflect the communication structures of the organizations that build them.

Practical implications:
- Assign a clear owning team to each service.
- Align team boundaries with business capabilities where possible.
- Make teams accountable for build, deploy, production health, and support.
- Avoid requiring many teams to coordinate every small change.
- Do not create services without a team capable of operating them.

A service with no clear owner is an operational risk.

## 8. How to evaluate a candidate service boundary

Score each candidate boundary against evidence. A simple workshop score can help discussion, but it is not a universal formula.

| Criterion | Questions |
|---|---|
| Business cohesion | Do the operations support one business capability? |
| Data ownership | Is there a clear authoritative data owner? |
| Invariants | Can critical consistency rules be kept inside the boundary? |
| Change independence | Do these capabilities change and release independently? |
| Team ownership | Can one team own the service end to end? |
| Scaling | Is there a demonstrated independent scaling need? |
| Availability/security | Does it need a different failure or security boundary? |
| Communication | Will the split introduce excessive synchronous calls? |
| Operations | Can the organization deploy, observe, secure, and support another service? |

A high score is not a reason to split by itself. Review the consequences and compare with a modular implementation.

## 9. Decomposition anti-patterns

### 9.1 Service per database table
Creates many tiny services with no cohesive business behavior.

### 9.2 Service per technical layer
For example, separate controller, business-logic, and database services. This increases network hops while preserving tight coupling.

### 9.3 Shared database ownership
Multiple services write the same schema or tables, making independent change unsafe.

### 9.4 Distributed monolith
Services require coordinated releases, share runtime assumptions, or synchronously depend on each other in long chains.

### 9.5 Chatty microservices
A single user request triggers many fine-grained remote calls, multiplying latency and failure probability.

### 9.6 Premature decomposition
The team splits an unfamiliar domain before understanding business invariants and ownership.

### 9.7 Overloaded service
A service owns unrelated capabilities, has many unrelated reasons to change, and becomes a bottleneck for several teams.

## 10. Modular monolith first: when and why

A modular monolith can be a strong architecture when:
- The domain is evolving and boundaries are uncertain.
- The team is small.
- Independent deployment is not yet required.
- Operational maturity is limited.
- Strong local transactions simplify important invariants.

Use explicit modules, package boundaries, dependency rules, and module-owned data access. Avoid allowing every module to access every other module's internals. A modular monolith can later provide a safer extraction path.

## 11. Incremental extraction: Strangler Fig pattern

The Strangler Fig pattern gradually routes selected functionality from a legacy system to new services.

```mermaid
flowchart LR
    U[Clients] --> G[Gateway / Routing Layer]
    G -->|Existing capabilities| L[Legacy Application]
    G -->|Extracted capability| N[New Service]
    N --> DB[(New Service Data)]
    L --> OLD[(Legacy Data)]
```

Typical steps:
1. Identify a capability with clear business value and manageable dependencies.
2. Define the target service contract and data ownership.
3. Introduce routing or a façade so clients are not tightly coupled to the migration.
4. Establish a safe data migration and synchronization plan.
5. Route a controlled subset of traffic to the new implementation.
6. Compare behavior, reconcile data, and monitor errors and latency.
7. Shift traffic gradually and retire the legacy path only after validation.

Avoid uncontrolled dual writes. If temporary synchronization is necessary, define ownership, conflict resolution, replay, reconciliation, and a removal date.

## 12. Banking case study: extracting Payment from a core banking monolith

**Current state:** A legacy core application handles customer, account, payment, ledger, and notification functions in one deployment and shared database.

**Target direction:**
- Extract Payment initiation and lifecycle first.
- Keep Ledger posting under its existing authoritative owner until accounting controls and migration are proven.
- Integrate through stable APIs/events rather than direct cross-schema writes.
- Use an outbox for reliable event publication where applicable.
- Introduce idempotency and reconciliation before increasing traffic.
- Keep a rollback route during progressive migration.

Key architecture questions:
- Which system is authoritative for each field during migration?
- How are in-flight payments handled?
- How are duplicate requests and events prevented from creating duplicate financial effects?
- How will old and new implementations be reconciled?
- What are rollback conditions and data repair procedures?
- Which SLOs and risk controls must be met before traffic is increased?

## 13. Architecture Decision Record exercise

**Decision:** Should Notification be extracted as a separate service?

**Context:** Notification has a different scaling profile and integrates with external email/SMS providers. Payment acceptance should not depend on provider availability.

**Options:**
- A. Keep notification logic inside Payment.
- B. Create a Notification module in the same deployable application.
- C. Create an independently deployed Notification service consuming business events.

**Suggested decision:** Start with B if team size and operational maturity are limited. Choose C when independent ownership, deployment, provider isolation, or scaling provides measurable value.

**Consequences of C:**
- More deployment and operational responsibility.
- Asynchronous delivery and eventual consistency.
- Need for idempotency, retries, DLT, delivery status, and provider throttling.
- Payment can remain independent of notification provider outages.

## 14. Interview questions

1. How do you identify microservice boundaries in an existing monolith?
2. Explain decomposition by business capability with a banking example.
3. How does DDD influence service decomposition?
4. Why is database-per-service important?
5. What is a distributed monolith? How do you identify it?
6. When would you keep a modular monolith?
7. How does Conway's Law influence service/team boundaries?
8. How do you extract a service without a big-bang rewrite?
9. How do you manage data migration and rollback during extraction?
10. What metrics indicate that a service boundary is wrong?

### Model answer: How would you decompose a banking monolith?

I would first map business capabilities, domain workflows, data ownership, and consistency invariants with domain experts. I would use DDD to identify bounded contexts such as Payment, Account, Risk, and Ledger, then evaluate each as a candidate module or service based on independent change, team ownership, scaling, security, and operational maturity. I would avoid splitting by database table or technical layer. For migration, I would use a Strangler Fig approach, stable contracts, explicit data ownership, reconciliation, idempotency, and progressive traffic routing. I would extract only where the business benefit outweighs distributed-system complexity.

## 15. Hands-on exercises

1. Draw an as-is capability map for a banking monolith.
2. Identify at least six candidate business capabilities.
3. Map each capability to its data owner and owning team.
4. Identify three invariants that should not be split casually.
5. Propose a modular monolith structure before service extraction.
6. Design a Strangler Fig migration for Payment initiation.
7. Identify risks of dual writes and propose a reconciliation plan.
8. Write an ADR for extracting Notification.
9. Review a proposed service map and identify distributed-monolith risks.
10. Define measurable success criteria for the extraction (deployment independence, lead time, latency, error rate, and operational ownership).

## Completion criteria

You should be able to justify service boundaries with business and technical evidence, explain when not to split, identify decomposition anti-patterns, and propose a safe incremental migration strategy.

## Next section

`04-database-per-service-and-data-management/` – data ownership, database-per-service, polyglot persistence, read models, data consistency, and cross-service queries.
