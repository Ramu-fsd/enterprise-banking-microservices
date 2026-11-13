# 03 — Git Backend and Configuration Repository Design

This section evolves Section 02's native filesystem Config Server into a Git-backed configuration service.

## Contents
- `config-server-git/` — Java 21 / Spring Boot Config Server configured with the Git backend.
- `config-repo/` — sample non-secret banking configuration repository.
- `docs/` — repository layout, labels/releases, resolution, change control, and security.
- `scripts/` — PowerShell initialization, startup, and smoke tests.
- `ci/` — illustrative GitHub Actions and basic validation script.

## Run locally (Windows PowerShell)

From the section root:

```powershell
.\scripts\initialize-config-repo.ps1
.\scripts\run-git-config-server.ps1
```

In another terminal:

```powershell
.\scripts\test-git-config-server.ps1
```

Config Server listens on port `8889`, separate from Section 02's port `8888`.

## Test endpoints
- `http://localhost:8889/account-service/default`
- `http://localhost:8889/account-service/dev`
- `http://localhost:8889/payment-service/prod`
- `http://localhost:8889/actuator/health`

## Prerequisites
Java 21, Maven 3.9+, Git for Windows, PowerShell.

## Production notes
The local `file:///` Git repository is for learning only. Production should use a protected remote Git host over TLS/SSH with a dedicated read-only identity. Do not store secrets in Git. Prefer immutable tags or commit hashes for deterministic promotion and rollback.

Maven has not been run in your Windows environment. Run the commands locally to validate compilation and startup. The CI workflow is illustrative and has not been run in your GitHub account.
