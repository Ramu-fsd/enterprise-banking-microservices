# Service Discovery — 03 Failure Handling and Resilience

**Author:** Ramu Boya  
[GitHub](https://github.com/ramu-fsd) · [LinkedIn](https://www.linkedin.com/in/ramuboya)

This module demonstrates why service discovery alone does not make remote calls reliable. Customer Service can be switched between normal, slow and unavailable modes. Payment Service discovers it through Eureka, uses bounded HTTP timeouts and returns a controlled error response when the call fails.

## Projects

| Project | Port | Responsibility |
|---|---:|---|
| `eureka-server` | 8761 | Service registry |
| `customer-service` | 8081 | Customer API and failure simulation |
| `payment-service` | 8082 | Eureka discovery, load-balanced call and timeout handling |

## Prerequisites
- JDK 21
- Maven 3.9+
- PowerShell / Windows Terminal

## Build

```powershell
cd eureka-server
mvn clean verify
cd ..\customer-service
mvn clean verify
cd ..\payment-service
mvn clean verify
```

## Run (three terminals)

Terminal 1:
```powershell
cd eureka-server
mvn spring-boot:run
```

Terminal 2:
```powershell
cd customer-service
mvn spring-boot:run
```

Optional: run a second Customer Service instance in another terminal:
```powershell
cd customer-service
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8083"
```

Terminal 3:
```powershell
cd payment-service
mvn spring-boot:run
```

Eureka dashboard: `http://localhost:8761`

## Test normal behavior

```powershell
curl.exe http://localhost:8082/api/payments/PAY-RES-1001/customer
```

## Simulate a slow Customer Service

```powershell
curl.exe -X POST http://localhost:8081/api/simulation/slow
curl.exe http://localhost:8082/api/payments/PAY-RES-1001/customer
```

Customer Service waits five seconds. Payment Service has a one-second read timeout and should return HTTP 503 with a controlled error payload.

Restore normal mode:
```powershell
curl.exe -X POST http://localhost:8081/api/simulation/normal
```

## Simulate an unavailable Customer Service

```powershell
curl.exe -X POST http://localhost:8081/api/simulation/unavailable
curl.exe http://localhost:8082/api/payments/PAY-RES-1001/customer
```

Restore normal mode:
```powershell
curl.exe -X POST http://localhost:8081/api/simulation/normal
```

**Two-instance note:** The simulation endpoint changes only the instance receiving that request. If two instances are registered, Payment Service may select either one. For deterministic failure testing, run only one Customer Service instance.

## Architecture

```mermaid
flowchart TB
  E[Eureka :8761] --> P[Payment Service :8082]
  C1[Customer instance :8081] --> E
  C2[Optional Customer instance :8083] --> E
  P --> LB[Load-balanced RestClient]
  LB --> C1
  LB --> C2
```

## What this demonstrates
- Discovery is not a guarantee that an instance will respond.
- A registered instance can become slow or unavailable.
- Timeouts bound how long a caller waits.
- Dependency failures should become controlled outcomes.
- Multiple instances improve availability only when routing and health behavior are designed correctly.

## Production extensions
Study circuit breakers, bulkheads, bounded retries with backoff and jitter, health/readiness signals, rate limiting, load shedding, distributed tracing and Kubernetes/OpenShift probes. This sample does not implement circuit breakers or retries.

## License
MIT. See `LICENSE`.
