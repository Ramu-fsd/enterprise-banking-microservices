# 18. Microservices Architecture Anti-Patterns

## Learning objectives

Recognize architecture decisions that create unnecessary coupling, operational complexity, poor resilience, or weak business boundaries. Learn how to diagnose these problems and choose pragmatic remediation strategies in an enterprise banking platform.

## 1. What is an architecture anti-pattern?

An anti-pattern is a commonly repeated solution that appears convenient but creates harmful consequences in a particular context.

A design is not automatically an anti-pattern because it uses a particular technology. Evaluate the problem, constraints, trade-offs, and operational evidence. For example, a modular monolith may be a better choice than microservices for a small domain with one cohesive team.

## 2. Distributed monolith

A distributed monolith has multiple deployed services but retains tight runtime or release coupling.

Typical symptoms:
- A single user request requires a long synchronous chain of services.
- Services must be deployed together because contracts are tightly coupled.
- One service outage causes broad application failure.
- Teams cannot change one service independently.
- Shared libraries or schemas force coordinated releases.

Why it happens:
- Service boundaries follow technical layers rather than business capabilities.
- APIs are not versioned or compatibility-tested.
- Teams split a monolith without changing data and ownership boundaries.

Remediation:
- Revisit bounded contexts and ownership.
- Reduce synchronous call chains.
- Use stable, backward-compatible contracts.
- Introduce asynchronous events where the business workflow allows it.
- Define independent deployment and operational ownership.

## 3. Chatty services and excessive synchronous calls

A service becomes chatty when a business operation requires many small network calls.

Consequences:
- Increased end-to-end latency.
- More network failure points.
- Retry amplification and cascading failures.
- More difficult tracing and troubleshooting.

Example:

```text
Payment API
   |
   +--> Customer Service
   +--> Account Service
   +--> Limit Service
   +--> Risk Service
   +--> Profile Service
   +--> Notification Service
```

Possible improvements:
- Consolidate operations that belong to the same bounded context.
- Use a purpose-built read model for read-heavy composition.
- Batch requests where semantics permit.
- Use asynchronous processing for non-immediate side effects.
- Set deadlines and enforce a latency budget.
- Avoid creating a generic orchestration service that becomes a new bottleneck.

Do not replace every synchronous call with an event. Choose communication based on consistency, response-time, and business workflow requirements.

## 4. Shared database anti-pattern

Multiple services directly read and write the same tables or schema.

Problems:
- Data ownership becomes unclear.
- One service's schema change can break others.
- Business rules are bypassed through direct database access.
- Teams become release-coupled.
- Database contention and blast radius increase.

Remediation:
- Assign authoritative ownership of each business data set.
- Expose data through APIs or domain/integration events.
- Migrate consumers gradually using an anti-corruption layer or change-data-capture bridge where appropriate.
- Build read projections for cross-service queries.
- Avoid a big-bang database split.

A database server may physically host multiple service-owned databases or schemas, but logical ownership and access boundaries must remain explicit.

## 5. God service and inappropriate boundaries

A God service accumulates too many unrelated responsibilities and becomes difficult to change, scale, and own.

Symptoms:
- Many unrelated business capabilities live in one service.
- Large codebase with many teams editing the same modules.
- Changes have broad regression impact.
- Scaling one capability requires scaling the whole service.

Remediation:
- Map capabilities and domain concepts.
- Identify cohesion, change cadence, data ownership, and team ownership.
- Extract only boundaries with clear business and operational value.
- Keep related invariants together; do not split aggregates across services casually.

The opposite mistake is creating too many tiny services, each with little independent business value.

## 6. Too many microservices / nanoservices

Excessive decomposition increases:
- Deployment and runtime overhead.
- Network calls and failure modes.
- CI/CD and environment management.
- Observability and security configuration.
- On-call burden and cognitive load.

Before creating a service, ask:
- Does it own a distinct business capability or bounded context?
- Does it need independent scaling or release cadence?
- Is there a clear data ownership boundary?
- Can a team operate it reliably?
- Is the operational cost justified?

A modular monolith is often a sound intermediate or long-term architecture when independent deployment is not valuable.

## 7. Cyclic dependencies

Service A calls B, B calls C, and C calls A, creating a dependency cycle.

Consequences:
- Startup and deployment ordering becomes fragile.
- Changes propagate unpredictably.
- Failure isolation is weakened.
- Ownership becomes confusing.

Remediation:
- Map the dependency graph.
- Identify the domain owner for the capability.
- Introduce a stable contract or event where appropriate.
- Move shared policy into the correct domain owner rather than a generic shared service.
- Use dependency rules in CI to prevent new cycles.

## 8. Shared libraries that leak domain coupling

Shared libraries are useful for technical standards, but can become a hidden coupling mechanism when they contain business models, persistence entities, or frequently changing logic.

Prefer shared libraries for carefully governed cross-cutting concerns such as:
- Observability conventions.
- Security integration utilities.
- Standard error envelope utilities.
- Approved telemetry instrumentation.

Avoid a single shared domain model that forces unrelated services to release together. Version libraries, define compatibility policy, and keep service contracts explicit.

## 9. Synchronous communication for every workflow

Using synchronous REST calls for every interaction can create fragile chains and make availability dependent on every downstream service.

Example: payment acceptance waits synchronously for notification delivery, analytics update, and reporting refresh.

Better approach:
- Keep synchronous checks that are required to accept or reject the command.
- Persist the accepted business state reliably.
- Publish events for independent side effects.
- Use an outbox or another reliable publication mechanism.
- Make consumers idempotent and monitor lag.

Asynchronous workflows introduce eventual consistency and operational requirements; communicate those semantics clearly to users and downstream teams.

## 10. Event-driven architecture anti-patterns

Common problems:

**Event notification without a reliable follow-up read**
- Consumer receives an event but must make several synchronous calls to reconstruct the business fact.
- Improve by publishing sufficient, appropriately governed event data or a stable reference with a clear retrieval contract.

**Oversized events**
- Events contain entire database records, unrelated fields, or sensitive data.
- Publish the minimum stable business facts required by consumers.

**Unversioned or breaking schemas**
- Producer changes fields or meaning without compatibility planning.
- Apply schema compatibility rules, consumer-driven testing, and controlled migrations.

**No idempotency**
- Duplicate delivery causes duplicate business effects.
- Use stable event IDs, inbox/deduplication records, and idempotent state transitions.

**No dead-letter or replay strategy**
- Poison messages block progress or disappear without investigation.
- Define retry limits, DLT ownership, alerting, replay authorization, and reconciliation.

**Using Kafka as a synchronous database**
- Services query topics as though they were request/response tables.
- Use an appropriate query model or API for request-time reads.

## 11. Retry storms and cascading failures

A failing downstream service can be overwhelmed by retries from many upstream callers.

Common causes:
- No timeout or deadline.
- Immediate retries.
- Multiple retry layers.
- Retrying non-idempotent operations.
- No bulkhead or load shedding.

Remediation:
- Use bounded timeouts and end-to-end deadlines.
- Apply exponential backoff with jitter.
- Define retry budgets and a single clear retry owner.
- Use circuit breakers and bulkheads.
- Shed noncritical load during overload.
- Ensure idempotency for operations that may be retried.

Retries should be reserved for transient failures. Validation failures and most authorization failures should not be retried.

## 12. Shared infrastructure as a hidden single point of failure

Examples:
- One database cluster shared by every service.
- One Kafka cluster with no recovery plan.
- One identity or secrets dependency with no defined outage behavior.
- One centralized configuration service required at every request.
- One observability collector that blocks application traffic.

Remediation:
- Identify shared dependencies and their blast radius.
- Define HA/DR and capacity boundaries.
- Use local caching only where consistency permits.
- Make telemetry export non-blocking and bounded.
- Define safe degraded behavior and recovery procedures.

Not every shared platform is wrong; it needs clear ownership, capacity, availability objectives, and failure isolation.

## 13. Ignoring data consistency and distributed transactions

A service workflow may update multiple databases and assume all operations succeed together.

Symptoms:
- Partial payment or transfer state.
- No compensation or reconciliation.
- Duplicate event processing.
- Unknown outcomes after timeout.
- Manual data repair as the normal recovery method.

Remediation:
- Define the business transaction boundary.
- Use local transactions per service.
- Use Saga orchestration or choreography when a distributed workflow is required.
- Apply outbox/inbox and idempotency patterns.
- Track workflow state and provide reconciliation.
- Never assume a timeout means the remote operation did not commit.

## 14. Security and observability anti-patterns

Security anti-patterns:
- Trusting internal network location instead of workload identity.
- Gateway-only authorization.
- Shared service credentials.
- Secrets in source code, images, or logs.
- mTLS without certificate lifecycle management.

Observability anti-patterns:
- Logs without service, version, or correlation context.
- High-cardinality metrics containing user or transaction IDs.
- Traces that stop at asynchronous boundaries.
- Alerts without owners or runbooks.
- Logging sensitive payloads.

Remediation:
- Apply Zero Trust and least privilege.
- Enforce authorization at the resource-owning service.
- Manage credentials and certificates centrally.
- Propagate trace context and business correlation IDs.
- Redact sensitive data and define retention.
- Alert on customer impact and actionable symptoms.

## 15. Overengineering and premature technology adoption

Examples:
- Introducing service mesh before there is a clear need.
- Using CQRS and event sourcing for simple CRUD workflows.
- Building a generic platform for a small number of services.
- Adding multiple databases without distinct data requirements.
- Choosing active-active multi-region without conflict and recovery design.

Use architecture decision records (ADRs) to document:
- The problem and constraints.
- Options considered.
- Operational and security costs.
- Decision and consequences.
- Conditions that would trigger reassessment.

Prefer the simplest architecture that meets current and reasonably foreseeable requirements.

## 16. Banking architecture review: diagnose the symptoms

Scenario: a payment platform contains 25 services. A single payment request calls 12 services synchronously. Most services share one database schema. Every service uses a common release window. Kafka consumers occasionally process duplicate payment events, and retries increase traffic during downstream incidents.

Potential findings:
1. Distributed monolith due to synchronous call and release coupling.
2. Shared database ownership and schema coupling.
3. Excessive synchronous fan-out.
4. Missing idempotency or deduplication for event processing.
5. Retry amplification and inadequate overload protection.
6. Unclear service boundaries or too many services.

A practical remediation sequence:
1. Measure customer impact and map the request/dependency graph.
2. Protect the payment path with deadlines, bounded retries, bulkheads, and rate limits.
3. Establish payment command idempotency and consumer deduplication.
4. Identify authoritative data owners and stop new direct cross-service database access.
5. Move noncritical side effects to reliable asynchronous events.
6. Revisit service boundaries using business capabilities and ownership.
7. Decouple releases through backward-compatible API and event contracts.
8. Track improvements using latency, error rate, deployment independence, and incident metrics.

Do not attempt to split all services or databases in one large migration.

## 17. Modernization and refactoring patterns

Useful approaches:
- **Strangler Fig:** incrementally route selected capabilities from a legacy system to new services.
- **Anti-corruption layer:** translate between legacy models and the target domain model.
- **Branch by abstraction:** introduce an interface and switch implementations safely.
- **Parallel run / shadow traffic:** compare behavior where data and risk constraints permit.
- **Outbox and CDC:** migrate event publication or data movement reliably.
- **Modularization first:** improve module boundaries before extracting deployable services.

Plan migration in small, reversible increments with observability, reconciliation, and business sign-off.

## 18. Architect-level interview questions

1. What is a distributed monolith, and how do you identify one?
2. When is a modular monolith better than microservices?
3. How do you identify the right service boundaries?
4. What are the risks of a shared database across services?
5. How would you reduce a 12-service synchronous call chain?
6. Why can excessive microservice decomposition reduce agility?
7. How do you remove cyclic service dependencies?
8. When should a business event carry state versus only notify consumers?
9. How do you prevent duplicate Kafka event processing?
10. How do you prevent retry storms and cascading failures?
11. How would you migrate a shared database without a big-bang rewrite?
12. How do you decide whether to introduce Saga, CQRS, event sourcing, or service mesh?
13. How would you modernize a banking platform with 25 tightly coupled services?
14. Which architecture metrics indicate that decomposition is actually improving delivery and reliability?

## 19. Architecture anti-pattern review checklist

Use the companion checklist during architecture reviews and modernization planning.

## Further reading

- Martin Fowler — Microservices: https://martinfowler.com/articles/microservices.html
- Martin Fowler — Strangler Fig: https://martinfowler.com/bliki/StranglerFigApplication.html
- Microsoft Cloud Design Patterns: https://learn.microsoft.com/azure/architecture/patterns/
- AWS Prescriptive Guidance: https://docs.aws.amazon.com/prescriptive-guidance/
- Apache Kafka documentation: https://kafka.apache.org/documentation/
