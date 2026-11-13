# 08 — Microservices Design Principles

A practical module for designing services that are cohesive, loosely coupled, independently deployable and aligned to business capabilities.

**Author:** Ramu Boya  
[GitHub](https://github.com/ramu-fsd) · [LinkedIn](https://www.linkedin.com/in/ramuboya)

## Learning outcomes

- Apply SOLID principles at service and code boundaries.
- Identify high cohesion and loose coupling.
- Discover service boundaries using business capabilities and bounded contexts.
- Design stable APIs and versioned event contracts.
- Understand service ownership and independent deployability.
- Recognize distributed monolith anti-patterns.

## Hands-on project

`banking-design-workshop` is a small Spring Boot application that keeps Account and Payment capabilities in separate packages with explicit application services and domain models. It is intentionally a modular monolith: first establish clear boundaries, then decide whether independent deployment is justified.

Port: `8088`

## Prerequisites

- JDK 21
- Maven 3.9+
- PowerShell / Windows Terminal

## Build and run

```powershell
cd banking-design-workshop
mvn clean verify
mvn spring-boot:run
```

Test:

```powershell
curl.exe http://localhost:8088/api/accounts/ACC-8001
curl.exe -X POST http://localhost:8088/api/payments -H "Content-Type: application/json" -d "{\"paymentId\":\"PAY-8001\",\"accountId\":\"ACC-8001\",\"amount\":2500.00}"
```

## Design exercise

1. Identify the Account and Payment business capabilities.
2. State which capability owns each piece of data.
3. List the API contract between the capabilities.
4. Decide which interactions need immediate responses and which can be events.
5. Define independent deployment requirements before extracting a service.
6. Document failure, security, observability and consistency requirements.

## Architecture

```mermaid
flowchart TB
    Client --> API[Banking API]
    API --> Account[Account capability]
    API --> Payment[Payment capability]
    Payment -->|Account query through interface| Account
    Account --> AccountData[(Account-owned data)]
    Payment --> PaymentData[(Payment-owned data)]
```

## Production note

This sample uses in-memory data and a local interface boundary. It demonstrates modular design, not a complete microservices deployment. A service extraction should introduce an explicit network contract, independent data ownership, deployment pipeline, observability and failure handling.

## License

MIT. See `LICENSE`.
