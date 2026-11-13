# Solution Architect Discussion Points

## How to explain the architecture
"I separate non-secret configuration from secrets. Non-secret settings are version-controlled in a protected Git repository and served by highly available Spring Cloud Config Server replicas. Spring Boot services load configuration using Config Client at startup. Secrets are retrieved from Vault using workload identity and least-privilege policies. Controlled refresh events are distributed through Spring Cloud Bus where required. The platform runs privately on OpenShift, with health, metrics, logs, audit, and recovery processes."

## Trade-offs to discuss
- Required versus optional Config Data import.
- Fail-fast startup versus last-known-good configuration.
- Git labels/commits versus mutable branch heads.
- Global versus targeted refresh.
- Static KV secrets versus dynamic credentials.
- RabbitMQ event fan-out versus controlled rolling restart.
- Centralized consistency versus runtime dependency.
- Vault HA/DR complexity versus security requirements.

## Leadership and governance
- Define ownership for configuration domains.
- Establish code owners and risk approvals for sensitive business settings.
- Define SLOs, RTO/RPO, incident roles, and release gates.
- Ensure operational runbooks and rollback rehearsals exist.
- Track adoption and configuration drift across teams.
