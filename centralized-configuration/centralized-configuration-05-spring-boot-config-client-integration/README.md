# 05 — Spring Boot Config Client Integration

A self-contained Java 21 / Spring Boot lab showing how a Spring Boot service loads externalized configuration from a Spring Cloud Config Server.

## What you will learn
- Configure a Spring Cloud Config Client with `spring.config.import`.
- Resolve remote configuration by application name and active profile.
- Bind remote properties with `@ConfigurationProperties`.
- Inject a scalar property with `@Value`.
- Verify the effective configuration through a business endpoint.
- Understand startup failure, optional imports, and safe exposure of Actuator endpoints.

## Architecture

```mermaid
flowchart LR
    C[Config Git repository] --> S[Config Server :8890]
    S -->|account-service / dev| A[Account Service :8091]
    U[HTTP client] -->|GET /api/accounts/config| A
```

## Prerequisites
- JDK 21
- Maven 3.9+
- Git
- PowerShell (Windows)

Both applications use Spring Boot 3.4.4 and Spring Cloud 2024.0.1.

## Folder layout

```text
05-spring-boot-config-client-integration/
├── README.md
├── config-repo/
│   ├── account-service.yml
│   ├── account-service-dev.yml
│   └── application.yml
├── config-server/
│   ├── pom.xml
│   └── src/main/...
├── account-service-client/
│   ├── pom.xml
│   └── src/main/...
├── scripts/
│   ├── initialize-config-repo.ps1
│   ├── run-config-server.ps1
│   ├── run-account-service.ps1
│   └── test-client.ps1
└── docs/
    ├── config-client-startup.md
    ├── typed-configuration.md
    └── troubleshooting-and-security.md
```

## Run on Windows

Open PowerShell in this section folder.

**Terminal 1 — initialize the local configuration Git repository and start Config Server:**

```powershell
.\scripts\run-config-server.ps1
```

**Terminal 2 — start the Account Service client:**

```powershell
.\scripts\run-account-service.ps1
```

**Terminal 3 — test:**

```powershell
.\scripts\test-client.ps1
```

Expected endpoint:

`http://localhost:8091/api/accounts/config`

Expected values include service name `account-service`, profile `dev`, transfer limit `250000`, and default page size `25`.

You can also inspect the Config Server response:

`http://localhost:8890/account-service/dev`

## Configuration resolution

The client sends its application name (`account-service`) and active profile (`dev`) to Config Server. The server combines shared `application.yml`, service-specific `account-service.yml`, and profile-specific `account-service-dev.yml` property sources. The endpoint response is a learning view of selected application settings, not a general-purpose configuration dump.

## Important behavior
- `spring.config.import=configserver:http://localhost:8890` is mandatory in this lab. If Config Server is unavailable, startup fails.
- To make the import optional, use `optional:configserver:http://localhost:8890`. Optional import improves startup availability but can allow a service to start with missing or stale configuration. Decide deliberately.
- Do not place passwords, tokens, private keys, or production credentials in this repository.
- This local Git repository and HTTP Config Server are for learning only. Production should use protected Git, authenticated TLS endpoints, controlled identities, audited changes, and a secrets manager such as Vault.
- Do not expose `/actuator/env` or `/actuator/configprops` publicly.

## Build

From each application folder:

```powershell
mvn clean package
```

This package was generated as source; Maven execution has not been performed in your local Windows environment. Run the build commands above to validate it locally.
