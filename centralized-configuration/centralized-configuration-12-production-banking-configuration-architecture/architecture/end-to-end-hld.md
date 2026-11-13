# End-to-End HLD — Banking Centralized Configuration Platform

## 1. Context

A bank runs Account, Payment, Customer, and Transaction microservices on OpenShift on AWS. Services are deployed independently across development, test, UAT, and production. The platform needs centrally governed non-secret configuration and secure secret distribution.

## 2. Logical architecture

```mermaid
flowchart TB
  subgraph SDLC["Software delivery and governance"]
    ENG[Engineering Team] --> PR[Pull Request]
    PR --> APPROVAL[Code Owners + Security Approval]
    APPROVAL --> CI[CI: YAML / Schema / Policy / Compatibility Tests]
    CI --> REPO[(Protected Git Repository)]
  end

  subgraph CP["Private configuration control plane"]
    ILB[Internal ALB / Internal Ingress]
    ILB --> CS[Config Server replicas]
    CS --> REPO
    CS -->|refresh event| MQ[(RabbitMQ)]
    VAULT[Vault HA]
  end

  subgraph OCP["OpenShift on AWS"]
    AS[Account Service]
    PS[Payment Service]
    CU[Customer Service]
    TS[Transaction Service]
    AS --> ILB
    PS --> ILB
    CU --> ILB
    TS --> ILB
    AS --> VAULT
    PS --> VAULT
    CU --> VAULT
    TS --> VAULT
    AS --- MQ
    PS --- MQ
    CU --- MQ
    TS --- MQ
  end

  subgraph OBS["Observability"]
    MET[Micrometer Metrics] --> PROM[Prometheus]
    PROM --> GRAF[Grafana]
    LOG[Application and Audit Logs] --> SPLUNK[Splunk]
    PROM --> ONCALL[Alerting / On-call]
    SPLUNK --> ONCALL
  end
  CS --> MET
  AS --> MET
  PS --> MET
  CS --> LOG
  AS --> LOG
  PS --> LOG
```

## 3. Main components and responsibilities

| Component | Responsibility | Data classification |
|---|---|---|
| Protected Git repository | Versioned non-secret application configuration | Internal configuration |
| Config Server | Serves configuration by application/profile/label | Non-secret configuration |
| Config Client | Loads remote configuration during bootstrap/startup | Runtime configuration |
| Spring Cloud Bus + RabbitMQ | Distributes refresh events | Operational events |
| Vault | Stores secrets and can issue dynamic credentials | Restricted secrets |
| OpenShift | Runs and isolates application workloads | Platform boundary |
| Internal load balancer | Routes internal configuration requests to healthy Config Server replicas | Network control |
| Prometheus/Grafana | Metrics and dashboards | Operational telemetry |
| Splunk | Centralized logs and audit correlation | Operational/security logs |

## 4. Runtime configuration flow

1. A service pod starts and identifies itself by application name and active profile.
2. The Config Client calls the internal Config Server endpoint.
3. Config Server reads the approved configuration from the selected Git branch/label and returns property sources.
4. Spring Boot resolves property precedence and binds values into application beans.
5. The service authenticates to Vault using an approved workload identity and reads only the secrets allowed by its policy.
6. The service starts readiness only after mandatory initialization has completed.
7. Metrics and logs record configuration fetch status and version metadata without recording secret values.

## 5. Availability behavior

- Config Server is horizontally scaled behind an internal load balancer.
- Config Server replicas use a shared protected Git source.
- Vault is deployed using an approved HA storage and seal/unseal design.
- RabbitMQ is deployed with the organization's supported HA topology.
- Existing application instances should normally continue with already-loaded configuration during a short Config Server outage. New instance startup behavior depends on required/optional import policy and any approved last-known-good strategy.
- Define which properties may tolerate stale values and which require immediate controlled change.

## 6. Deployment topology

Use separate namespaces/projects and identities per environment. Keep the configuration control plane private. Application workloads reach Config Server and Vault through internal service endpoints and explicit network policy. Public ingress exposes business APIs only, not Config Server, Vault, or broker management endpoints.

## 7. Key trade-offs

- **Centralized consistency vs dependency:** central configuration reduces drift but adds a runtime dependency at startup/refresh.
- **Fail-fast vs availability:** mandatory config prevents unsafe defaults but can block new pods during control-plane outage.
- **Fast refresh vs change safety:** broadcast refresh reduces propagation time but increases blast radius.
- **Dynamic secrets vs operational complexity:** short-lived credentials reduce static-secret exposure but require lease renewal and connection-pool lifecycle handling.
