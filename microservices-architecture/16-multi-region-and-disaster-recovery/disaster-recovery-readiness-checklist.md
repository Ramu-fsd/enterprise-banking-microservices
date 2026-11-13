# Multi-Region and Disaster Recovery Readiness Checklist

## Business requirements
- [ ] Business impact analysis covers each business capability.
- [ ] RTO and RPO are approved by business and risk stakeholders.
- [ ] Criticality tiers and recovery priorities are documented.
- [ ] Data residency and regulatory constraints are understood.
- [ ] Recovery authority and communication roles are defined.

## Architecture and failure domains
- [ ] AZ-level and region-level failure scenarios are distinguished.
- [ ] DR strategy is selected per workload.
- [ ] Secondary-region capacity is sufficient for critical workloads.
- [ ] DNS, identity, CI/CD, secrets, and observability dependencies are assessed.
- [ ] Deployment artifacts and infrastructure definitions are available outside the primary region.

## Data and messaging
- [ ] Each datastore has a source-of-truth and write-ownership model.
- [ ] Replication mode, lag, and failure behavior are documented.
- [ ] Promotion and fencing prevent split-brain.
- [ ] Backup and point-in-time recovery are tested independently of replication.
- [ ] Kafka topics, schemas, ACLs, credentials, and offsets have recovery procedures.
- [ ] Consumers are idempotent and replay behavior is understood.
- [ ] Financial transactions have reconciliation procedures.

## Traffic and service recovery
- [ ] Global routing health checks reflect meaningful service health.
- [ ] DNS TTL and client caching behavior are tested.
- [ ] Regional capacity supports the shifted traffic.
- [ ] Critical services have a dependency-aware recovery order.
- [ ] External integrations and certificates are available in the recovery region.
- [ ] Failback has a documented data reconciliation and traffic plan.

## Security and observability
- [ ] Regional identities and secrets are governed and least-privileged.
- [ ] Cross-region replication is encrypted and access-controlled.
- [ ] Data replication complies with residency and privacy rules.
- [ ] Audit, metrics, logs, and traces remain accessible during regional failure.
- [ ] DR promotion and privileged actions are auditable.

## Testing and evidence
- [ ] Tabletop exercises are completed.
- [ ] Backup restore tests record actual recovery time.
- [ ] AZ and regional failover exercises are performed safely.
- [ ] Failback and reconciliation are tested.
- [ ] Actual RTO/RPO and replication lag are recorded.
- [ ] Findings have owners, due dates, and retest evidence.
- [ ] Runbooks are reviewed after material architecture changes.
