# 07 - Production Banking Resilience Architecture

A documentation-led capstone for designing resilient banking and fintech microservices. This module consolidates the patterns from Sections 01-06 into a production-oriented architecture discussion.

**Author:** Ramu Boya  
**GitHub:** https://github.com/ramu-fsd  
**LinkedIn:** https://www.linkedin.com/in/ramuboya

## 1. Business Scenario

A customer initiates a payment. The Payment Service validates the request and coordinates mandatory checks with Account, Risk/Fraud, and Ledger services. A notification service sends customer updates asynchronously.

The architecture must remain predictable when dependencies are slow, unavailable, overloaded, or recovering. Financial correctness takes priority over returning a fast but misleading success response.

## 2. High-Level Architecture

```mermaid
flowchart TB
    Channel[Web / Mobile / Partner] --> Edge[WAF / API Gateway]
    Edge --> Pay[Payment Service]
    Pay --> Account[Account Service]
    Pay --> Risk[Risk and Fraud Service]
    Pay --> Ledger[Ledger Service]
    Pay --> Outbox[(Transactional Outbox)]
    Outbox --> Events[Event Broker]
    Events --> Notify[Notification Service]
    Events --> Recon[Reconciliation / Monitoring]

    Pay -. resilience controls .-> Controls[Timeouts | Retry | Circuit Breaker | Bulkhead | Rate Limiter | Safe Fallback]
    Controls -. protects .-> Risk
    Controls -. protects .-> Account
    Controls -. protects .-> Ledger
    Obs[Metrics / Logs / Traces / Alerts] --- Pay
    Obs --- Risk
    Obs --- Account
    Obs --- Ledger
```

This is a logical reference architecture. The exact topology, service boundaries, event broker, gateway, data stores, and deployment platform must be selected according to enterprise standards and workload requirements.

## 3. Payment Request Sequence

```mermaid
sequenceDiagram
    participant C as Client
    participant G as API Gateway
    participant P as Payment Service
    participant A as Account Service
    participant R as Risk Service
    participant L as Ledger Service
    participant E as Event Broker

    C->>G: POST /payments (idempotency key)
    G->>P: Authenticated request + correlation ID
    P->>P: Validate request and idempotency
    P->>A: Check account status / funds (bounded call)
    A-->>P: Account result
    P->>R: Risk assessment (resilience controls)
    alt Risk check completed
        R-->>P: Risk decision
        P->>L: Post ledger transaction (idempotent command)
        L-->>P: Ledger reference
        P->>E: Publish payment event via outbox
        P-->>G: Accepted/completed according to payment contract
        G-->>C: Payment response
    else Mandatory risk check unavailable
        R--xP: Timeout / unavailable
        P->>P: Preserve pending / review state
        P-->>G: Pending / retryable status
        G-->>C: Payment status reference
    end
```

The sequence is conceptual. Real payment processing may use a saga, workflow engine, asynchronous state machine, or synchronous orchestration depending on business and regulatory requirements.

## 4. Resilience Pattern Placement

| Pattern | Suggested boundary | Design purpose |
|---|---|---|
| Rate limiter | Gateway and selected service endpoints | Protect platform and expensive operations from excessive arrival rates |
| Timeout | Every remote call | Bound waiting and preserve latency budgets |
| Retry | Client of a transiently failing dependency | Recover from selected transient faults with bounded attempts |
| Circuit breaker | Around remote dependency calls | Stop repeated calls to an unhealthy dependency |
| Bulkhead | Per dependency / resource pool | Isolate concurrency and resource consumption |
| Fallback | Business workflow boundary | Return a safe alternate outcome without violating business rules |

### Recommended call-flow reasoning

- Authenticate and authorize before expensive business processing.
- Apply edge and tenant-aware rate limits.
- Apply an end-to-end deadline and per-dependency timeouts.
- Use bounded retries only for explicitly retryable operations.
- Ensure circuit-breaker and retry composition is intentional; verify whether the breaker measures individual attempts or the final logical call.
- Acquire dependency-specific bulkhead capacity before consuming downstream resources.
- Use fallback only when the business domain has defined a safe alternate behavior.

There is no universally correct order for every library integration. Validate actual decorator/filter ordering and exception classification in the selected implementation.

## 5. Failure Mode and Response Matrix

| Failure | Technical response | Business response / control |
|---|---|---|
| Risk service connection timeout | Stop waiting; bounded retry if policy allows; breaker records failure | Keep mandatory risk check pending; do not approve by default |
| Risk service returns 5xx | Retry only if classified transient and within deadline | Preserve transaction state and expose status reference |
| Circuit breaker OPEN | Fail fast without calling dependency | Return pending/retryable status or policy-defined unavailable outcome |
| Bulkhead exhausted | Reject quickly | Avoid unbounded queues; caller can retry according to contract |
| Rate limit exceeded | HTTP 429 and suitable `Retry-After` | Enforce tenant/client quota and fair-use policy |
| Account service unavailable | Bounded timeout and controlled failure | Do not assume funds/account status |
| Ledger posting response lost | Do not blindly submit a second posting | Query by idempotency/reference; reconcile uncertain outcome |
| Event broker unavailable | Persist event in transactional outbox | Retry publication asynchronously; do not lose committed event |
| Notification service unavailable | Queue/retry notification delivery | Do not reverse a completed payment solely because notification failed |
| Recovery after outage | Half-open probes / controlled traffic ramp-up | Monitor backlog, duplicates, and reconciliation |

## 6. Banking-Specific Correctness Controls

### Idempotency

- Require an idempotency key for payment initiation.
- Persist the key, request fingerprint, processing state, and final result.
- Return the existing result for a duplicate request with the same key and payload.
- Reject reuse of the same key with a materially different payload.
- Make downstream commands idempotent where supported.

### Unknown outcomes

A client timeout does not prove that a remote operation failed. The downstream service may have committed work while its response was lost. Represent uncertain outcomes explicitly, query by a durable transaction/reference ID, and reconcile before resubmitting.

### Pending and reconciliation

- Model payment states explicitly (for example: RECEIVED, VALIDATING, RISK_PENDING, POSTING, COMPLETED, REJECTED, FAILED, UNKNOWN).
- Persist state transitions and audit details.
- Use a reconciliation process for uncertain ledger or external-network outcomes.
- Define ownership, SLA, and escalation for long-running pending transactions.

### Asynchronous events

Use an outbox or another durable publication mechanism when a database commit and event publication must remain consistent. Consumers should be idempotent because event delivery may be repeated.

## 7. NFR Starter Matrix

These are discussion placeholders, not universal banking targets. Derive actual targets from product criticality, business volumes, regulatory obligations, architecture constraints, and measured capacity.

| NFR | Example target to validate | Design / measurement |
|---|---|---|
| Availability | 99.9% or 99.95% for a defined API tier | SLI: successful eligible requests / total eligible requests |
| API latency | p95 and p99 targets defined per endpoint | Measure end-to-end and dependency latency separately |
| Throughput | Peak TPS and burst profile established by workload model | Load test with realistic payloads and traffic mix |
| Error rate | Separate technical errors from business rejections | 5xx, timeout, 429, and business-decline rates |
| Recovery | RTO defined per service and dependency | Failure drills and recovery exercises |
| Data recovery | RPO defined by ledger and supporting data criticality | Backup/restore and replication tests |
| Durability | No acknowledged financial posting lost | Commit semantics, replication, reconciliation |
| Scalability | Horizontal scaling under load | CPU, memory, queue depth, concurrency, and saturation |
| Security | Authentication, authorization, encryption, audit | Threat model, access reviews, key rotation |
| Operability | Actionable alerts and runbooks | SLO burn-rate alerts, dashboards, incident exercises |

### Latency budget example

If a public API has a 2-second p95 target, do not allocate the full 2 seconds to one downstream call. Reserve budget for gateway, authentication, application work, data access, serialization, and network overhead. Define per-dependency deadlines that fit the overall budget.

A retry consumes additional latency. For example, two attempts each allowed 800 ms plus a 100 ms backoff already consume up to roughly 1.7 seconds before other processing and network overhead. Use a total deadline to prevent work continuing beyond the caller's useful time window.

## 8. Observability and SRE

### SLIs

- Availability / successful request ratio
- End-to-end latency (p50, p95, p99)
- Technical error rate
- Timeout rate by dependency
- Rate-limit rejection count
- Bulkhead rejection count
- Retry attempts and retry exhaustion
- Circuit-breaker state transitions
- Fallback invocation count
- Pending payment age and reconciliation backlog

### Example alerts

- SLO burn rate exceeds the team's alert threshold.
- p99 latency exceeds the agreed limit for a sustained window.
- Downstream timeout or 5xx rate increases sharply.
- Circuit breaker remains OPEN beyond the expected recovery window.
- Bulkhead rejections or rate-limit responses exceed baseline.
- Pending payments exceed age or volume thresholds.
- Outbox or reconciliation backlog grows continuously.

### Logging and tracing

Include correlation/trace IDs, payment reference (masked/tokenized where required), dependency name, attempt number, timeout category, breaker state, and outcome. Never log credentials, tokens, full card data, or sensitive personal data.

## 9. OpenShift on AWS / ROSA Deployment View

```mermaid
flowchart TB
    Internet[External Clients] --> WAF[WAF / Edge Controls]
    WAF --> Ingress[Configured AWS / OpenShift Ingress Path]
    Ingress --> Gateway[API Gateway]
    subgraph ROSA[OpenShift on AWS - ROSA]
      Gateway --> Pay[Payment Deployment]
      Pay --> Risk[Risk Deployment]
      Pay --> Account[Account Deployment]
      Pay --> Ledger[Ledger Deployment]
      Pay --> Obs[Telemetry Agents]
    end
    Pay --> DB[(Managed Database / Ledger Store)]
    Pay --> Broker[(Managed Event Broker)]
    Obs --> Monitor[Metrics / Logs / Traces Platform]
    Secrets[Secrets Manager / Vault / PKI] -. secrets and certificates .-> ROSA
```

This diagram is logical, not a prescriptive network topology. The actual ingress path depends on ROSA configuration, OpenShift Router exposure, AWS load balancer integration, WAF placement, gateway deployment model, and enterprise network controls. Do not assume that every environment requires both an AWS ALB and an additional gateway hop in the same path.

Deployment considerations:
- Configure readiness and liveness probes separately.
- Use HPA based on suitable resource and/or custom metrics; CPU alone may not represent queue or downstream saturation.
- Set pod resource requests/limits and graceful termination behavior.
- Use topology spread / anti-affinity where appropriate.
- Keep secrets and private keys out of images and Git.
- Use NetworkPolicy and least-privilege service accounts.
- Validate disruption budgets, autoscaling, node capacity, and dependency limits together.
- Avoid scaling callers so aggressively that they overwhelm a fixed-capacity downstream service.

## 10. Capacity and Bulkhead Sizing Discussion

A starting concurrency estimate can be reasoned about with Little's Law:

\[
L = \lambda W
\]

Where:
- \(L\) is average in-flight work,
- \(\lambda\) is arrival rate (requests per second),
- \(W\) is average time in the system (seconds).

This is a planning aid, not a safe limit by itself. Add headroom, account for burstiness and tail latency, and verify with load tests. A per-pod concurrency limit multiplied by replica count must remain within downstream capacity.

## 11. Architecture Decision Records (ADR) - Starter Set

| ADR | Decision to document | Questions |
|---|---|---|
| ADR-001 | Timeout and deadline policy | Which dependency budgets fit the API deadline? |
| ADR-002 | Retry policy | Which errors are retryable? What is the maximum attempt and retry budget? |
| ADR-003 | Circuit-breaker policy | What window, threshold, and half-open behavior fit traffic? |
| ADR-004 | Bulkhead isolation | Semaphore or thread pool? What is the per-instance limit? |
| ADR-005 | Rate-limit scope | Per client, tenant, user, IP, or operation? Local or distributed? |
| ADR-006 | Fallback semantics | Which business outcomes are safe when a dependency is unavailable? |
| ADR-007 | Idempotency and reconciliation | How are duplicate and unknown outcomes handled? |

## 12. Production Readiness Checklist

- [ ] Every remote call has connect, response, and/or overall deadline controls as appropriate.
- [ ] Retry rules classify transient vs permanent failures.
- [ ] Non-idempotent commands have idempotency protection before retry.
- [ ] Circuit-breaker and retry composition has been tested.
- [ ] Bulkheads and queues are bounded.
- [ ] Rate limits are defined at appropriate boundaries.
- [ ] Fallback behavior is approved by business/risk owners.
- [ ] Pending and unknown transaction outcomes are durable and reconcilable.
- [ ] SLIs, SLOs, dashboards, and actionable alerts exist.
- [ ] Logs and traces contain correlation identifiers without sensitive data.
- [ ] Failure injection and recovery drills have been completed.
- [ ] Capacity tests include dependency saturation and multi-replica behavior.
- [ ] Secrets, certificates, and key rotation are operationalized.
- [ ] Runbooks and on-call ownership are documented.

## 13. Solution Architect Interview Questions

1. Design resilience for a payment API that depends on Account, Risk, and Ledger services.
2. How do you calculate end-to-end latency budgets?
3. How do retries create cascading failures, and how do you control retry amplification?
4. How do circuit breakers and retries interact?
5. How do you size bulkheads across multiple pods?
6. How do you implement tenant-aware rate limiting across replicas?
7. What should happen when a mandatory fraud check is unavailable?
8. How do you handle an uncertain ledger posting outcome after a timeout?
9. How do you guarantee event publication after a database commit?
10. Which SLIs and SLOs would you define for payment initiation?
11. How do you test dependency failure and recovery?
12. How would you deploy, scale, secure, and observe this solution on ROSA?

## 14. How to Use This Capstone

1. Review Sections 01-06 and map each implementation to the architecture.
2. Explain the failure matrix and the safe business outcome for each failure.
3. Choose sample NFRs, then justify them with a workload model.
4. Draw the request sequence and deployment view.
5. Prepare an ADR for each major resilience decision.
6. Present the design as a Solution Architect review, including trade-offs and unresolved assumptions.

## License

MIT License. See [LICENSE](LICENSE).
