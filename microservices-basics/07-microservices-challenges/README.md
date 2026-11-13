# 07 — Microservices Challenges

A practical learning module covering the operational and architectural problems that appear after splitting a system into independently deployed services.

**Author:** Ramu Boya  
[GitHub](https://github.com/ramu-fsd) · [LinkedIn](https://www.linkedin.com/in/ramuboya)

## What you will learn

- Network latency, timeouts and partial failures
- Cascading failures and dependency management
- Data consistency and distributed transactions
- Duplicate messages and idempotency
- Observability across service boundaries
- Service ownership, deployment and testing complexity

## Hands-on project

`payment-api` (8086) calls `risk-service` (8087) synchronously. The risk service can simulate normal, slow and unavailable responses. The payment API applies a bounded timeout and maps downstream failures to a controlled response.

## Prerequisites

- JDK 21
- Maven 3.9+
- PowerShell / Windows Terminal

## Build

```powershell
cd risk-service
mvn clean verify

cd ..\payment-api
mvn clean verify
```

## Run

Terminal 1:

```powershell
cd risk-service
mvn spring-boot:run
```

Terminal 2:

```powershell
cd payment-api
mvn spring-boot:run
```

## Test scenarios

Normal risk response:

```powershell
curl.exe http://localhost:8087/api/risk/assess/CUST-7001
curl.exe http://localhost:8086/api/payments/PAY-7001/decision
```

Simulate a slow dependency (waits 5 seconds):

```powershell
curl.exe -X POST http://localhost:8087/api/simulation/slow
curl.exe http://localhost:8086/api/payments/PAY-7001/decision
```

Restore normal behavior:

```powershell
curl.exe -X POST http://localhost:8087/api/simulation/normal
```

Simulate downstream unavailability:

```powershell
curl.exe -X POST http://localhost:8087/api/simulation/unavailable
curl.exe http://localhost:8086/api/payments/PAY-7001/decision
```

Restore normal behavior:

```powershell
curl.exe -X POST http://localhost:8087/api/simulation/normal
```

The payment API uses a 1-second connect/read timeout and returns a controlled HTTP 503 response when the dependency fails or times out. This demonstrates a bounded failure, not a complete resilience strategy.

## Architecture

```mermaid
flowchart LR
    Client --> PaymentAPI[Payment API :8086]
    PaymentAPI -->|HTTP with timeout| RiskService[Risk Service :8087]
    RiskService --> RiskDecision[Risk decision]
```

## Production considerations

This is a teaching example. It does not implement a full circuit breaker, retry policy, bulkhead, distributed tracing, service mesh, durable persistence, authentication or production-grade health checks. Study the documentation before applying patterns to a real payment workflow.

## License

MIT. See `LICENSE`.
