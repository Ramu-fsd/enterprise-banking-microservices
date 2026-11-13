# 12 — Production Banking Configuration Architecture

The capstone section that brings together the centralized configuration capabilities covered in Sections 01–11. It presents a production-oriented reference architecture, design decisions, security boundaries, operational workflows, NFRs, failure scenarios, and Solution Architect interview material.

> This is an architecture and design package, not a deployable production stack. Real production values, endpoints, credentials, certificates, policies, RTO/RPO, and capacity settings must be supplied and approved by the owning organization.

## Business context

A bank operates Account, Payment, Customer, and Transaction services on OpenShift on AWS. These services need consistent non-secret configuration, secure secret retrieval, controlled change propagation, and resilient operations across environments.

## Capstone architecture

```mermaid
flowchart TB
  subgraph Change["Configuration change control"]
    DEV[Developer / Platform Engineer] --> PR[Git Pull Request]
    PR --> REVIEW[Peer Review + Security Approval]
    REVIEW --> PIPE[CI Validation + Policy Checks]
    PIPE --> GIT[(Protected Git Configuration Repository)]
  end

  subgraph Control["Configuration control plane — private network"]
    LB[Internal Load Balancer] --> CS1[Config Server Replica A]
    LB --> CS2[Config Server Replica B]
    CS1 --> GIT
    CS2 --> GIT
    CS1 --> BUS[(RabbitMQ / Spring Cloud Bus)]
    CS2 --> BUS
    V[Vault HA Cluster] 
  end

  subgraph Runtime["OpenShift on AWS — application workloads"]
    ACC[Account Service Pods]
    PAY[Payment Service Pods]
    CUS[Customer Service Pods]
    ACC --> LB
    PAY --> LB
    CUS --> LB
    ACC --> V
    PAY --> V
    CUS --> V
    ACC --- BUS
    PAY --- BUS
    CUS --- BUS
  end

  subgraph Ops["Operations and governance"]
    PROM[Prometheus] --> GRAF[Grafana]
    LOG[Centralized Logs / Splunk]
    ALERT[Alerting + Incident Management]
  end
  CS1 --> PROM
  CS2 --> PROM
  ACC --> PROM
  PAY --> PROM
  CUS --> PROM
  ACC --> LOG
  PAY --> LOG
  CS1 --> LOG
  PROM --> ALERT
```

## Core design principles

1. **Separate configuration from secrets.** Git-backed Config Server stores non-secret settings. Vault stores credentials, certificates, tokens, and other secrets.
2. **Treat configuration changes as releases.** Use pull requests, validation, approvals, immutable commit references, rollout plans, and rollback.
3. **Keep the control plane private.** Config Server, Vault, and the message broker are not public application endpoints.
4. **Use workload identity.** Prefer platform identity or short-lived credentials over shared long-lived passwords.
5. **Design for partial failure.** Define behavior when Git, Config Server, Vault, or RabbitMQ is unavailable.
6. **Observe the full lifecycle.** Measure configuration fetch, refresh propagation, secret lease renewal, and application impact.
7. **Make environment differences explicit.** Use clear profiles/labels and avoid hidden or undocumented overrides.

## Folder contents

```text
12-production-banking-configuration-architecture/
├── README.md
├── architecture/
│   ├── end-to-end-hld.md
│   ├── configuration-change-sequence.md
│   └── network-and-trust-boundaries.md
├── design/
│   ├── configuration-repository-strategy.md
│   ├── secrets-and-vault-design.md
│   ├── refresh-and-release-strategy.md
│   ├── high-availability-and-dr.md
│   └── observability-and-operations.md
├── nfr/
│   └── banking-nfrs-and-capacity.md
├── examples/
│   ├── account-service-dev.yml
│   ├── payment-service-prod.yml
│   └── config-validation-checklist.md
├── runbooks/
│   ├── config-server-outage.md
│   ├── bad-configuration-rollback.md
│   └── vault-credential-rotation.md
└── interview/
    ├── solution-architect-discussion-points.md
    └── scenario-based-questions.md
```

## How to use this capstone
- Read `architecture/end-to-end-hld.md` first.
- Review trust boundaries and sequence diagrams.
- Use `nfr/banking-nfrs-and-capacity.md` to drive architecture discussions.
- Use the runbooks to explain production ownership and incident response.
- Use the interview folder to practice trade-offs rather than memorizing definitions.

## Scope and implementation boundary
The examples are illustrative. They do not provide real banking credentials, live cloud resources, complete Terraform, production certificates, a fully configured Vault cluster, or a deployable OpenShift release. Adapt them to the enterprise's approved platform standards.
