# Microservices Architecture Anti-Pattern Review Checklist

## Boundaries and ownership
- [ ] Each service has a clear business capability and accountable owner.
- [ ] Service boundaries align with domain concepts and data ownership.
- [ ] No God service or unjustified nanoservice decomposition exists.
- [ ] A modular monolith has been considered where independent deployment is not valuable.
- [ ] Shared libraries do not force unrelated services to release together.
- [ ] Dependency graph has no unexplained cycles.

## Communication and coupling
- [ ] Critical request paths avoid unnecessary synchronous fan-out.
- [ ] End-to-end deadlines and downstream timeouts are defined.
- [ ] Retries are bounded, use backoff/jitter, and have clear ownership.
- [ ] Noncritical side effects use asynchronous processing where appropriate.
- [ ] API and event contracts support backward-compatible evolution.
- [ ] No hidden coordinated-release requirement exists.

## Data and consistency
- [ ] Each business data set has an authoritative owner.
- [ ] Services do not directly modify another service's tables.
- [ ] Cross-service reads use intentional APIs or projections.
- [ ] Distributed workflows have explicit Saga/reconciliation semantics.
- [ ] Event consumers are idempotent.
- [ ] Outbox/inbox or equivalent reliability mechanisms are used where required.
- [ ] Unknown outcomes and replay behavior are documented.

## Event-driven design
- [ ] Events represent stable business facts.
- [ ] Payloads contain only required, governed data.
- [ ] Schema compatibility and versioning rules are defined.
- [ ] Retry, DLT, replay, and poison-message procedures exist.
- [ ] Trace context and business correlation are propagated.
- [ ] Kafka is not being used as an ad hoc synchronous query database.

## Resilience and shared dependencies
- [ ] Circuit breakers, bulkheads, rate limits, and load shedding are used where justified.
- [ ] Retry storms and cascading failures have been tested.
- [ ] Shared infrastructure blast radius is documented.
- [ ] Critical dependencies have availability and recovery plans.
- [ ] Telemetry failures do not block business traffic.

## Security and observability
- [ ] Service identity and least privilege are enforced.
- [ ] Resource-owning services enforce authorization.
- [ ] Secrets and certificates have managed lifecycle processes.
- [ ] Logs and traces contain useful correlation context without sensitive payloads.
- [ ] Metrics avoid high-cardinality identifiers.
- [ ] Alerts have owners, thresholds, and runbooks.

## Pragmatism and modernization
- [ ] Technology choices solve a documented problem.
- [ ] ADRs capture trade-offs and reassessment triggers.
- [ ] Migration is incremental and reversible where practical.
- [ ] Strangler/ACL/branch-by-abstraction options are considered for legacy modernization.
- [ ] Success is measured through reliability, latency, change lead time, and operational load.

## Review outcome
- [ ] Findings are prioritized by customer impact and risk.
- [ ] Each remediation has an owner and target date.
- [ ] Accepted risks and exceptions are documented.
