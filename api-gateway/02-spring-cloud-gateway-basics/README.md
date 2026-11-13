# 02 — Spring Cloud Gateway Basics

A runnable multi-module Java 21 project demonstrating a Spring Cloud Gateway routing requests to two small backend services.

## Architecture

```text
Client
  |
  | GET /api/accounts/1001
  v
API Gateway :8080
  |
  | Path=/api/accounts/**
  v
Account Service :8081

Client
  |
  | GET /api/customers/2001
  v
API Gateway :8080
  |
  | Path=/api/customers/**
  v
Customer Service :8082
```

## Technology baseline

- Java 21
- Spring Boot 3.4.4
- Spring Cloud 2024.0.1
- Spring Cloud Gateway (WebFlux)
- Maven multi-module build

These versions are pinned together through the Spring Cloud BOM. If you upgrade either Spring Boot or Spring Cloud, check the official compatibility matrix and upgrade them as a compatible pair.

## Project structure

```text
02-spring-cloud-gateway-basics/
├── README.md
├── pom.xml
├── gateway-service/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/ram/fintech/gateway/
│       │   ├── GatewayApplication.java
│       │   └── config/RouteConfiguration.java
│       └── main/resources/application.yml
├── account-service/
│   ├── pom.xml
│   └── src/main/java/com/ram/fintech/account/
│       ├── AccountServiceApplication.java
│       └── AccountController.java
├── customer-service/
│   ├── pom.xml
│   └── src/main/java/com/ram/fintech/customer/
│       ├── CustomerServiceApplication.java
│       └── CustomerController.java
├── scripts/
│   ├── run-all.ps1
│   └── test-routes.ps1
└── docs/
    ├── route-configuration-explained.md
    └── troubleshooting.md
```

## Prerequisites

- JDK 21 (`java -version`)
- Maven 3.9+ (`mvn -version`)
- PowerShell on Windows

## Build

Run from this project directory:

```powershell
mvn clean package
```

## Run services

Open three PowerShell terminals, all from this project directory.

Terminal 1 — Account Service:

```powershell
mvn -pl account-service spring-boot:run
```

Terminal 2 — Customer Service:

```powershell
mvn -pl customer-service spring-boot:run
```

Terminal 3 — API Gateway:

```powershell
mvn -pl gateway-service spring-boot:run
```

Or use `scripts/run-all.ps1` to launch all three in separate PowerShell windows.

## Test routes

```powershell
.\scripts	est-routes.ps1
```

Or call directly:

```powershell
Invoke-RestMethod http://localhost:8080/api/accounts/1001
Invoke-RestMethod http://localhost:8080/api/customers/2001
```

Direct backend calls for comparison:

```powershell
Invoke-RestMethod http://localhost:8081/accounts/1001
Invoke-RestMethod http://localhost:8082/customers/2001
```

## Expected responses

Account route:

```json
{
  "accountId": "1001",
  "accountType": "SAVINGS",
  "currency": "INR",
  "availableBalance": 125000.50,
  "service": "account-service"
}
```

Customer route:

```json
{
  "customerId": "2001",
  "name": "Aarav Sharma",
  "segment": "PREMIUM",
  "service": "customer-service"
}
```

## Gateway endpoints

- `GET /api/accounts/**` → Account Service (`localhost:8081`)
- `GET /api/customers/**` → Customer Service (`localhost:8082`)
- `GET /actuator/health` → Gateway health

The gateway uses `StripPrefix=1` so `/api/accounts/1001` becomes `/accounts/1001` upstream, and `/api/customers/2001` becomes `/customers/2001`.

## Key concepts

- Gateway application is reactive (WebFlux); do not add Spring MVC to the gateway module.
- Backend services are independent Spring MVC applications.
- Gateway routes are explicit and centrally configured.
- The gateway is not a replacement for service-level authorization.
- This module intentionally has no JWT, Redis rate limiter, discovery, retries or circuit breaker; those are later sections.

## Stop

Close the three terminals or stop the processes with `Ctrl+C`.

## Troubleshooting

See `docs/troubleshooting.md`.

## Author

**Ramu Boya**  
GitHub: https://github.com/ramu-fsd  
LinkedIn: https://www.linkedin.com/in/ramuboya
