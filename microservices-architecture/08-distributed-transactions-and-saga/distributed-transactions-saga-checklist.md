# Distributed Transactions and Saga - Architecture Review Checklist

## Business and consistency
- [ ] Business invariants are documented.
- [ ] Local transaction boundaries and data owners are clear.
- [ ] Acceptable intermediate states are defined.
- [ ] The meaning of reserved, debited, credited, posted, and completed is precise.
- [ ] Customer-facing status distinguishes acceptance from final completion.

## Pattern selection
- [ ] Shared database, 2PC, and Saga alternatives were evaluated.
- [ ] 2PC participants and resource support are confirmed if considered.
- [ ] Saga is selected for a justified long-running or independently owned workflow.
- [ ] Choreography versus orchestration is an explicit decision.

## Saga workflow
- [ ] Workflow state and step history are durably persisted.
- [ ] Every forward step has defined success, rejection, timeout, and failure handling.
- [ ] Every completed step has compensation semantics where possible.
- [ ] Irreversible actions have an explicit business recovery plan.
- [ ] Compensation failure leads to a visible retry or manual-review path.
- [ ] Late responses and compensation races are handled.

## Reliability
- [ ] Commands/events have stable unique identifiers.
- [ ] Participants are idempotent.
- [ ] Outbox/inbox or an equivalent reliable messaging approach is implemented.
- [ ] Unknown outcomes are reconciled before repeating an operation.
- [ ] Retries are bounded and use backoff.
- [ ] Workflow deadlines and timeout policies are defined.
- [ ] Orchestrator restart and failover recovery are tested.

## Financial correctness and audit
- [ ] Financial corrections use traceable compensating entries rather than deleting history.
- [ ] Concurrent updates preserve account and ledger invariants.
- [ ] Correlation and causation IDs link the workflow.
- [ ] Reconciliation compares workflow state with authoritative records.
- [ ] Manual repair is controlled, authorized, and audited.

## Operations and NFRs
- [ ] Active Saga count and age by state are monitored.
- [ ] Step latency, retry, timeout, and compensation rates are measured.
- [ ] Stuck workflows and manual-review backlog alert the owning team.
- [ ] Request-acceptance and end-to-end completion SLOs are separate.
- [ ] Recovery, throughput, availability, and audit objectives are tested.
