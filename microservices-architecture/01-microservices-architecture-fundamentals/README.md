# 01 – Microservices Architecture Fundamentals

Architect-level study notes for designing, evaluating, and explaining microservices architectures. Examples use an enterprise banking/payment platform.

## Learning objectives

By the end of this section, you should be able to:

- Explain microservices and distinguish them from a modular monolith and SOA.
- Identify the benefits, costs, and conditions that justify microservices.
- Design services around business capabilities and ownership boundaries.
- Explain synchronous and asynchronous communication trade-offs.
- Reason about independent deployment, data ownership, failure isolation, and operational complexity.
- Evaluate an architecture using quality attributes and explicit trade-offs.
- Present an architecture decision with assumptions, constraints, alternatives, and consequences.

## 1. What is a microservices architecture?

A microservices architecture structures an application as a set of small, independently deployable services. Each service owns a well-defined business capability, exposes an explicit contract, and can evolve without requiring every other service to be deployed at the same time.

A service is not defined by the number of classes, lines of code, or REST endpoints. Its boundary should reflect business responsibility, data ownership, and a cohesive change lifecycle.

### Example: banking platform

| Service | Business responsibility | Typical owned data |
|---|---|---|
| Customer | Customer profile and lifecycle | Customer profile |
| Account | Account details and status | Account records |
| Payment | Payment initiation and orchestration | Payment state |
| Ledger | Financial postings and balances | Ledger entries |
| Fraud/Risk | Risk evaluation and decisions | Risk cases and decisions |
| Notification | Customer communications | Delivery status/preferences |

A production system may split or combine these capabilities depending on domain boundaries, scale, regulation, team ownership, and operational maturity.

## 2. Microservices vs modular monolith vs SOA

| Dimension | Modular monolith | Microservices | Traditional SOA |
|---|---|---|---|
| Deployment | Usually one deployable unit | Independently deployable services | Often service-oriented deployments |
| Runtime | Usually one process | Multiple processes/containers | Multiple services |
| Data | Can share one database with module boundaries | Each service owns its data logically | May use shared enterprise data/integration |
| Communication | In-process calls between modules | Network calls and messaging | Often enterprise messaging/ESB |
| Scaling | Scale application as a unit | Scale individual services | Depends on implementation |
| Complexity | Lower operational complexity | Higher distributed-systems complexity | Can have centralized integration complexity |
| Best fit | Strong modularity with simpler operations | Independent delivery/scaling/ownership is valuable | Enterprise-wide integration and reuse needs |

**Important:** Microservices are not automatically better. A well-designed modular monolith is often the better starting point when the domain is not understood, teams are small, or independent deployment is not yet valuable.

## 3. Why organizations adopt microservices

Potential benefits:

- Independent deployment and release cadence.
- Independent scaling for workloads with different demand profiles.
- Clearer ownership by domain-aligned teams.
- Technology choices can vary where justified.
- Failure isolation can limit the impact of a component failure.
- Smaller codebases can improve local development and change comprehension.

Costs and risks:

- Network latency, partial failures, retries, and timeouts.
- Distributed data consistency and transaction coordination.
- More deployment pipelines, infrastructure, secrets, and configuration.
- Observability must correlate activity across services.
- Contract compatibility and versioning become critical.
- Testing across service boundaries is harder.
- Platform and operational maturity are required.

Adopt microservices when the benefits justify these costs, not because the architecture is fashionable.

## 4. Core design principles

### 4.1 High cohesion

A service should contain functionality that changes together for the same business reason.

### 4.2 Loose coupling

A service should depend on stable contracts rather than another service's internal implementation or database schema.

### 4.3 Single ownership

Each business capability and its authoritative data should have a clearly accountable owner. Other services access the capability through APIs or events rather than directly modifying its tables.

### 4.4 Independent deployability

A service should be buildable, testable, deployable, and rollback-capable without forcing synchronized releases across the whole system. Contract compatibility is essential to achieve this.

### 4.5 Design for failure

Assume network calls can time out, dependencies can become unavailable, and messages can be delayed or delivered more than once. Define timeouts, retry policies, idempotency, fallback behavior, and recovery procedures.

### 4.6 Automation and observability

Automate build, test, security scanning, deployment, configuration, and rollback. Emit structured logs, metrics, and distributed traces with correlation context.

## 5. Example: payment initiation flow

```mermaid
flowchart LR
    UI[Mobile / Web] --> GW[API Gateway]
    GW --> PAY[Payment Service]
    PAY --> ACC[Account Service]
    PAY --> RISK[Fraud / Risk Service]
    PAY --> BUS[(Kafka)]
    BUS --> LED[Ledger Service]
    BUS --> NOTIFY[Notification Service]
```

Illustrative flow:

1. A client submits a payment request through the API gateway.
2. The Payment service authenticates/authorizes the request and validates payment rules.
3. It obtains required account and risk decisions through owned service contracts.
4. It persists the payment state and publishes a payment event using a reliable publication pattern such as the transactional outbox.
5. Ledger consumes the event and records the financial posting according to ledger rules.
6. Notification consumes relevant events and sends customer communications.
7. The client obtains the payment state through a query API or a separately designed status-notification mechanism.

This is a conceptual flow, not a universal banking sequence. Actual authorization, reservation, posting, settlement, and reversal semantics must be defined by the business domain.

## 6. Communication styles

### Synchronous request/response

Examples: REST and gRPC.

Use when the caller needs an immediate response or decision.

Advantages:
- Straightforward request/response semantics.
- Useful for validation and queries.
- Easier to understand for simple workflows.

Risks:
- Runtime dependency between caller and callee.
- Latency accumulates across call chains.
- Cascading failures if timeouts and bulkheads are absent.

### Asynchronous messaging

Examples: Kafka events and message queues.

Use when work can be decoupled in time, multiple consumers need an event, or the producer should not wait for downstream processing.

Advantages:
- Temporal decoupling.
- Independent consumer scaling.
- Natural fan-out and event-driven workflows.

Risks:
- Eventual consistency.
- Duplicate delivery and ordering concerns.
- Harder debugging and replay governance.
- Requires idempotent consumers and schema/contract management.

Do not turn every service interaction into an event. Choose communication based on business semantics and latency/consistency requirements.

## 7. Data ownership and consistency

- A service is the authoritative owner of its data.
- Avoid cross-service database writes and shared-table coupling.
- Use APIs for immediate decisions and queries where appropriate.
- Use events to distribute facts about completed business changes.
- Accept eventual consistency only where the business process permits it.
- Use Saga, outbox/inbox, reconciliation, and compensating actions where needed.
- Do not claim that Kafka exactly-once semantics automatically make a multi-database business workflow exactly once.

Example: Payment owns payment lifecycle state; Ledger owns accounting entries. Payment should not update Ledger tables directly.

## 8. Quality attributes and NFRs

Architecture decisions should be driven by measurable quality attributes.

| Quality attribute | Example requirement | Design implications |
|---|---|---|
| Availability | Payment API target 99.95% monthly availability | Redundancy, health checks, failover, graceful degradation |
| Latency | 95th percentile under 300 ms for an agreed API path | Budgets per dependency, connection pooling, caching where safe |
| Throughput | Sustain 2,000 requests/second at peak | Load testing, horizontal scaling, partitioning |
| Resilience | Survive one downstream dependency outage | Timeouts, circuit breakers, bulkheads, queueing |
| Security | Strong service identity and least privilege | OAuth2/OIDC, mTLS, authorization, secrets management |
| Consistency | No duplicate financial ledger posting for the same business event | Idempotency keys, unique constraints, inbox/outbox, reconciliation |
| Recoverability | Defined RTO/RPO for critical services | Backups, replication, tested DR procedures |
| Observability | Trace a payment across all participating services | Trace propagation, correlation IDs, metrics and structured logs |

These are illustrative targets only. Agree actual SLOs, load profiles, and RTO/RPO with business and operations stakeholders.

## 9. Common architecture mistakes

1. **Distributed monolith:** services are separately deployed but require coordinated releases and synchronous call chains.
2. **Shared database coupling:** multiple services read/write the same tables and depend on each other's schema.
3. **Chatty communication:** excessive fine-grained network calls create latency and fragility.
4. **Wrong service boundaries:** services are split by technical layers instead of business capabilities.
5. **No ownership:** multiple teams own the same service or no team owns its operational outcomes.
6. **No contract strategy:** incompatible API/event changes break consumers.
7. **Blind retries:** retries amplify load or duplicate non-idempotent operations.
8. **No end-to-end observability:** incidents cannot be traced across service boundaries.
9. **Premature decomposition:** a simple application is split before domain boundaries and team needs are understood.
10. **Ignoring data consistency:** asynchronous workflows are treated as if every update were immediately visible.

## 10. Architecture review checklist

Before approving a proposed service boundary or interaction, ask:

- What business capability does this service own?
- Which team owns its code, data, SLO, and on-call responsibility?
- What data is authoritative here?
- Which interactions are synchronous and why?
- What happens if each dependency is slow or unavailable?
- What are the timeout, retry, idempotency, and fallback rules?
- How are API and event contracts evolved safely?
- Can this service deploy independently?
- How is end-to-end behavior traced and measured?
- What is the expected traffic, peak load, and scaling trigger?
- What are the security boundaries and data classification?
- What are the recovery, replay, and reconciliation procedures?

## 11. Architecture Decision Record (ADR) exercise

**Decision:** Should the Payment service call Notification synchronously or publish an event?

**Context:** A customer notification is useful after payment acceptance, but payment acceptance must not wait for email/SMS provider availability.

**Options:**
- A. Synchronous REST call from Payment to Notification.
- B. Publish a payment event; Notification consumes asynchronously.

**Suggested decision:** B, if notification is not part of the payment acceptance decision.

**Consequences:**
- Payment processing is decoupled from notification provider latency.
- Notification delivery becomes eventually consistent.
- The consumer must handle duplicate events, retries, and DLT.
- The platform needs monitoring for notification lag and failed delivery.
- A separate status/notification policy is required if the business needs delivery guarantees.

## 12. Interview questions

1. When would you choose a modular monolith over microservices?
2. What makes a microservice independently deployable?
3. How do you identify service boundaries?
4. What is a distributed monolith? Give an example.
5. How do you manage data consistency across services?
6. When would you choose REST over Kafka?
7. How do you prevent cascading failures?
8. How do you handle backward-compatible API and event changes?
9. What NFRs influence microservices architecture?
10. How would you explain the operational cost of microservices to a business stakeholder?

### Model answer: When would you not use microservices?

I would not choose microservices solely for technology standardization or anticipated scale. If the domain is still evolving, the team is small, the application has one release cadence, or operational maturity is limited, I would begin with a modular monolith and enforce clear module boundaries. I would extract services when there is a measurable need for independent deployment, scaling, ownership, or fault isolation. This reduces premature distributed-systems complexity while preserving a path to decomposition.

## 13. Hands-on exercises

1. Draw a context-level HLD for a banking payment platform.
2. Identify bounded business capabilities and assign one owning team per service.
3. Mark every interaction as synchronous or asynchronous and justify the choice.
4. Define a timeout and failure policy for Payment → Account and Payment → Risk.
5. Write an ADR for Payment → Notification communication.
6. Define five measurable NFRs and explain their architecture impact.
7. Identify at least five distributed-monolith risks in a proposed design.
8. Explain how you would migrate a modular monolith capability into an independently deployable service.

## Completion criteria

You should be able to explain the architecture, draw the HLD, defend service boundaries, articulate trade-offs, and discuss operational failure scenarios without relying on framework-specific terminology alone.

## Next section

`02-domain-driven-design/` – bounded contexts, ubiquitous language, entities, value objects, aggregates, domain events, and context mapping.
