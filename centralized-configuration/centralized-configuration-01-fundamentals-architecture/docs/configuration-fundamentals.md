# Configuration Fundamentals

Centralized configuration externalizes application settings from binaries and provides controlled, versioned configuration to services and environments.

## Why use it?
- Avoid rebuilding an artifact for environment-specific changes.
- Keep service configuration consistent and reviewable.
- Reuse safe defaults while allowing service/environment overrides.
- Maintain change history and rollback through Git.

## Configuration categories

| Category | Examples | Recommended owner |
|---|---|---|
| Application behavior | Retry count, page size, timeout | Config repository |
| Environment-specific | Partner URL, pool sizing | Config repository / platform |
| Deployment/runtime | Replicas, CPU, memory, probes | Kubernetes/OpenShift |
| Secrets | Passwords, private keys, client secrets | Vault / secret manager |
| Feature management | Kill switch, gradual rollout | Governed feature-management process |
| Business reference data | Fee tables, product codes | Domain data/reference-data service |

## Core principles
1. Build once and promote the same artifact through environments.
2. Never store plaintext secrets in Git.
3. Apply least-privilege access by service and environment.
4. Validate configuration before activation.
5. Version every change and retain a known-good revision.
6. Define an owner and operational impact for every critical property.
7. Do not dynamically refresh every property by default.

A database hostname may be ordinary configuration; its password is a secret. Spring Cloud Config can deliver non-secret properties while Vault supplies credentials. OpenShift owns pod topology and resource settings.
