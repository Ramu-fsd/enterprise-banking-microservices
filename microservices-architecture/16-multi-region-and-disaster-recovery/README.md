# 16. Multi-Region Architecture and Disaster Recovery

## Learning objectives

Design a resilient banking microservices platform across availability zones and geographic regions. Be able to explain failure domains, RTO/RPO, data replication, traffic failover, recovery sequencing, and the trade-offs of active-active and active-passive designs.

## 1. Availability zones vs regions

An **Availability Zone (AZ)** is an isolated location within a cloud region. A **region** is a separate geographic deployment area with independent infrastructure and failure domains.

- Multi-AZ improves resilience against a zone-level failure.
- Multi-region can improve resilience against a regional outage and may support geographic latency or residency requirements.
- Multi-region adds operational complexity: replication, consistency, routing, deployment coordination, data sovereignty, and cost.

A multi-AZ deployment is not automatically a disaster recovery strategy for a full regional outage.

## 2. Define RTO and RPO

- **RTO (Recovery Time Objective):** maximum acceptable time to restore a service after disruption.
- **RPO (Recovery Point Objective):** maximum acceptable amount of data loss measured in time.

Example targets (illustrative only):

| Workload | Example RTO | Example RPO |
|---|---:|---:|
| Payment initiation API | 30 minutes | Near-zero, subject to commit/replication design |
| Customer notification | 4 hours | 15 minutes |
| Analytics/reporting | 24 hours | 4 hours |

Targets must come from business impact analysis, regulatory requirements, and technical feasibility. Do not promise zero data loss unless the commit and replication architecture can prove it under the failure model.

## 3. DR strategy options

| Strategy | Standby capacity | Recovery approach | Cost / complexity |
|---|---|---|---|
| Backup and restore | Minimal | Restore infrastructure and data | Lower; slower recovery |
| Pilot light | Core data/services prepared | Scale and deploy remaining components | Moderate |
| Warm standby | Reduced live capacity | Scale up and route traffic | Higher |
| Active-passive | Secondary region ready but not serving normal traffic | Promote secondary and fail over | High |
| Active-active | Both regions serve traffic | Shift or rebalance traffic | Highest complexity |

Choose a strategy per business capability, not necessarily one strategy for the entire platform.

## 4. Reference multi-region architecture

```text
                     Global DNS / Traffic Manager
                        Health and policy routing
                           /             \
                          v               v
                Region A (Primary)   Region B (DR)
                -----------------   --------------
                WAF / API Gateway   WAF / API Gateway
                       |                    |
                OpenShift / OCP       OpenShift / OCP
                ----------------     ----------------
                Payment Service      Payment Service
                Account Service      Account Service
                Risk Service         Risk Service
                       |                    |
                Regional data       Replicated data
                and Kafka           and Kafka
                       |                    |
                       +---- replication ---+
```

This is a conceptual architecture. Actual data replication and write ownership must be designed per datastore and business capability.

## 5. Active-passive vs active-active

### Active-passive

One region normally serves writes and customer traffic; the secondary region is prepared for recovery.

Advantages:
- Clearer write ownership.
- Easier to reason about consistency for many transactional systems.
- Lower steady-state compute cost than full active-active.

Challenges:
- Failover time and data promotion.
- Replication lag and potential data loss.
- Standby drift if it is not exercised.
- Failback complexity.

### Active-active

Multiple regions serve traffic concurrently.

Advantages:
- Can reduce regional latency.
- Can maintain service during a regional outage if the surviving region has enough capacity.
- Better utilization of deployed capacity.

Challenges:
- Concurrent writes and conflict resolution.
- Global identity and routing.
- Cross-region latency and consistency.
- Duplicate processing and idempotency.
- Split-brain and failover/failback complexity.

Active-active is not simply deploying the same application twice. It requires explicit data ownership and conflict-resolution semantics.

## 6. Data replication and consistency

Evaluate each data store independently:

- Synchronous replication can reduce acknowledged data loss but may add latency and reduce availability during network partitions.
- Asynchronous replication usually reduces write latency but introduces replication lag and a nonzero potential RPO.
- Logical replication and change data capture can support selected cross-region data movement.
- Backups are still required; replication can copy accidental deletion or corruption.

For each datastore, document:
- Source of truth and write region.
- Replication mode and lag monitoring.
- Promotion/fencing procedure.
- Recovery of in-flight transactions.
- Consistency guarantees and conflict policy.
- Backup retention and point-in-time restore.
- Reconciliation after recovery.

For financial ledgers, avoid multi-writer conflict handling unless the ledger model and invariants explicitly support it. A single-writer ownership model per account or ledger partition is often easier to reason about.

## 7. Kafka disaster recovery

Kafka DR requires planning for both broker availability and event continuity.

Consider:
- Cluster replication strategy and supported tooling.
- Topic/configuration synchronization.
- Consumer group offsets and checkpoint recovery.
- Schema Registry and schema compatibility.
- ACLs, quotas, certificates, and secrets.
- Producer/consumer endpoint switching.
- Duplicate delivery and replay behavior.
- Ordering guarantees after failover.
- Replication lag and the chosen RPO.

Cross-cluster replication does not automatically preserve all consumer state or provide exactly-once processing across independent clusters. Design consumers to be idempotent and make replay/reconciliation procedures explicit.

## 8. DNS and global traffic failover

A global traffic manager or DNS policy can route clients to a healthy region using health checks, weights, geography, or latency policies.

Consider:
- DNS TTL and client-side caching.
- Health-check accuracy and dependency awareness.
- Failover detection and routing convergence time.
- Connection reuse and long-lived sessions.
- Regional capacity after traffic shifts.
- Controlled failback to avoid flapping.

DNS failover is not instantaneous for every client. Use application-level retry and endpoint strategy appropriate to the client, and test actual resolver behavior.

## 9. Split-brain prevention and write fencing

A split-brain condition occurs when two regions both believe they are authoritative for the same writes.

Controls may include:
- Explicit primary ownership and a documented promotion authority.
- Quorum or lease-based coordination where appropriate.
- Fencing tokens or monotonically increasing epochs.
- Revoking or isolating the old primary before enabling writes in the new primary.
- Idempotency keys and duplicate detection.
- Reconciliation of uncertain in-flight operations.

Do not promote a secondary while the original primary may still accept writes unless the architecture has a proven conflict strategy.

## 10. Banking payment recovery workflow

A controlled regional recovery sequence might be:

1. Declare the incident and identify the affected failure domain.
2. Stop or isolate unsafe writes in the failed or partitioned region.
3. Confirm the latest recoverable data position and replication lag.
4. Obtain authorized promotion approval according to the runbook.
5. Fence the previous primary to prevent split-brain.
6. Promote the secondary data stores and validate consistency.
7. Start or scale critical services in dependency order.
8. Validate identity, certificates, secrets, database connectivity, Kafka, and external integrations.
9. Shift traffic gradually and monitor error rate, latency, and business outcomes.
10. Reconcile uncertain payments and duplicate events before declaring full recovery.
11. Preserve evidence and communicate customer/business impact.
12. Plan failback only after the original region is safe and data is reconciled.

Never blindly replay all payment commands. Use business status, idempotency keys, ledger evidence, and reconciliation rules to determine the correct outcome.

## 11. Backups and restore

Replication is not a backup. A resilient design includes:
- Encrypted backups with access separation.
- Immutable or protected backup copies where required.
- Point-in-time recovery for supported databases.
- Defined retention and deletion policy.
- Restore procedures tested in an isolated environment.
- Backup integrity checks and evidence of successful restore.
- Protection of encryption keys and backup credentials.

A backup is useful only if it can be restored within the required RTO and produces data that meets the RPO.

## 12. DR testing and business continuity

Test progressively:

- Tabletop exercise: validate roles, decisions, and communication.
- Component restore: restore a database or service from backup.
- AZ failover: validate zone resilience.
- Regional failover: execute controlled promotion and traffic shift.
- Failback: return to the preferred region safely.
- Data reconciliation: validate financial and operational correctness.

Capture actual RTO/RPO, replication lag, decision time, recovery steps, defects, and remediation owners. A documented plan that has never been tested is not evidence of recoverability.

## 13. Multi-region security and operations

- Use separate but governed workload identities and secrets per region.
- Plan certificate and trust-bundle rotation across regions.
- Replicate only data permitted by residency and privacy requirements.
- Protect cross-region replication channels with encryption and least privilege.
- Ensure logs, metrics, traces, and audit evidence remain accessible during a regional outage.
- Keep deployment artifacts and infrastructure definitions available independently of the primary region.
- Avoid a single-region CI/CD, DNS, identity, or secrets dependency that prevents recovery.
- Define who can declare DR and authorize promotion.

## 14. DR non-functional requirements

| Requirement | Example measure |
|---|---|
| RTO | Time from declaration to service restoration |
| RPO | Maximum recoverable data gap |
| Replication health | Lag and replication error thresholds |
| Recovery capacity | Secondary region can sustain defined critical load |
| Data integrity | Reconciliation and ledger invariants pass |
| Failover | Traffic shift completes within agreed window |
| Failback | Controlled return without losing or duplicating committed work |
| Operability | Runbooks, owners, access, and evidence available |
| Security | Keys, secrets, identities, and audit remain protected |

## 15. Hands-on exercises

1. Create a business impact analysis for payment initiation, account inquiry, notifications, and analytics.
2. Assign RTO/RPO targets and justify them with business impact.
3. Draw active-passive and active-active variants for a payment platform.
4. Design a single-writer ownership model for financial ledger partitions.
5. Document Kafka topic, schema, ACL, and consumer-offset recovery.
6. Simulate replication lag and decide whether promotion is safe.
7. Write a regional failover runbook with explicit fencing steps.
8. Restore a database backup into an isolated environment and measure recovery time.
9. Run a controlled traffic shift and observe DNS/client convergence.
10. Create a post-failover reconciliation checklist for uncertain payments.

## 16. Architect-level interview questions

1. Explain the difference between multi-AZ high availability and multi-region disaster recovery.
2. How do RTO and RPO influence architecture and cost?
3. When would you choose active-passive over active-active for banking?
4. How do you prevent split-brain during regional failover?
5. What are the trade-offs between synchronous and asynchronous replication?
6. Why is cross-region Kafka replication not equivalent to a complete Kafka DR plan?
7. How do you recover consumer offsets, schemas, ACLs, and credentials?
8. What happens to in-flight payments when the primary region fails?
9. How do you avoid duplicate financial transactions during replay?
10. How do you prove that backups meet the RTO and RPO?
11. What are the risks of DNS-based failover?
12. How do you perform failback without losing writes accepted in the DR region?
13. How do you maintain observability and security during a regional outage?
14. How would you prioritize recovery across payment, account, notification, and analytics services?

## 17. Suggested repository structure

```text
16-multi-region-and-disaster-recovery/
├── README.md
└── disaster-recovery-readiness-checklist.md
```

## Further reading

- AWS Well-Architected Reliability Pillar: https://docs.aws.amazon.com/wellarchitected/latest/reliability-pillar/
- AWS disaster recovery guidance: https://docs.aws.amazon.com/whitepapers/latest/disaster-recovery-workloads-on-aws/
- Kubernetes documentation: https://kubernetes.io/docs/
- Apache Kafka documentation: https://kafka.apache.org/documentation/
