# Solution Architect Interview Checklist

## Business and domain
- [ ] Explain payment lifecycle and business states.
- [ ] Explain authorization, reservation/hold, posting, settlement, reversal, and reconciliation.
- [ ] Identify fraud, limits, and audit boundaries.

## Distributed systems
- [ ] CAP and PACELC trade-offs.
- [ ] Strong vs eventual consistency.
- [ ] Saga orchestration and compensation.
- [ ] Transactional outbox and CDC.
- [ ] At-least-once delivery and deduplication.
- [ ] Idempotency key scope, fingerprint, retention, and concurrency.
- [ ] CQRS projection lag and rebuild.
- [ ] Distributed lease, fencing token, leader election, split-brain.

## Kafka
- [ ] Partition key and ordering boundary.
- [ ] Replication factor, ISR, acknowledgements, min.insync.replicas.
- [ ] Consumer group rebalances and lag.
- [ ] Retry topics, DLQ, replay governance.
- [ ] Schema evolution and compatibility.

## Reliability and operations
- [ ] Timeouts, retry budget, exponential backoff, jitter.
- [ ] Circuit breaker, bulkhead, rate limiting.
- [ ] SLIs, SLOs, error budgets, alerting.
- [ ] Incident response and root-cause analysis.
- [ ] RTO, RPO, backup, restore, regional DR.

## Security
- [ ] OAuth2/OIDC, JWT, scopes, object-level authorization.
- [ ] Service identity and mTLS.
- [ ] Secrets/certificate rotation.
- [ ] Encryption, masking, audit, least privilege.

## Cloud and platform
- [ ] OCP on AWS / ROSA deployment topology.
- [ ] HPA, requests/limits, probes, PDB, topology spread.
- [ ] CI/CD, image scanning, signing, rollback.
- [ ] Terraform state, environments, approvals.
- [ ] Database and Kafka capacity assumptions.
