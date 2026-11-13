# Event Sourcing and CQRS - Architecture Review Checklist

## Pattern fit
- [ ] Event Sourcing has a clear business reason such as reconstructable history or complex state transitions.
- [ ] CQRS is evaluated independently from Event Sourcing.
- [ ] A simpler CRUD + audit + outbox design has been considered.
- [ ] Read and write workload differences justify separate models.

## Command side and aggregate
- [ ] Commands express intent and events record accepted facts.
- [ ] Aggregate boundaries and invariants are documented.
- [ ] Aggregate state can be deterministically rehydrated.
- [ ] Event append uses expected-version concurrency protection.
- [ ] Stale command decisions are re-evaluated after concurrency conflicts.
- [ ] External calls and nondeterministic logic are not required for historical replay.

## Event store and schema
- [ ] Event streams have stable aggregate IDs and sequence versions.
- [ ] Event IDs, types, timestamps, metadata, and schema versions are recorded.
- [ ] Event payloads are immutable and corrections append new facts.
- [ ] Old event schemas remain readable through compatible evolution/upcasters.
- [ ] Snapshot version and serialization version are tracked.
- [ ] Backup, restore, retention, and access control are defined.

## Query side and projections
- [ ] Each read model has a clear query purpose and owner.
- [ ] Projections are idempotent and checkpointed.
- [ ] Projection rebuild from event history is tested.
- [ ] Eventual consistency and read-your-writes behavior are documented.
- [ ] Projection freshness and lag SLOs are measured.
- [ ] Critical business invariants do not depend on stale projections.

## Privacy and audit
- [ ] Sensitive data is minimized or tokenized in immutable events.
- [ ] Access to event streams is least-privilege and audited.
- [ ] Retention, deletion, legal hold, and residency policies are reviewed.
- [ ] Corrective events preserve the original history and reason.

## Operations and NFRs
- [ ] Command append latency and concurrency conflicts are monitored.
- [ ] Stream size and replay duration are measured.
- [ ] Projection lag, failures, retries, and backlog are monitored.
- [ ] Snapshot creation and recovery are tested.
- [ ] Full replay capacity does not overwhelm production dependencies.
- [ ] Event-store RPO/RTO and restore procedures are tested.
