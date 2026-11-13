# 19. Enterprise Banking Reference Architecture

## Learning objectives

Bring the previous architecture topics together into a coherent enterprise banking platform. This reference design uses a Java 21 / Spring Boot microservices backend, React channel, Kafka, Redis, relational and NoSQL data stores, OpenShift on AWS (ROSA/OCP), and enterprise security and operations capabilities.

This is a reference architecture, not a vendor-specific deployment blueprint. Validate product versions, cloud service limits, regulatory requirements, network topology, and operational ownership before implementation.

## 1. Business scope and capabilities

A representative digital banking platform supports:

- Customer and party profile management.
- Account inquiry and account servicing.
- Payment initiation, authorization, execution, and status tracking.
- Ledger posting and transaction history.
- Limits, fraud/risk checks, and approval workflows.
- Notifications and customer communications.
- Operational dashboards, audit, reconciliation, and reporting.

Keep the ledger as the authoritative financial record. A payment status, account balance projection, cache entry, or analytics view must not silently become a competing source of truth.

## 2. High-level architecture

```text
                         Customers / Operations Users
                                      |
                                      v
                              Browser / React UI
                                      |
                         HTTPS + OIDC access token
                                      |
                                      v
                DNS / WAF / CloudFront (static UI delivery)
                                      |
                         S3 (React static assets)
                                      |
                       API requests to application edge
                                      |
                                      v
                           AWS ALB / API Gateway
                         - routing and edge policies
                         - token validation / quotas
                         - request limits and access logs
                                      |
                            mTLS / trusted identity
                                      |
                                      v
                       OpenShift on AWS (ROSA/OCP)
       +----------------+----------------+----------------+
       |                |                |                |
       v                v                v                v
 Customer Service  Account Service  Payment Service  Risk Service
       |                |                |                |
       +----------------+----------------+----------------+
                                      |
                          Kafka event backbone
                     commands/events / async workflows
                                      |
                 +--------------------+-------------------+
                 |                    |                   |
                 v                    v                   v
            Ledger Service       Notification       Reporting /
                 |                Service            Read Models
                 |
           Authoritative ledger DB

 Data services: PostgreSQL / Oracle RDS / DynamoDB / Redis
 Security: PingFederate, JWT, mTLS, internal PKI, Vault, IAM
 Delivery: Bitbucket -> Jenkins -> image registry -> OpenShift
 Operations: OpenTelemetry -> Collector -> Splunk / metrics / traces
 Resilience: Multi-AZ, backups, regional DR, tested recovery runbooks
```

The exact edge path depends on the enterprise network and AWS design. CloudFront/S3 commonly serves static React assets; API traffic may follow a separately designed ALB/API Gateway path. Do not assume every API request must pass through CloudFront or that ALB and API Gateway are interchangeable.

## 3. Logical service decomposition

| Service | Responsibility | Data ownership (example) |
|---|---|---|
| Customer Service | Customer profile and party relationships | Customer database |
| Account Service | Account metadata, status, product relationship | Account database |
| Payment Service | Payment lifecycle and orchestration | Payment database |
| Limit Service | Transaction and channel limits | Limit database |
| Risk/Fraud Service | Risk evaluation and decision evidence | Risk store |
| Ledger Service | Authoritative debit/credit postings | Ledger database |
| Notification Service | Email/SMS/push delivery state | Notification store |
| API/BFF layer | Channel-specific composition and API shaping | Prefer no authoritative business data |
| Reporting/Query Service | Read-optimized projections | Projection/read database |

These are candidate boundaries. Validate them against domain discovery, transaction invariants, team ownership, and independent deployment value. Avoid splitting a single consistency boundary merely to increase the service count.

## 4. Payment lifecycle

A representative payment workflow:

1. Customer submits a payment request through the React UI.
2. Edge layer validates transport and applies request controls.
3. Payment Service authenticates the caller context and performs resource-level authorization.
4. Idempotency key is checked to prevent duplicate command execution.
5. Payment Service validates request, account status, and applicable limits.
6. Risk Service evaluates the transaction according to business policy.
7. Payment state is persisted in a local transaction.
8. An outbox record is committed with the payment state.
9. An event publisher delivers the event to Kafka.
10. Ledger Service processes the instruction idempotently and records the financial posting.
11. Payment status is updated based on the agreed workflow and ledger acknowledgement.
12. Notification and reporting consumers process events asynchronously.
13. Reconciliation detects missing, delayed, duplicate, or inconsistent outcomes.

The workflow must define when the customer sees `ACCEPTED`, `PENDING`, `POSTED`, `REJECTED`, or `FAILED`. A successful HTTP response should not be misrepresented as proof that final settlement or ledger posting has completed.

## 5. Payment sequence diagram

```text
Customer       API Edge       Payment Svc      Risk Svc       Kafka       Ledger Svc
   |              |                |               |             |              |
   |-- HTTPS ---->|                |               |             |              |
   |              |-- token check->|               |             |              |
   |              |                |-- authorize -->|             |              |
   |              |                |<-- decision ---|             |              |
   |              |                |-- local DB tx + outbox       |              |
   |              |                |-- publish event ------------>|              |
   |<-- accepted -|<---------------|               |             |              |
   |              |                |               |             |-- consume -->|
   |              |                |               |             |<-- result ---|
   |              |                |<-- status event / callback through agreed workflow
   |              |                |               |             |
```

This is conceptual. In a production design, explicitly model timeouts, retries, unknown outcomes, event ordering, duplicate delivery, compensation, and reconciliation.

## 6. Data architecture and ownership

Choose storage based on access patterns and consistency requirements:

- PostgreSQL or Oracle RDS: transactional relational data where ACID constraints and relational queries are required.
- DynamoDB: key-value/document access patterns with explicit partition and consistency design.
- Redis: cache, ephemeral coordination, or carefully bounded fast-access use cases; not the default financial source of truth.
- Snowflake: analytical workloads and governed reporting, not the synchronous transaction store.
- Kafka: durable event transport and replay within configured retention/replication boundaries; not a substitute for a transactional database.

Rules:
- Each service owns its writes and schema.
- Cross-service reads use APIs, events, or purpose-built projections.
- Use outbox/inbox or CDC where reliable event publication/consumption is required.
- Use idempotency and reconciliation for financial workflows.
- Define data classification, retention, encryption, residency, backup, and restore.

## 7. Edge, DNS, and frontend delivery

A common static UI pattern:

```text
Browser
  |
  | DNS resolution
  v
Enterprise DNS / Route 53 (according to ownership)
  |
  v
CloudFront distribution
  |
  v
S3 static website assets (React build)
```

API traffic is a separate path, for example:

```text
Browser
  |
  | HTTPS + bearer access token
  v
Enterprise DNS
  |
  v
WAF / ALB / API Gateway (ordering depends on design)
  |
  v
OpenShift Route / ingress / service
  |
  v
Backend microservice
```

Architecture decisions:
- Define authoritative DNS ownership (for example, Infoblox or Route 53 integration).
- Decide where WAF, TLS termination, and token validation occur.
- Keep static asset delivery separate from API routing where appropriate.
- Configure CloudFront cache policies and invalidation/versioned asset strategy.
- Ensure CORS, CSP, security headers, and API origin restrictions are deliberate.
- Do not expose internal service endpoints directly to public clients.

## 8. Identity, authentication, and authorization

Representative security flow:

- PingFederate or an approved enterprise IdP authenticates users and issues OIDC/OAuth tokens.
- Browser uses HTTPS and an access token for protected API calls.
- Edge validates token trust and applies coarse-grained policy.
- Resource-owning services validate trusted identity context and enforce resource-level authorization.
- Service-to-service calls use workload identity and mTLS where required.
- Internal PKI issues and rotates workload certificates.
- Vault or an approved secret manager controls secret access, leases, and rotation.
- IAM and Kubernetes service accounts follow least privilege.

JWT validation includes signature, issuer, audience, expiry, and required scopes/claims. A decoded JWT is not a validated JWT. A valid token does not by itself authorize access to every account or payment.

For typical public browser access, use HTTPS with OAuth/OIDC tokens. mTLS is commonly applied to controlled gateway-to-service and service-to-service connections rather than requiring client certificates from every public browser user.

## 9. Internal service communication

Use communication styles intentionally:

| Interaction | Candidate mechanism |
|---|---|
| Immediate validation or query | REST/gRPC |
| Business event distribution | Kafka |
| Long-running workflow | Saga orchestration/choreography |
| Cross-service read model | Event-driven projection / API composition |
| Reliable event publication | Transactional outbox / CDC |
| Duplicate protection | Idempotency key / inbox |

For every synchronous call define timeout, deadline, retry policy, circuit breaker, bulkhead, and fallback behavior. For events define schema compatibility, key/ordering strategy, delivery semantics, replay, DLT, and consumer ownership.

## 10. Deployment and runtime architecture

Representative delivery pipeline:

```text
Bitbucket
   |
   v
Jenkins CI
   |-- Java 21 / Maven build
   |-- unit / integration / contract tests
   |-- SAST / dependency / container scan
   |-- SBOM and image provenance
   v
Container Registry
   |
   v
GitOps configuration repository
   |
   v
Argo CD (if adopted)
   |
   v
OpenShift on AWS (ROSA/OCP)
   |-- Deployments / Services / Routes
   |-- ConfigMaps / external secrets
   |-- HPA / probes / resource controls
   |-- Network policies / service identity
```

Use immutable image digests, environment-specific configuration, rolling/canary/blue-green strategies where justified, backward-compatible APIs/events, and expand-and-contract database migrations. Retain release evidence and define rollback versus forward-fix criteria.

## 11. Observability and production operations

Instrument every critical business journey with:
- Metrics: request rate, errors, latency, saturation, TPS, Kafka lag, DB pool waits.
- Logs: structured records with service, environment, version, trace ID, span ID, and business correlation ID.
- Traces: end-to-end spans across gateway, services, databases, and asynchronous Kafka boundaries.

OpenTelemetry can instrument and export telemetry through a Collector. Splunk may be used for log search and analytics; metrics and traces may be stored in approved platforms and correlated through trace context.

Define SLIs/SLOs, actionable alerts, error budgets, on-call ownership, incident response, RCA, and runbooks. Redact tokens, secrets, and sensitive financial/PII data from telemetry.

## 12. Resilience, scaling, and performance

Design for:
- Multi-AZ service and data availability.
- Horizontal pod autoscaling with tested requests/limits and cluster capacity.
- Bounded concurrency, backpressure, load shedding, and rate limits.
- Database connection-pool sizing across all replicas.
- Kafka partition sizing, key distribution, and consumer parallelism.
- Redis cache TTL, invalidation, stampede protection, and safe degradation.
- Dependency timeouts, retries with jitter, circuit breakers, and bulkheads.
- Capacity tests at expected peak plus agreed headroom.

Scale-out does not create database or downstream capacity automatically. Validate the entire critical path under realistic load.

## 13. Multi-region disaster recovery

Select DR strategy per workload: backup/restore, pilot light, warm standby, active-passive, or active-active.

For each capability define:
- Business-approved RTO and RPO.
- Data source of truth and write ownership.
- Replication mode and lag thresholds.
- Kafka topic/schema/ACL/offset recovery.
- Split-brain prevention and write fencing.
- Traffic failover and DNS convergence.
- In-flight payment identification and reconciliation.
- Backup restore and tested failback.

Do not assume active-active is automatically safer. Financial ledger write ownership and conflict semantics must be explicit.

## 14. Security and compliance design considerations

- Apply Zero Trust and least privilege across user, service, operator, and CI identities.
- Classify and minimize customer and financial data.
- Encrypt data in transit and at rest with managed key policies.
- Protect secrets and certificates with controlled lifecycle management.
- Enforce resource-level authorization and maker-checker controls where required.
- Maintain tamper-resistant audit evidence for financial and privileged actions.
- Scan dependencies, source, container images, and infrastructure definitions.
- Define data residency, retention, deletion, and access-review controls with compliance stakeholders.

This reference does not claim compliance with any specific regulation. Map controls to the institution's applicable regulatory and internal standards.

## 15. Example architecture NFR catalogue

The following are example categories. Actual targets must be approved through business impact analysis, workload testing, and risk review.

| Category | What to specify |
|---|---|
| Availability | Service SLO, maintenance windows, dependency assumptions |
| Performance | Peak TPS/RPS, p95/p99 latency, payload and workload profile |
| Scalability | Scale-out time, max capacity, headroom, tenant distribution |
| Consistency | Ledger invariants, payment status semantics, read freshness |
| Durability | Commit guarantees, replication behavior, backup retention |
| Recovery | RTO, RPO, failover/failback and reconciliation |
| Security | Authentication, authorization, encryption, key/secret rotation |
| Audit | Actor/action/resource/outcome evidence and retention |
| Operability | Logs, metrics, traces, alerts, runbooks, ownership |
| Maintainability | Independent deployment, API/event compatibility, ADRs |
| Cost | Infrastructure, data transfer, telemetry, licensing and DR cost |

For each NFR record: definition, measurement method, target, workload conditions, owner, test evidence, and exception process.

## 16. Architecture decision records to prepare

1. Service boundaries and bounded contexts.
2. Payment workflow: synchronous checks versus asynchronous processing.
3. Ledger ownership and posting invariants.
4. Database selection per service and data replication.
5. REST/gRPC/Kafka interaction policy.
6. API edge topology and DNS ownership.
7. Identity provider, token validation, mTLS and PKI model.
8. Vault/secret-management integration.
9. OpenShift topology, autoscaling and deployment strategy.
10. Observability platform, sampling, retention and privacy.
11. Multi-AZ and multi-region DR strategy.
12. Data residency, audit, retention and compliance controls.

## 17. End-to-end architect interview scenario

**Scenario:** A bank is modernizing a legacy payment platform. It must support peak traffic growth, protect financial correctness, integrate with existing enterprise identity, and deploy independently on OpenShift on AWS.

Structure your answer:

1. Clarify business capabilities, actors, critical journeys, and constraints.
2. Define bounded contexts and service/data ownership.
3. Draw the edge, application, messaging, and data architecture.
4. Explain payment state transitions, ledger posting, idempotency, outbox, and reconciliation.
5. Explain OAuth/OIDC, JWT, mTLS, PKI, Vault, and resource authorization.
6. Explain CI/CD, immutable images, rollout, and schema evolution.
7. Define observability, SLOs, alerting, and incident management.
8. Quantify workload, capacity, latency budgets, and autoscaling.
9. Define AZ/region failure modes, RTO/RPO, fencing, and recovery.
10. Present trade-offs, ADRs, risks, and a phased migration plan.

## 18. Suggested phased implementation roadmap

**Phase 1 — Foundation**
- Domain discovery, service ownership, API standards, identity integration.
- CI/CD, container standards, observability baseline, secrets management.

**Phase 2 — First business capability**
- Extract or build one bounded context.
- Establish database ownership, API/event contracts, and production runbooks.
- Validate security, performance, and deployment independence.

**Phase 3 — Payment workflow**
- Implement idempotency, outbox/inbox, Saga/workflow state, ledger integration, and reconciliation.
- Add operational dashboards and business audit evidence.

**Phase 4 — Scale and resilience**
- Load/capacity tests, HPA tuning, fault injection, multi-AZ recovery.
- Test backups, regional DR, failover, and failback.

**Phase 5 — Modernization at scale**
- Migrate additional capabilities incrementally.
- Retire legacy integrations only after reconciliation and business acceptance.
- Review service boundaries and operational cost continuously.

## 19. Hands-on capstone exercises

1. Draw a complete C4 context, container, and component view for the banking platform.
2. Create a service catalogue with owner, API, events, datastore, SLO, and dependencies.
3. Implement a payment API with idempotency and validation.
4. Add an outbox publisher and an idempotent Kafka consumer.
5. Model ledger posting and reconciliation for uncertain outcomes.
6. Configure Spring Security resource-server validation and resource-level authorization.
7. Secure service-to-service communication with test mTLS certificates.
8. Integrate Vault or a local approved secrets test setup without committing credentials.
9. Build a Jenkins pipeline and deploy an immutable image to OpenShift.
10. Add OpenTelemetry traces, structured logs, and service metrics.
11. Load test the payment flow and identify the first bottleneck.
12. Write an AZ/region DR runbook and perform a controlled recovery exercise.
13. Produce ADRs for the major architectural trade-offs.
14. Present the architecture in a 30-minute solution-architect review.

## 20. Architect-level interview questions

1. Draw and explain the end-to-end architecture of a modern banking payment platform.
2. How do you identify bounded contexts and avoid a distributed monolith?
3. How do you ensure that a payment is not posted twice?
4. What is the source of truth for account balances and ledger entries?
5. How do you handle an unknown outcome when a downstream timeout occurs?
6. How do you combine REST, Kafka, Saga, and outbox patterns?
7. How does PingFederate integrate with a Spring Boot resource server?
8. Where do you enforce JWT validation and resource-level authorization?
9. Where is mTLS required, and how are certificates rotated?
10. How do you scale a 5,000 TPS payment platform without overwhelming the database?
11. How do you deploy 30 microservices independently with backward compatibility?
12. How do you trace a payment across asynchronous Kafka consumers?
13. How do you recover from a regional outage without duplicating financial transactions?
14. What architecture NFRs would you present to a bank's architecture review board?
15. How would you phase migration from a legacy monolith while maintaining business continuity?

## Further reading

- AWS Well-Architected Framework: https://aws.amazon.com/architecture/well-architected/
- AWS Prescriptive Guidance: https://docs.aws.amazon.com/prescriptive-guidance/
- OpenShift documentation: https://docs.openshift.com/
- Spring Boot documentation: https://docs.spring.io/spring-boot/
- Spring Security documentation: https://docs.spring.io/spring-security/reference/
- Apache Kafka documentation: https://kafka.apache.org/documentation/
- OpenTelemetry documentation: https://opentelemetry.io/docs/
- OWASP API Security: https://owasp.org/API-Security/
