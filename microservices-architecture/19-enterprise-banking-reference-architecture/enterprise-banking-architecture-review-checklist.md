# Enterprise Banking Reference Architecture — Review Checklist

## Business and domain
- [ ] Business capabilities, actors, channels, and critical journeys are documented.
- [ ] Bounded contexts and service ownership are agreed.
- [ ] Payment lifecycle and status semantics are explicit.
- [ ] Ledger invariants and authoritative source of truth are defined.
- [ ] Maker-checker, limits, fraud, and approval requirements are captured.

## Service and data architecture
- [ ] Each service owns its business data and write path.
- [ ] Cross-service reads use documented APIs or projections.
- [ ] REST/gRPC/Kafka choices have documented rationale.
- [ ] Outbox/inbox and idempotency cover critical event workflows.
- [ ] Saga, timeout, compensation, and reconciliation behavior are defined.
- [ ] Data classification, encryption, retention, residency, backup, and restore are addressed.

## Edge and security
- [ ] Static UI and API traffic paths are separately documented.
- [ ] DNS, WAF, CDN, ALB, API Gateway, ingress, and TLS responsibilities are clear.
- [ ] OAuth/OIDC issuer, audience, scopes, and token validation are configured.
- [ ] Resource-level authorization is enforced by owning services.
- [ ] Service identities and mTLS trust boundaries are documented.
- [ ] PKI issuance, renewal, rotation, and revocation are tested.
- [ ] Vault/secret management follows least privilege and supports rotation.
- [ ] Sensitive data is redacted from logs, traces, and events.
- [ ] Privileged and financial actions produce attributable audit records.

## Delivery and runtime
- [ ] CI/CD includes tests, quality gates, security scans, and artifact provenance.
- [ ] Immutable image digests are promoted across environments.
- [ ] Deployment strategy and rollback/forward-fix criteria are documented.
- [ ] Database and event schemas support compatible rollout.
- [ ] OpenShift resources, probes, HPA, quotas, and network policies are configured.
- [ ] Configuration and secrets are external to container images.
- [ ] Production changes have approval and release evidence.

## Performance and resilience
- [ ] Peak workload, TPS/RPS, payload, and concurrency profiles are documented.
- [ ] p95/p99 latency and error objectives are measurable.
- [ ] Database pool capacity is assessed across all replicas.
- [ ] Kafka partitioning and consumer parallelism meet throughput needs.
- [ ] Backpressure, retry budgets, circuit breakers, and bulkheads are configured.
- [ ] Cache consistency and failure behavior are understood.
- [ ] Multi-AZ failure and capacity headroom are tested.

## Observability and operations
- [ ] Metrics, structured logs, and distributed traces cover critical journeys.
- [ ] Trace context crosses REST and Kafka boundaries.
- [ ] SLOs, alerts, error budgets, and runbooks have owners.
- [ ] Incident response and RCA processes are defined.
- [ ] Telemetry pipelines are bounded and do not block business traffic.

## Disaster recovery
- [ ] RTO/RPO are business-approved for each capability.
- [ ] Region strategy and data write ownership are explicit.
- [ ] Replication lag and promotion conditions are monitored.
- [ ] Split-brain prevention and write fencing are tested.
- [ ] Kafka topics, schemas, ACLs, and offsets have recovery procedures.
- [ ] In-flight payments and duplicate events have reconciliation procedures.
- [ ] Backup restore, regional failover, and failback are exercised.

## Architecture governance
- [ ] Major decisions have ADRs and documented trade-offs.
- [ ] Security, compliance, operations, and business stakeholders reviewed the design.
- [ ] Risks and exceptions have owners and review dates.
- [ ] Migration is phased, observable, and reversible where practical.
- [ ] Success metrics cover customer outcomes, reliability, delivery, and cost.
