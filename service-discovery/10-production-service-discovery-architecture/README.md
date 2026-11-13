# Service Discovery 1.10 – Production-Grade Service Discovery Architecture

A documentation-first architecture capstone that consolidates the previous service-discovery modules into a production-oriented banking microservices design.

**Author:** Ramu Boya  
**Technology context:** Java 21, Spring Boot, Spring Cloud, Eureka, Spring Cloud Gateway, OAuth2/JWT, mTLS, Prometheus, Grafana, Kubernetes/OpenShift and AWS.

> This section is an architecture/design deliverable, not a runnable application. It provides HLDs, sequence flows, deployment views, security boundaries, NFRs, operational practices, architecture decisions and interview discussion points.

## 1. Business context

Design a secure, resilient service-discovery and API access platform for a banking/payment domain. External channels invoke APIs through a controlled edge. Internal services discover one another without hard-coded hostnames and ports. The design must support secure workload communication, observability, failure isolation and controlled deployment.

## 2. Logical HLD

```mermaid
flowchart TB
    U[Mobile / Web / Partner Channels] --> EDGE[DNS + WAF + Load Balancer]
    EDGE --> GW[API Gateway Cluster]
    GW --> IDP[Enterprise Identity Provider]
    GW --> REG[Service Discovery / Registry]
    GW --> CUST[Customer Service]
    GW --> PAY[Payment Service]
    PAY --> ACCT[Account Service]
    PAY --> RISK[Risk Service]
    PAY --> LEDGER[Ledger Service]
    PAY --> BUS[Kafka / Event Backbone]
    BUS --> NOTIFY[Notification Service]
    CUST --> CDB[(Customer DB)]
    PAY --> PDB[(Payment DB)]
    ACCT --> ADB[(Account DB)]
    LEDGER --> LDB[(Ledger DB)]
    REG -. service registration / discovery .- CUST
    REG -. service registration / discovery .- PAY
    REG -. service registration / discovery .- ACCT
    REG -. service registration / discovery .- RISK
    REG -. service registration / discovery .- LEDGER
    OBS[Metrics / Logs / Traces] --- GW
    OBS --- CUST
    OBS --- PAY
    OBS --- ACCT
    OBS --- RISK
    OBS --- LEDGER
```

## 3. Request flow – external payment API

```mermaid
sequenceDiagram
    participant App as Client Channel
    participant Edge as DNS/WAF/Load Balancer
    participant GW as API Gateway
    participant IDP as Identity Provider
    participant Reg as Service Registry
    participant Pay as Payment Service
    participant Risk as Risk Service
    participant Ledger as Ledger Service
    App->>Edge: HTTPS request + access token
    Edge->>GW: Forward protected request
    GW->>IDP: Validate token metadata/JWKS as configured
    IDP-->>GW: Signing keys / issuer metadata
    GW->>GW: Validate token, route and apply edge policy
    GW->>Reg: Resolve PAYMENT-SERVICE
    Reg-->>GW: Healthy registered instance(s)
    GW->>Pay: Forward request + trace context
    Pay->>Risk: Internal request over mTLS
    Risk-->>Pay: Risk decision
    Pay->>Ledger: Internal request over mTLS
    Ledger-->>Pay: Ledger result
    Pay-->>GW: Payment API response
    GW-->>App: HTTPS response
```

Token validation may use cached JWKS keys rather than a network call for every request. The identity provider is not necessarily synchronously called for each API request.

## 4. Service discovery lifecycle

```mermaid
sequenceDiagram
    participant S as Service Instance
    participant R as Registry
    participant C as Discovery Client
    participant Caller as Calling Service
    S->>R: Register service ID + instance metadata
    S->>R: Heartbeat / renewal
    Caller->>C: Resolve logical service ID
    C->>R: Fetch or refresh registry
    R-->>C: Available instances
    C-->>Caller: Instance list
    Caller->>S: Request to selected instance
    S-->>Caller: Response
    Note over S,R: Failed heartbeats eventually make an instance unavailable according to registry policy
```

Discovery is not health management by itself. Configure application health, readiness, registry lease/heartbeat behavior and load-balancer behavior together. Understand eventual consistency and stale registry data.

## 5. Deployment view – OpenShift on AWS

```mermaid
flowchart TB
    Internet[Internet / Partner Network] --> WAF[AWS WAF]
    WAF --> ALB[Application Load Balancer]
    ALB --> ROUTE[OpenShift Router / Ingress]
    subgraph ROSA[Red Hat OpenShift Service on AWS]
      subgraph NS[Banking Application Namespace]
        GW[Gateway Pods]
        C[Customer Pods]
        P[Payment Pods]
        A[Account Pods]
        R[Risk Pods]
        L[Ledger Pods]
        E[Eureka Registry Pods]
      end
      subgraph OPS[Platform / Observability Namespace]
        PROM[Prometheus]
        GRAF[Grafana]
        LOG[Central Log Platform]
        TRACE[OpenTelemetry Collector / Trace Backend]
      end
    end
    GW --> C
    GW --> P
    P --> A
    P --> R
    P --> L
    GW -.-> E
    C -.-> E
    P -.-> E
    PROM --> GW
    PROM --> P
    LOG --- NS
    TRACE --- NS
```

This is a logical deployment view. Actual ingress and load-balancer integration depends on the ROSA cluster configuration, AWS networking, exposure requirements and platform standards. Do not assume every deployment needs both an AWS ALB and OpenShift Router in the exact path; validate the selected ingress architecture.

## 6. Security architecture

### Edge security
- TLS at the public edge using approved certificates.
- WAF rules, request-size limits, DDoS controls and rate limiting.
- OAuth2/OIDC access-token validation at the gateway.
- Validate issuer, audience, signature, expiry and required scopes.
- Never trust identity headers supplied directly by clients.

### Service-to-service security
- mTLS for workload identity where required.
- Internal PKI or approved workload identity issuance.
- Certificate renewal, rotation, revocation and expiry monitoring.
- Service-level authorization for business operations.
- Secrets and private keys held in Vault/HSM/approved secret management.

### Data security
- Database credentials from managed secret storage.
- Encryption in transit and at rest.
- Least-privilege database/service identities.
- No tokens, account numbers or personal data in logs or metric labels.
- Audit trails for sensitive operations.

## 7. Resilience and failure behavior

| Failure | Expected design response |
|---|---|
| One service instance fails | Remove/unroute unhealthy instance; route to remaining healthy instances |
| Registry unavailable | Use cached discovery data if supported; avoid making registry a per-request hard dependency |
| Gateway instance fails | Load balancer routes to remaining gateway instances |
| Downstream latency increases | Enforce timeouts, concurrency limits and bounded queues |
| Downstream dependency unavailable | Circuit breaker / controlled failure; no uncontrolled retry storm |
| Kafka unavailable | Apply bounded retry, durable outbox or defined business fallback where required |
| Database unavailable | Fail safely; preserve transaction integrity and avoid retry amplification |
| Certificate expires | Alert before expiry; automate renewal and controlled rollout |
| Bad deployment | Readiness gates, progressive rollout and rollback strategy |

Retries should be bounded and used only when safe. Payment creation needs idempotency keys and duplicate protection; a client timeout does not prove the payment failed.

## 8. NFR starter matrix

These are example design targets for interview discussion, not universal commitments. Confirm them with business owners, traffic forecasts, risk, and platform constraints.

| NFR | Example target / design question |
|---|---|
| Availability | Define monthly SLO per critical API; e.g. 99.9% or higher based on business tier |
| Latency | Define p95/p99 per API and dependency budget; avoid one global latency number |
| Throughput | Load-test normal, peak and burst TPS; size gateway and services horizontally |
| Scalability | Stateless services, horizontal pod autoscaling, partitioned workloads where needed |
| Recovery | Set RTO/RPO per service and data store; test restore/failover |
| Security | OAuth2/OIDC, mTLS, encryption, least privilege, auditability |
| Resilience | Timeouts, circuit breakers, bulkheads, idempotency and graceful degradation |
| Observability | SLIs, SLOs, dashboards, traces, structured logs and actionable alerts |
| Operability | Automated deployment, rollback, runbooks, capacity and certificate management |
| Compliance | Data retention, audit trail, privacy, regional and regulatory requirements |

## 9. Suggested SLO model

For a payment API, define:
- Availability SLI: eligible successful API responses / eligible requests.
- Latency SLI: proportion of eligible requests below a business-agreed latency threshold.
- Business outcome metrics: approved, declined, pending and technical failure counts, separated from HTTP status.
- Error budget: derived from the availability SLO and reporting window.

Avoid defining a successful payment only as HTTP 200. A declined payment may be a valid business response, while a 200 with an incorrect ledger outcome is not business success.

## 10. Technology responsibility map

| Component | Responsibility |
|---|---|
| DNS / WAF / ALB | External name resolution, edge protection and ingress distribution |
| API Gateway | Routing, token validation, quotas, edge policies and request metadata |
| Eureka / Registry | Logical service registration and discovery |
| Spring Cloud LoadBalancer | Select an available service instance |
| OAuth2/OIDC | User/client authentication and delegated permissions |
| JWT | Signed claims carried by the access token |
| mTLS / PKI | Workload identity and mutual transport authentication |
| Vault / secret manager | Secret and key lifecycle management |
| Kafka | Asynchronous event distribution |
| Prometheus | Metrics collection and time-series storage |
| Grafana | Dashboards and visualization |
| OpenTelemetry | Instrumentation and trace/metric/log context propagation |
| OpenShift / Kubernetes | Container orchestration, health probes, scaling and rollout |

## 11. Architecture decisions (ADR summaries)

### ADR-001: Logical service discovery
Use service IDs rather than hard-coded instance addresses for internal calls. This decouples callers from instance replacement and scaling.

### ADR-002: API Gateway as controlled external entry
Use a gateway for routing and cross-cutting edge policy. Do not move all business authorization into the gateway.

### ADR-003: Database ownership
Prefer database-per-service ownership. Do not let services write directly into another service's database.

### ADR-004: mTLS plus application authorization
Use mTLS for workload identity and secure transport. Keep OAuth2/JWT scopes and business-level authorization for operation permissions.

### ADR-005: Observable-by-default services
Expose health and metrics through protected management endpoints; propagate trace context and correlation metadata.

## 12. Operational readiness checklist

- [ ] Service ownership and API contracts documented
- [ ] Discovery registration and stale-instance behavior tested
- [ ] Readiness and liveness probes configured correctly
- [ ] Gateway authentication, authorization and rate limits tested
- [ ] mTLS certificate issuance and rotation automated
- [ ] Secrets externalized from source control
- [ ] Timeouts and retry budgets agreed for every dependency
- [ ] Idempotency implemented for payment creation
- [ ] Dashboards cover traffic, errors, latency and saturation
- [ ] Alerts have runbooks, owners and severity
- [ ] Load, soak, failover and recovery tests completed
- [ ] RTO/RPO and backup restore tested
- [ ] Deployment rollback and database compatibility planned
- [ ] Security threat model and audit requirements reviewed

## 13. Interview questions for Solution Architect

1. Why use service discovery instead of hard-coded service URLs?
2. What happens if the registry becomes unavailable?
3. How do you prevent stale instances from receiving traffic?
4. What belongs in an API Gateway, and what should remain in services?
5. How do OAuth2 scopes differ from application roles?
6. What does mTLS prove, and what does it not prove?
7. How do you handle payment retries after a client timeout?
8. How would you size a service for peak TPS?
9. How do p95/p99 latency and error budgets guide design?
10. How would you deploy this architecture on OpenShift on AWS?
11. How would you rotate internal certificates without downtime?
12. What is your recovery strategy if a region or database becomes unavailable?

## 14. Suggested repository usage

Place this folder under:

`D:\MY-DEVELOPMENT\07-microservices\service-discovery\`

Suggested section folder name:

`10-production-service-discovery-architecture`

This capstone is documentation-only; the previous sections contain the runnable learning projects.

## Git commit

From the `service-discovery` repository root:

```powershell
git add .
git commit -m "docs: add production service discovery architecture capstone"
```
