# Service Decomposition Workshop Checklist

## Business alignment
- [ ] Capabilities are expressed in business language.
- [ ] Core, supporting, and generic subdomains are identified.
- [ ] Candidate boundaries align with bounded contexts and workflows.
- [ ] Each service has a cohesive responsibility.
- [ ] No service is created solely for a table or technical layer.

## Data and consistency
- [ ] Each data set has an authoritative owner.
- [ ] Cross-service direct database writes are eliminated.
- [ ] Business invariants and transaction boundaries are explicit.
- [ ] Eventual consistency is acceptable to the relevant business process.
- [ ] Data duplication, freshness, and reconciliation are defined.

## Organization and operations
- [ ] Every service has a named owning team.
- [ ] Team can build, deploy, observe, secure, and support the service.
- [ ] Independent release cadence is valuable and achievable.
- [ ] Scaling or isolation requirements are supported by evidence.
- [ ] Operational cost of another service is accepted.

## Migration
- [ ] Extraction scope is small and measurable.
- [ ] API/event contracts are defined.
- [ ] Data migration and source-of-truth transition are documented.
- [ ] Dual-write risks and reconciliation are addressed.
- [ ] Progressive routing and rollback are planned.
- [ ] In-flight transactions and duplicate requests are handled.
- [ ] Legacy retirement criteria are explicit.

## Decision quality
- [ ] Modular monolith alternative was considered.
- [ ] Distributed-monolith risks were reviewed.
- [ ] ADR captures context, options, decision, and consequences.
- [ ] Success metrics and operational ownership are defined.
