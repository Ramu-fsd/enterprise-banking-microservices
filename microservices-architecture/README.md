# Enterprise Banking Microservices Architecture

A Solution Architect learning and reference portfolio covering enterprise microservices architecture through a banking and fintech lens.

This repository contains 19 structured architecture modules, review checklists, reference designs, interview questions, and practical exercises. The examples use Java 21, Spring Boot, Kafka, Redis, relational and NoSQL databases, AWS, and OpenShift on AWS (ROSA/OCP).

> **Purpose:** demonstrate architecture reasoning, trade-offs, security, resilience, scalability, delivery, and operational thinking—not just a list of technologies.

## Architecture at a glance

```mermaid
flowchart TB
    U[Customer / Operations User] --> UI[React Web Application]
    UI --> EDGE[WAF / API Edge]
    EDGE --> GW[ALB / API Gateway]
    GW --> IDP[Enterprise IdP<br/>OAuth2 / OIDC]
    GW --> OCP[OpenShift on AWS]
    subgraph SERVICES[Banking Microservices]
      C[Customer Service]
      A[Account Service]
      P[Payment Service]
      R[Risk / Limits Service]
      L[Ledger Service]
      N[Notification Service]
      Q[Reporting / Read Model]
    end
    OCP --> C
    OCP --> A
    OCP --> P
    OCP --> R
    OCP --> L
    OCP --> N
    OCP --> Q
    P <--> K[(Kafka)]
    R <--> K
    L <--> K
    N <--> K
    Q <--> K
    C --> DB1[(Customer DB)]
    A --> DB2[(Account DB)]
    P --> DB3[(Payment DB)]
    L --> DB4[(Ledger DB)]
    Q --> DWH[(Analytics Platform)]
    P --> REDIS[(Redis Cache)]
    SEC[Vault / Internal PKI / mTLS] -.-> SERVICES
    OBS[OpenTelemetry / Splunk / Metrics & Traces] -.-> SERVICES
```

See the editable source diagrams in [`diagrams/`](diagrams/).

## Repository roadmap

| # | Module | Main focus |
|---:|---|---|
| 01 | [Microservices Architecture Fundamentals](01-microservices-architecture-fundamentals/README.md) | Principles, trade-offs, modular monolith vs microservices |
| 02 | [Domain-Driven Design](02-domain-driven-design/README.md) | Bounded contexts, aggregates, ubiquitous language |
| 03 | [Service Decomposition Patterns](03-service-decomposition-patterns/README.md) | Business capability and service boundaries |
| 04 | [Database per Service and Data Management](04-database-per-service-and-data-management/README.md) | Data ownership, consistency, outbox and CDC |
| 05 | [Inter-Service Communication](05-inter-service-communication/README.md) | REST, gRPC, messaging and contracts |
| 06 | [Event-Driven Architecture](06-event-driven-architecture/README.md) | Events, delivery semantics, ordering and replay |
| 07 | [API Gateway and Edge Patterns](07-api-gateway-and-edge-patterns/README.md) | Gateway, BFF, WAF, routing and edge security |
| 08 | [Distributed Transactions and Saga](08-distributed-transactions-and-saga/README.md) | Orchestration, choreography and compensation |
| 09 | [Event Sourcing and CQRS](09-event-sourcing-and-cqrs/README.md) | Event stores, projections and read models |
| 10 | [Service Discovery and Load Balancing](10-service-discovery-and-load-balancing/README.md) | DNS, Kubernetes services and traffic distribution |
| 11 | [Resilience and Fault Tolerance](11-resilience-and-fault-tolerance/README.md) | Timeouts, retries, circuit breakers and bulkheads |
| 12 | [Distributed Caching and Consistency](12-distributed-caching-and-consistency/README.md) | Redis, cache patterns and consistency |
| 13 | [Security in Microservices](13-security-in-microservices/README.md) | OAuth2, OIDC, JWT, mTLS, PKI and Vault |
| 14 | [Observability and Distributed Tracing](14-observability-and-distributed-tracing/README.md) | OpenTelemetry, logs, metrics, traces and SLOs |
| 15 | [Scalability and Performance Engineering](15-scalability-and-performance-engineering/README.md) | TPS, latency, HPA, JVM and capacity planning |
| 16 | [Multi-Region and Disaster Recovery](16-multi-region-and-disaster-recovery/README.md) | RTO/RPO, replication, failover and reconciliation |
| 17 | [Microservices Deployment Strategies](17-microservices-deployment-strategies/README.md) | Jenkins, GitOps, rolling, blue-green and canary |
| 18 | [Microservices Architecture Anti-Patterns](18-microservices-architecture-anti-patterns/README.md) | Distributed monolith, coupling and modernization |
| 19 | [Enterprise Banking Reference Architecture](19-enterprise-banking-reference-architecture/README.md) | End-to-end banking architecture capstone |

Each module includes a `README.md` and a focused architecture or production-readiness checklist.

## Technology landscape

| Area | Technologies and concepts |
|---|---|
| Backend | Java 21, Spring Boot, Spring Security |
| Architecture | Microservices, DDD, Saga, CQRS, Event Sourcing |
| Messaging | Apache Kafka, schema evolution, outbox/inbox |
| Data | PostgreSQL, Oracle RDS, DynamoDB, Redis, Snowflake |
| Cloud / runtime | AWS, OpenShift on AWS (ROSA/OCP), Kubernetes |
| Edge / frontend | React, S3, CloudFront, WAF, ALB, API Gateway |
| Security | OAuth 2.0, OIDC, JWT, PingFederate, mTLS, internal PKI, Vault |
| Delivery | Bitbucket, Jenkins, Docker, Helm, Kustomize, Argo CD |
| Observability | OpenTelemetry, Splunk, Prometheus, Grafana |
| Engineering | NFRs, SLIs/SLOs, ADRs, threat modeling, DR, capacity planning |

The technology list describes the portfolio's reference context. It does not imply that every component must be used in every solution.

## Architecture diagrams

Editable Mermaid source files:

1. [`enterprise-banking-hld.mmd`](diagrams/enterprise-banking-hld.mmd) — end-to-end logical high-level design.
2. [`payment-processing-sequence.mmd`](diagrams/payment-processing-sequence.mmd) — payment request, risk decision, outbox, Kafka and ledger flow.
3. [`security-and-trust-boundaries.mmd`](diagrams/security-and-trust-boundaries.mmd) — browser identity, API edge, mTLS, PKI and Vault.
4. [`ci-cd-and-openshift-deployment.mmd`](diagrams/ci-cd-and-openshift-deployment.mmd) — Bitbucket, Jenkins, image registry, GitOps and OCP.
5. [`multi-region-disaster-recovery.mmd`](diagrams/multi-region-disaster-recovery.mmd) — primary/DR region, replication, fencing and traffic failover.

GitHub can render Mermaid diagrams in Markdown files. The `.mmd` files can also be edited in Mermaid-compatible tools.

## How to use this portfolio

1. Start with Sections 01–03 to understand domain and service boundaries.
2. Study Sections 04–09 for data, communication, events, distributed workflows and read models.
3. Review Sections 10–14 for runtime, resilience, security and observability.
4. Use Sections 15–17 to reason about scale, DR and production delivery.
5. Use Section 18 to challenge designs and identify hidden coupling.
6. Present Section 19 as the capstone architecture in a design review or interview.
7. Complete the exercises and adapt the checklists to a sample banking use case.

## Architecture review approach

For each proposed design, be prepared to explain:

- Business capabilities, actors, critical journeys and constraints.
- Service boundaries, ownership and deployment independence.
- Data source of truth, consistency and transaction semantics.
- Synchronous versus asynchronous communication choices.
- Security boundaries, identity, authorization and secrets lifecycle.
- Availability, latency, throughput, capacity and failure behavior.
- Observability, operational ownership and incident response.
- RTO/RPO, backup, failover, reconciliation and cost.
- Alternatives considered, trade-offs, risks and ADRs.

## Important design principles

- Keep the ledger as the authoritative financial record.
- Make payment commands and event consumers idempotent.
- Do not treat an HTTP success as proof of final settlement.
- Avoid direct cross-service writes to another service's database.
- Use retries with deadlines, backoff, jitter and bounded retry budgets.
- Design APIs and events for backward-compatible evolution.
- Enforce authorization in the service that owns the resource.
- Treat telemetry, secrets and certificates as production infrastructure.
- Validate capacity and recovery targets through tests, not assumptions.
- Prefer the simplest architecture that meets the business and operational requirements.

## Suggested next evolution

After completing the architecture modules, build a working reference application:

- Java 21 + Spring Boot services.
- Payment API with idempotency.
- PostgreSQL persistence and transactional outbox.
- Kafka event publication and idempotent consumer.
- Ledger posting and reconciliation workflow.
- Spring Security resource-server configuration.
- Docker Compose for local development.
- OpenShift deployment manifests and CI/CD pipeline.
- OpenTelemetry instrumentation and operational dashboards.

Keep this implementation separate from the architecture notes so the portfolio demonstrates both design reasoning and working engineering.
