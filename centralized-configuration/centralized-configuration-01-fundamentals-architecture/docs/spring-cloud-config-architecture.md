# Spring Cloud Config Architecture

## Components
- **Config Server:** Spring Boot service exposing configuration over HTTP; commonly reads from Git.
- **Config Client:** Spring Boot application importing remote property sources during startup.
- **Git repository:** Versioned, reviewed non-secret configuration.
- **Secret manager:** Vault or enterprise-approved store for credentials and private material.

## Example repository layout
```text
banking-config-repo/
├── application.yml
├── application-prod.yml
├── account-service.yml
├── account-service-prod.yml
├── payment-service.yml
├── payment-service-prod.yml
└── customer-service.yml
```

A client identifies itself by application name, active profile, and label (often a branch, tag, or commit reference). Config Server resolves matching property sources. Exact merging and precedence depend on file naming, profiles, and Spring Cloud versions.

## Startup flow
1. Deployment injects Config Server address and client identity.
2. Config Client contacts Config Server.
3. Config Server reads the requested application/profile/label from Git.
4. Client receives property sources.
5. Spring Boot applies the resolved sources according to its precedence rules.
6. Application validates critical settings and starts.

Decide explicitly whether startup must fail when remote configuration is unavailable or whether a safe last-known-good/local configuration is acceptable.

## Availability
- Run multiple Config Server replicas behind an internal endpoint.
- Add health probes and resource limits.
- Keep Git access centralized through Config Server.
- Define cache freshness and last-known-good behavior.
- Test startup during Config Server, Git, and DNS failures.
- Avoid synchronized refresh storms across all services.

## Dynamic refresh
Some values may be refreshed safely, such as log levels or selected feature toggles. Other values—server ports, datasource topology, TLS listeners, or one-time initialized pools—often require restart or a controlled lifecycle change.

Protect refresh endpoints with authentication, authorization, audit, staged rollout, and rollback.
