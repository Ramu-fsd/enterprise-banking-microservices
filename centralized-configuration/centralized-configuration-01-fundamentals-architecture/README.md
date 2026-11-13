# 01 — Centralized Configuration: Fundamentals and Architecture

Architect-level introduction to centralized configuration for Java/Spring Boot microservices, using banking and fintech examples.

## Learning objectives
- Explain why configuration is externalized from application binaries.
- Distinguish application configuration, secrets, feature flags, and deployment configuration.
- Understand Spring Cloud Config Server, Config Client, Git backend, profiles, and refresh.
- Design secure, highly available configuration delivery for OpenShift on AWS.

## Contents
- `diagrams/centralized-configuration-reference.md` — reference architecture.
- `docs/configuration-fundamentals.md` — concepts and principles.
- `docs/spring-cloud-config-architecture.md` — server, client, Git, profiles and startup.
- `docs/environment-and-precedence.md` — environment isolation and property precedence.
- `docs/banking-use-cases.md` — fintech examples and change control.
- `docs/interview-questions.md` — senior engineer / Solution Architect questions.
- `exercises/architecture-exercise.md` — design exercise.

## Technology baseline
Java 21, Spring Boot 3.x, Spring Cloud Config Server/Client, Git-backed configuration, OpenShift on AWS, and Vault or an approved enterprise secret manager.

This is a documentation-only section, not a runnable Spring Boot project.
