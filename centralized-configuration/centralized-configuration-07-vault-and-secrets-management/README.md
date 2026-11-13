# 07 — Vault and Secrets Management

A practical learning lab for integrating Spring Boot applications with HashiCorp Vault using the Spring Cloud Vault Config integration. The examples use a local Vault development server for learning only.

## Learning objectives
- Explain why secrets should not be stored in Git-backed Config Server repositories.
- Understand Vault KV v2 paths and Spring application context mapping.
- Load database-style secrets into a Spring Boot service from Vault.
- Understand static KV secrets versus dynamic secrets and lease lifecycle.
- Design secret rotation, least privilege, audit, and production hardening.

## Architecture

```mermaid
flowchart LR
  A[Spring Boot Account Service] -->|TLS + AppRole / workload identity| V[Vault]
  V -->|KV v2 secrets| A
  G[Git Config Repository] --> C[Spring Cloud Config Server]
  C --> A
  A --> DB[(Banking Database)]
  O[Operations / CI] -->|Approved rotation workflow| V
```

Config Server provides non-secret application configuration. Vault provides secrets. This separation is intentional.

## Prerequisites
- JDK 21, Maven 3.9+
- Docker Desktop with Docker Compose
- PowerShell

Spring Boot 3.4.4 and Spring Cloud 2024.0.1 are used.

## Start Vault in development mode

```powershell
docker compose up -d
```

The development server listens on `http://localhost:8200`. It uses the fixed root token `root` and in-memory storage. **Never use development mode or this token in production.**

Initialize the sample secret:

```powershell
.\scripts\write-demo-secret.ps1
```

## Run the Account Service

In the same PowerShell session:

```powershell
$env:VAULT_TOKEN = "root"
.\scripts\run-account-service.ps1
```

Call:

`http://localhost:8094/api/accounts/secret-status`

The endpoint returns only whether selected properties were loaded and a non-sensitive JDBC URL. It never returns the username or password.

## Change the sample secret

Edit the values in `scripts/write-demo-secret.ps1`, rerun it, then restart the client. KV v2 is versioned, but this basic Config Data integration does not automatically update an already-created bean. Dynamic refresh and lease-based secret renewal require an explicit refresh/renewal design.

## KV v2 path mapping
The sample client uses:
- Vault mount: `secret` (KV v2)
- Context: `account-service`
- Profile: `dev`
- Effective secret path: `secret/data/account-service/dev`

The `spring.config.import` entry uses the Spring Cloud Vault Config Data integration. The exact path conventions should be checked against the Spring Cloud Vault version used by your application.

## Production checklist
- Use TLS and an authenticated workload identity such as Kubernetes auth or AppRole with tightly scoped policies.
- Never use a root token in applications.
- Do not commit tokens, passwords, certificates, or private keys.
- Use short-lived tokens, least privilege, audit devices, and monitored access.
- Prefer dynamic database credentials where supported; define lease renewal and revocation behavior.
- Plan Vault HA, unseal/KMS integration, backup, restore, and disaster recovery.
- Rotate credentials with an overlap strategy so applications can reload before old credentials are revoked.
- Keep secret values out of logs, exception messages, Actuator endpoints, and diagnostic dumps.

## Build
```powershell
cd .\vault-account-service
mvn clean package
```

This is a source package. Maven and Docker have not been executed in your Windows environment.
