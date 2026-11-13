# Centralized Configuration — Reference Architecture

```mermaid
flowchart TB
  DEV["Developer / Platform team"] --> PR["Pull request + review"]
  PR --> CI["CI: YAML, schema, policy, secret scan"]
  CI --> GIT[("Git configuration repository")]
  GIT --> CS["Spring Cloud Config Server replicas"]
  subgraph OCP["OpenShift on AWS / ROSA"]
    A["Account Service pods"]
    P["Payment Service pods"]
    C["Customer Service pods"]
  end
  CS --> A
  CS --> P
  CS --> C
  V[("Vault / enterprise secret manager")]
  A -. "approved workload identity" .-> V
  P -. "approved workload identity" .-> V
  C -. "approved workload identity" .-> V
  OBS["Splunk / Prometheus / Grafana"]
  CS -.-> OBS
  A -.-> OBS
  P -.-> OBS
  C -.-> OBS
```

## Trust boundaries
- Git stores reviewed, versioned non-secret configuration.
- Config Server is the controlled delivery point for property sources.
- Services consume only their approved configuration.
- Vault stores credentials and sensitive material.
- OpenShift manages deployment topology and pod settings.
- Observability captures health and impact without exposing secrets.

## Design questions
- Is Config Server a critical startup dependency?
- What happens if Git or Config Server is unavailable?
- How are service identities authorized?
- How are environment boundaries enforced?
- How are changes canaried and rolled back?
- Which properties are safe to refresh?
