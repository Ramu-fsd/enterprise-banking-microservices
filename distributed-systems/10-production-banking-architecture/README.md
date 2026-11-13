# 10 — Production Banking Distributed Systems Architecture

**Solution Architecture Portfolio Module · Java 21 · Spring Boot · Kafka · PostgreSQL · Redis · OCP on AWS**

This capstone brings together the concepts from Sections 01–09 and presents a production-oriented reference architecture for a digital banking payment platform.

> This is an architecture and design exercise, not a deployable banking platform. The diagrams and design decisions are intended for portfolio discussion and Solution Architect interviews.

## 1. Business context

A bank needs to accept payment instructions from digital channels, validate and authorize them, reserve/debit funds, maintain an auditable ledger, publish events to downstream systems, and expose payment status and history.

### Functional scope

- Submit domestic account-to-account payments.
- Validate customer, account, limits, and payment instruction.
- Enforce idempotency for client retries.
- Execute payment workflow using an orchestrated Saga.
- Record immutable ledger entries.
- Publish domain events through a transactional outbox.
- Build a query-optimized payment history projection.
- Support reconciliation, exception handling, and operational replay.

### Out of scope

- Actual payment-rail connectivity and settlement certification.
- Real customer identity provider configuration.
- Production cryptographic key material or secrets.
- Regulatory/legal interpretation for a specific jurisdiction.

## 2. High-level architecture

```mermaid
flowchart TB
  CH[Mobile / Web / Partner Channels] --> EDGE[DNS + WAF + CDN]
  EDGE --> ALB[Application Load Balancer]
  ALB --> GW[API Gateway]
  GW --> AUTH[Identity Provider / JWT Validation]
  GW --> PAY[Payment API on OCP]
  PAY --> IDEM[(Idempotency Store)]
  PAY --> ORCH[Payment Saga Orchestrator]
  ORCH --> ACCT[Account Service]
  ORCH --> RISK[Risk / Limits Service]
  ORCH --> LEDGER[Ledger Service]
  ORCH --> OUTBOX[(Transactional Outbox)]
  OUTBOX --> PUB[Outbox Publisher / CDC]
  PUB --> K[(Kafka)]
  K --> HIST[Payment History Projection]
  K --> NOTIFY[Notification Service]
  K --> RECON[Reconciliation]
  HIST --> READ[(Read Model DB)]
  PAY --> CORE[(Operational PostgreSQL)]
  ACCT --> CORE
  LEDGER --> LDB[(Ledger DB)]
  READ --> QAPI[Payment Query API]
  QAPI --> GW
  OBS[Logs / Metrics / Traces / Alerts] -.-> PAY
  OBS -.-> ORCH
  OBS -.-> K
  OBS -.-> ACCT
  OBS -.-> LEDGER
```

### Main components

| Component | Responsibility | Key design concern |
|---|---|---|
| DNS / WAF / CDN / ALB | Edge routing and protection | TLS, WAF rules, health checks, routing |
| API Gateway | Authentication enforcement, routing, throttling | JWT validation, scopes, rate limits |
| Payment API | Accept and validate payment commands | Idempotency, input validation |
| Saga Orchestrator | Coordinate payment state transitions | Durable state, timeout, compensation |
| Account Service | Account status, available balance, holds | Concurrency and balance invariants |
| Risk / Limits | Risk decision and payment limits | Low latency, decision traceability |
| Ledger Service | Immutable accounting entries | Double-entry invariants, auditability |
| Outbox Publisher | Publish committed domain events | At-least-once delivery |
| Kafka | Durable event distribution | Partitioning, replication, consumer lag |
| History Projection | Build query-optimized views | Eventual consistency, replay |
| Reconciliation | Detect internal/external mismatches | Repeatability, exception workflow |
| Observability | Operational visibility | Correlation IDs, SLOs, actionable alerts |

## 3. Payment command flow

```mermaid
sequenceDiagram
  autonumber
  participant C as Channel
  participant G as API Gateway
  participant P as Payment API
  participant I as Idempotency Store
  participant S as Saga Orchestrator
  participant A as Account Service
  participant R as Risk Service
  participant L as Ledger Service
  participant O as Outbox
  participant K as Kafka

  C->>G: POST /payments + Idempotency-Key
  G->>G: Validate JWT, scopes, throttling
  G->>P: Forward authenticated request
  P->>I: Find key + request fingerprint
  alt Same key and same request
    I-->>P: Stored response
    P-->>C: Replay original result
  else New key
    P->>S: Start payment workflow
    S->>R: Evaluate risk and limits
    R-->>S: Approve / Reject
    S->>A: Place funds hold
    A-->>S: Hold reference
    S->>L: Post ledger entries
    L->>O: Persist ledger + outbox in transaction
    O-->>S: Commit confirmed
    S-->>P: Payment accepted / processing
    P->>I: Persist key, fingerprint, response
    P-->>C: 202 Accepted + paymentId
    O->>K: Publish PaymentPosted
  end
```

**Important:** A real implementation must define exactly where the payment command, workflow state, idempotency record, and outbox record commit. The diagram is a logical flow; it does not imply a single distributed database transaction across services.

## 4. Saga state model and compensation

```mermaid
stateDiagram-v2
  [*] --> RECEIVED
  RECEIVED --> VALIDATING
  VALIDATING --> REJECTED: validation / risk failure
  VALIDATING --> FUNDS_HELD: hold succeeds
  FUNDS_HELD --> LEDGER_POSTED: ledger commit succeeds
  LEDGER_POSTED --> COMPLETED: workflow finalized
  FUNDS_HELD --> COMPENSATING: downstream failure
  LEDGER_POSTED --> COMPENSATING: later step fails
  COMPENSATING --> COMPENSATED: all compensations succeed
  COMPENSATING --> MANUAL_REVIEW: compensation fails
  COMPLETED --> [*]
  REJECTED --> [*]
  COMPENSATED --> [*]
  MANUAL_REVIEW --> [*]
```

### Example compensation rules

| Forward action | Compensation / recovery |
|---|---|
| Place account hold | Release the hold |
| Debit account | Post a compensating credit, never erase history |
| Post ledger transaction | Use a reversal transaction with linkage to original |
| Send notification | Usually no compensation; send correction notification if needed |
| Publish event | Publish a correction/reversal event; do not attempt to erase a consumed event |

A Saga is not a substitute for a ledger's atomic transaction. Each service must protect its own invariants and persist workflow progress.

## 5. Data ownership and consistency

| Data | System of record | Consistency expectation |
|---|---|---|
| Payment command and lifecycle | Payment service DB | Strong within service transaction |
| Account balance / holds | Account service DB | Strong conditional updates |
| Ledger entries | Ledger DB | Strong, append-only accounting |
| Idempotency key | Payment service DB | Unique constraint and durable replay |
| Outbox event | Same DB transaction as owning change | Atomic with local state |
| Kafka event | Kafka topic | At-least-once delivery handling |
| Payment history | Projection DB | Eventual consistency |
| Cache | Redis | Disposable / rebuildable; not source of truth |

### Example ledger invariant

For every posted journal transaction:

\[
\sum \text{debits} = \sum \text{credits}
\]

Use a database transaction to persist all journal lines for one journal transaction. Enforce uniqueness for the business transaction reference and reversal relationship.

## 6. Kafka topic and partition strategy

Example topics:

| Topic | Key | Purpose |
|---|---|---|
| `payment.lifecycle.v1` | `paymentId` | Payment state changes |
| `ledger.posted.v1` | `accountId` or journal reference | Ledger posting notifications |
| `account.hold.v1` | `accountId` | Hold lifecycle events |
| `payment.reconciliation.v1` | `paymentId` | Reconciliation inputs |
| `payment.dlq.v1` | Original key | Poison-message investigation |

Design notes:

- Choose a key based on the ordering boundary. `paymentId` preserves per-payment ordering; `accountId` may be better when account-level order is required.
- More partitions increase parallelism but do not preserve global ordering.
- Replication factor, `min.insync.replicas`, producer acknowledgements, and ISR behavior must match the durability objective.
- Consumers should use stable event IDs and durable deduplication.
- Retry topics and DLQs need ownership, alerting, retention, replay controls, and audit records.
- Schema compatibility must be governed; use a schema registry and an explicit compatibility policy.

## 7. Idempotency and duplicate protection

For `POST /payments`:

1. Client supplies a high-entropy `Idempotency-Key`.
2. Server authenticates caller and scopes the key to tenant/client + operation.
3. Server calculates a canonical request fingerprint.
4. Unique database constraint prevents concurrent key creation.
5. Same key and same fingerprint returns the stored outcome.
6. Same key and different fingerprint returns HTTP 409.
7. Retention policy defines how long the key remains replayable.

For event consumers:

- Insert `eventId` into a `processed_events` table with a unique constraint.
- Apply the consumer's database side effect in the same local transaction.
- If the event ID already exists, skip the side effect and acknowledge according to the consumer's offset strategy.
- Do not claim end-to-end exactly-once merely because Kafka producer idempotence or transactions are enabled.

## 8. Distributed coordination

Use distributed locks or leader election only when the use case genuinely requires coordination, for example a single active reconciliation coordinator.

- Use leases with bounded expiry and owner validation.
- Treat renewal failure as loss of leadership; stop protected work.
- Use fencing tokens enforced by the protected database/resource to reject stale workers.
- Persist job checkpoints and make work resumable.
- Prefer database uniqueness, conditional updates, and optimistic locking for financial correctness.
- Do not rely on a Redis lease alone to protect money movement across failover or process pauses.

## 9. Security architecture

### Authentication and authorization

- OAuth2/OIDC identity provider issues signed JWT access tokens.
- Gateway validates issuer, audience, signature, expiry, and required scopes.
- Services validate tokens or use a trusted service identity model; do not trust caller-supplied identity headers.
- Enforce object-level authorization: the caller must be entitled to debit the source account.
- Use mTLS for service-to-service identity where required by the platform security model.
- Browser-to-edge TLS is not browser mTLS by default. Client certificate authentication is appropriate only for managed clients with provisioned certificates.

### Secrets and certificates

- Store credentials and private keys in an approved secrets manager such as Vault.
- Use short-lived dynamic credentials where supported.
- Rotate certificates and secrets with overlap, reload strategy, expiry monitoring, and rollback.
- Keep secrets out of Git, container images, logs, and build output.

### Data protection

- Encrypt traffic in transit and sensitive data at rest.
- Minimize PAN/account/customer data in events and logs.
- Apply tokenization or masking where appropriate.
- Define retention, access logging, key management, and deletion requirements with security/compliance teams.

## 10. Deployment topology — OCP on AWS

```mermaid
flowchart TB
  U[Users / Partner Systems] --> DNS[Enterprise DNS / Route 53]
  DNS --> WAF[AWS WAF]
  WAF --> EDGE[CloudFront for static web assets]
  EDGE --> S3[(S3 static UI origin)]
  WAF --> ALB[ALB / Ingress entry]
  ALB --> OCP[OpenShift on AWS]
  subgraph OCP[OpenShift on AWS / ROSA]
    GW[Gateway workloads]
    P[Payment API pods]
    A[Account Service pods]
    L[Ledger Service pods]
    O[Outbox Publisher pods]
    Q[Query API pods]
  end
  OCP --> PG[(Managed PostgreSQL)]
  OCP --> REDIS[(Redis)]
  OCP --> KAFKA[(Managed Kafka / Confluent)]
  OCP --> VAULT[Vault / Secrets]
  OCP --> OBS[Splunk / Metrics / Tracing]
```

Deployment considerations:

- Keep UI static assets on S3 behind CloudFront when appropriate; API traffic follows a separate protected path.
- Use OpenShift Routes/Ingress and AWS load balancing according to the actual ROSA networking design.
- Configure pod requests/limits, readiness/liveness/startup probes, HPA, PodDisruptionBudgets, topology spread, and graceful shutdown.
- Use Jenkins pipelines for build, tests, image scan, signing, deployment promotion, and rollback.
- Use Terraform for repeatable infrastructure provisioning with remote state and controlled approvals.
- Separate dev/test/stage/prod accounts and secrets; avoid sharing production credentials.

## 11. Non-functional requirements (illustrative targets)

These are **example starting targets**, not universal banking standards. Confirm them with product owners, operations, risk, and compliance using workload data.

| NFR | Illustrative target | Design / validation |
|---|---|---|
| API latency | p95 < 300 ms for synchronous acceptance path | Load test; exclude asynchronous settlement completion |
| Availability | 99.95% monthly for payment submission | Multi-AZ, health checks, failover exercises |
| Throughput | 1,000 accepted payment commands/sec initial design point | Capacity model and sustained/peak tests |
| Durability | No acknowledged payment command lost under defined failure model | DB commit policy, backups, replication, recovery tests |
| Recovery time | RTO 30 minutes | Documented DR runbook and exercises |
| Recovery point | RPO 5 minutes or business-approved target | Replication and backup strategy |
| Security | No plaintext secrets; least privilege; encrypted traffic | Threat modeling, scans, access reviews |
| Auditability | Trace every state transition to actor and correlation ID | Immutable audit trail and retention |
| Scalability | Horizontal scale for stateless services and consumers | HPA, partition planning, load tests |
| Operability | Alert on SLO burn, queue lag, DLQ growth, stuck Saga | Dashboards, runbooks, on-call drills |

### Capacity questions to answer

- Is 1,000 TPS average, sustained peak, or burst?
- What is the peak-to-average ratio?
- What is the average and p99 request/response size?
- What is the Kafka event fan-out per payment?
- What is the database write amplification per payment?
- How much consumer lag can the business tolerate?
- What is the recovery throughput after a regional outage?

Do not size pods, database connections, or Kafka partitions from TPS alone.

## 12. Observability and SRE

### Correlation model

Propagate:
- `traceparent` / trace ID
- `correlationId`
- `paymentId`
- `sagaId`
- `eventId`
- `idempotencyKeyHash` (never log the raw key)

### Golden signals

- Latency: p50, p95, p99 by endpoint and dependency.
- Traffic: request rate, accepted/rejected payments, Kafka records.
- Errors: 4xx/5xx, dependency failures, Saga compensation failures.
- Saturation: CPU, memory, thread pools, DB pool usage, Kafka consumer lag.

### Suggested alerts

- Payment acceptance SLO burn rate.
- Outbox oldest unpublished event age.
- Kafka consumer lag above business threshold.
- DLQ growth or poison message rate.
- Saga stuck in intermediate state beyond timeout.
- Reconciliation breaks or unmatched settlement records.
- Database connection pool exhaustion.
- Certificate/secret expiry and failed rotation.

## 13. Failure-mode analysis

| Failure | Expected behavior | Recovery / control |
|---|---|---|
| Client times out after commit | Client retries with same key | Return original payment outcome |
| Account service unavailable | Saga waits/retries within policy | Timeout, then safe compensation or pending state |
| Ledger DB commits but response lost | Orchestrator retries with stable command ID | Ledger uniqueness/idempotency prevents duplicate posting |
| Outbox publisher crashes after Kafka publish | Event may be published again | Consumer deduplication |
| Consumer crashes before DB commit | Message is redelivered | DB transaction rolls back; process again |
| Consumer commits DB but offset commit fails | Message may be redelivered | Durable `eventId` deduplication |
| Redis leader lease expires during pause | Another leader may be elected | Fencing token at protected resource |
| Projection consumer is delayed | History is stale | Expose projection freshness / pending status |
| Region unavailable | Fail over according to DR plan | RTO/RPO exercise and reconciliation |

## 14. Architecture decisions (ADRs)

### ADR-001: Saga orchestration for multi-service payment workflow
**Decision:** Use an orchestrator for the core payment lifecycle.

**Reason:** The workflow has explicit business states, timeouts, compensation, and operational visibility. Orchestration makes the sequence and failure handling discoverable.

**Trade-off:** The orchestrator is a critical component and needs durable state, idempotent commands, and recovery procedures.

### ADR-002: Transactional outbox for database-to-event publication
**Decision:** Persist domain state and an outbox event in one local database transaction.

**Reason:** Avoid the dual-write gap between database commit and Kafka publish.

**Trade-off:** Publisher delivery is generally at-least-once; consumers must deduplicate.

### ADR-003: CQRS read model for payment history
**Decision:** Build a query-optimized projection from domain events.

**Reason:** Separate write-side invariants from high-volume history queries.

**Trade-off:** Reads may be eventually consistent. Expose freshness and handle read-your-writes expectations.

### ADR-004: Redis is coordination/cache, not financial source of truth
**Decision:** Use Redis for bounded coordination and caching only.

**Reason:** Financial invariants must be enforced by durable transactional stores and ledger rules.

**Trade-off:** Additional DB constraints and workflow logic are required; Redis availability is not the sole correctness boundary.

## 15. Interview explanation — 3-minute version

"I would design the payment platform around clear service ownership and durable business state. The channel submits a payment with an idempotency key. The edge and gateway enforce TLS, JWT validation, scopes, and throttling. The Payment API validates the command and starts a durable Saga. The orchestrator coordinates risk checks, account hold, and ledger posting. Each service owns its database and enforces its own invariants.

For reliable event publication, the service writes its state change and outbox record in one database transaction. A publisher sends outbox events to Kafka, so delivery is at-least-once. Consumers use stable event IDs and persist deduplication markers with their business updates. Payment history is a CQRS projection, so I explicitly account for eventual consistency and expose projection freshness.

For resilience, I define timeouts, bounded retries, circuit breakers, bulkheads, and compensation. Redis can coordinate a reconciliation leader, but I would not rely on a Redis lock to protect a financial invariant. I would use database constraints, conditional updates, and fencing where stale workers are possible.

Finally, I define measurable SLOs, capacity assumptions, RTO/RPO, observability, security controls, and tested operational runbooks before calling the design production-ready."

## 16. Suggested implementation order

1. Define payment state machine and API contracts.
2. Implement idempotent Payment API with PostgreSQL.
3. Implement Account and Ledger services with local invariants.
4. Implement durable Saga state and timeout/compensation.
5. Add transactional outbox and Kafka publication.
6. Add consumer deduplication and CQRS projection.
7. Add reconciliation and operational replay.
8. Add security, observability, resilience, and deployment automation.
9. Validate NFRs through load, chaos, failover, and DR testing.

## 17. Review checklist

- [ ] Every service has a clear data owner.
- [ ] No cross-service database writes.
- [ ] Payment commands and ledger postings are idempotent.
- [ ] Ledger entries are append-only and balanced.
- [ ] Saga state is durable and recoverable.
- [ ] Outbox publisher and consumers tolerate duplicates.
- [ ] Read model freshness is observable.
- [ ] Retries are bounded and use backoff/jitter.
- [ ] Locks have ownership checks and fencing where needed.
- [ ] Security, audit, retention, and access controls are reviewed.
- [ ] SLOs, RTO/RPO, and capacity assumptions are approved.
- [ ] Failure and disaster-recovery exercises are completed.

## License

MIT — Copyright (c) 2026 Ramu Boya.
