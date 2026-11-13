# 08 — Security and Access Control

A hands-on learning section for securing Spring Cloud Config Server, Spring Boot Config Clients, Vault access, and operational endpoints in a banking environment.

## Learning objectives
- Protect Config Server with HTTP Basic authentication in a local demonstration.
- Configure a Config Client to authenticate when fetching remote configuration.
- Understand TLS, mTLS, service identity, and truststores at architecture level.
- Apply least-privilege access and avoid exposing sensitive Actuator endpoints.
- Define a practical security baseline for a banking configuration platform.

## Architecture

```mermaid
flowchart LR
  CI[Approved CI/CD identity] -->|HTTPS + authenticated request| CS[Config Server]
  APP[Banking microservice] -->|HTTPS + client identity| CS
  APP -->|Workload identity + TLS| V[Vault]
  CS --> G[Protected Git repository]
  SEC[Security / PKI] -->|Certificates and trust chain| CS
  SEC --> APP
```

## Prerequisites
- Java 21, Maven 3.9+, PowerShell
- Docker Desktop (optional, for local Vault from Section 07)
- Familiarity with Sections 02, 03, 05, and 07

This section is a focused security lab with a Config Server and Config Client. It uses local Basic authentication to make the request flow easy to inspect. Do not use the demo credentials or HTTP transport in production.

## Run

1. Start the Config Server:
   ```powershell
   .\scripts\run-config-server.ps1
   ```
2. Start the client in another terminal:
   ```powershell
   .\scripts\run-client.ps1
   ```
3. Test the protected endpoint:
   ```powershell
   .\scripts\test-security.ps1
   ```

Config Server runs on `8892`; the client runs on `8095`.

## Security behavior demonstrated
- Config Server requires HTTP Basic credentials.
- The Config Client supplies credentials through environment variables.
- The Config Server's `/actuator` exposure is limited to health and info.
- The client exposes only health and info.
- The example endpoint returns non-secret configuration values only.

## Production banking controls
- Enforce TLS end-to-end. Use mTLS where workload identity and client certificate authentication are required.
- Store passwords and private keys in Vault or an enterprise secrets manager, never in source control or plain-text deployment manifests.
- Prefer workload identity, OAuth2 client credentials, or platform-native identity over long-lived shared Basic credentials.
- Apply per-application and per-environment least-privilege policies.
- Restrict Config Server network access to approved workloads and CI/CD.
- Protect Git with branch restrictions, mandatory review, signed commits where required, and audit history.
- Keep Actuator endpoints private; expose only carefully selected health/readiness information.
- Redact secrets from logs, traces, metrics, error responses, and support bundles.
- Rotate credentials and certificates with overlap, monitoring, and rollback plans.

## Build
```powershell
cd .\config-server
mvn clean package
cd ..\config-client
mvn clean package
```

Maven has not been executed in your Windows environment. Review the production checklist before adapting the demo to a real system.
