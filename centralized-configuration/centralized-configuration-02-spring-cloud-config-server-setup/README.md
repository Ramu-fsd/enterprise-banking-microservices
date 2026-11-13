# 02 — Spring Cloud Config Server Setup

Runnable local lab for creating a Spring Cloud Config Server using Java 21, Spring Boot 3.4.x, and Spring Cloud 2024.0.x.

## What this section builds

- A standalone Spring Cloud Config Server on port `8888`.
- A filesystem-backed `native` profile for a simple, self-contained first lab.
- Sample configuration for `demo-client` with default and `dev` profiles.
- Health endpoint and PowerShell test scripts.

**Why native backend first?** This section isolates Config Server setup and the Config Server HTTP API. Section 03 will introduce a Git-backed repository, branch/label strategy, and repository design. Do not treat the local native backend as the recommended production backend.

## Prerequisites

- JDK 21 (`java -version`)
- Maven 3.9+ (`mvn -version`)
- PowerShell 5.1 or PowerShell 7
- Git (optional for this native-backend lab)

## Project structure

```text
02-spring-cloud-config-server-setup/
├── README.md
├── config-server/
│   ├── pom.xml
│   ├── src/main/java/com/ram/configserver/ConfigServerApplication.java
│   ├── src/main/resources/application.yml
│   └── config-repo/
│       ├── demo-client.yml
│       └── demo-client-dev.yml
├── scripts/
│   ├── run-config-server.ps1
│   └── test-config-server.ps1
└── docs/
    ├── config-server-api.md
    └── production-readiness.md
```

## Run on Windows

Open PowerShell:

```powershell
cd D:\MY-DEVELOPMENT\07-microservices\enterprise-banking-microservices\centralized-configuration\02-spring-cloud-config-server-setup\config-server
mvn clean package
mvn spring-boot:run
```

Or use the script from the section root:

```powershell
cd D:\MY-DEVELOPMENT\07-microservices\enterprise-banking-microservices\centralized-configuration\02-spring-cloud-config-server-setup
.\scripts\run-config-server.ps1
```

## Verify

In another PowerShell window:

```powershell
cd D:\MY-DEVELOPMENT\07-microservices\enterprise-banking-microservices\centralized-configuration\02-spring-cloud-config-server-setup
.\scripts\test-config-server.ps1
```

Or browse:
- `http://localhost:8888/demo-client/default`
- `http://localhost:8888/demo-client/dev`
- `http://localhost:8888/actuator/health`

Expected result: JSON containing `name`, `profiles`, `label`, and `propertySources`. The `dev` response should override the default message and show the dev-specific value.

## Important notes

- The native backend reads the `config-repo` directory on the local filesystem. The configured path is relative to the `config-server` working directory.
- Run Maven commands from the `config-server` directory so the relative search path resolves as expected.
- The Config Server endpoint is unauthenticated in this local learning lab. Never expose it publicly.
- No secrets are included in the sample configuration.
- Maven compilation has not been run in your Windows environment. Use the commands above to validate locally.
