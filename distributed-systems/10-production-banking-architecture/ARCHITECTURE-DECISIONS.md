# Architecture Decision Records

This companion file provides concise decision summaries for design reviews.

## ADR-001 — Saga orchestration
- **Context:** Payment spans independently owned services.
- **Decision:** Use durable orchestration for explicit workflow state, timeout, retry, and compensation.
- **Consequences:** Orchestrator state must be persisted; every command and compensation must be idempotent.

## ADR-002 — Transactional outbox
- **Context:** A database write followed by a Kafka publish is a dual-write problem.
- **Decision:** Commit business state and outbox row atomically in the owning service DB.
- **Consequences:** Publisher may publish more than once; consumer dedupe is mandatory.

## ADR-003 — CQRS payment history
- **Context:** Payment history has read patterns different from transaction writes.
- **Decision:** Build read projections from events.
- **Consequences:** Eventual consistency is explicit; expose projection freshness and support controlled rebuild.

## ADR-004 — Redis coordination boundary
- **Context:** Some scheduled work needs one active coordinator.
- **Decision:** Redis leases can coordinate work, but financial correctness remains in durable data stores.
- **Consequences:** Use fencing and DB constraints; define Redis failover assumptions.

## ADR-005 — Service data ownership
- **Context:** Shared database writes couple deployments and weaken service boundaries.
- **Decision:** Each service owns its schema and exposes APIs/events for other services.
- **Consequences:** Cross-service workflows are asynchronous and require explicit consistency/recovery design.
