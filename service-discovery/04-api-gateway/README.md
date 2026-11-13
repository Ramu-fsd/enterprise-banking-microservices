# Service Discovery 1.4 – Service Discovery with API Gateway

A Java 21 / Spring Boot 4.1.2 / Spring Cloud 2025.1.4 learning project showing how an API Gateway routes external requests to services registered with Eureka.

## Architecture

```mermaid
flowchart LR
    Client[Browser / API Client] --> GW[API Gateway :8080]
    GW -->|lb://CUSTOMER-SERVICE| Eureka[Eureka Server :8761]
    GW -->|lb://PAYMENT-SERVICE| Eureka
    Eureka -. registry .-> C[Customer Service :8081]
    Eureka -. registry .-> P[Payment Service :8082]
    GW --> C
    GW --> P
```

The gateway uses Eureka-backed service discovery and Spring Cloud LoadBalancer. The client calls one entry point (`localhost:8080`); it does not need to know the backend instance ports.

## Modules

| Application | Port | Responsibility |
|---|---:|---|
| eureka-server | 8761 | Service registry |
| customer-service | 8081 | Customer API; registers as `CUSTOMER-SERVICE` |
| payment-service | 8082 | Payment API; registers as `PAYMENT-SERVICE` |
| api-gateway | 8080 | Routes external paths to discovered services |

## Prerequisites

- JDK 21
- Maven 3.9+
- IntelliJ IDEA or another Java IDE
- Windows PowerShell / CMD

## Run locally

Open four terminals from this extracted folder.

### 1. Start Eureka

```powershell
cd eureka-server
mvn spring-boot:run
```

Open `http://localhost:8761` and wait for the registry dashboard.

### 2. Start Customer Service

```powershell
cd customer-service
mvn spring-boot:run
```

### 3. Start Payment Service

```powershell
cd payment-service
mvn spring-boot:run
```

### 4. Start API Gateway

```powershell
cd api-gateway
mvn spring-boot:run
```

Wait until `CUSTOMER-SERVICE` and `PAYMENT-SERVICE` appear in Eureka. Then call the gateway.

## Test through the gateway

```powershell
curl.exe -i http://localhost:8080/api/customers/CUST-GW-1001
curl.exe -i http://localhost:8080/api/payments/PAY-GW-1001
```

Expected response bodies are JSON. The customer endpoint returns a sample customer; the payment endpoint returns a sample payment.

You can also call the backend services directly to compare:

```powershell
curl.exe http://localhost:8081/api/customers/CUST-GW-1001
curl.exe http://localhost:8082/api/payments/PAY-GW-1001
```

## Route configuration

`api-gateway/src/main/resources/application.yml` defines explicit routes:

- `/api/customers/**` → `lb://CUSTOMER-SERVICE`
- `/api/payments/**` → `lb://PAYMENT-SERVICE`

The `lb://` scheme asks Spring Cloud Gateway to resolve the logical service ID through the discovery/load-balancing infrastructure. Eureka provides registered instances; Spring Cloud LoadBalancer chooses an instance.

## Important production considerations

- **Authentication:** validate access tokens at the edge where appropriate, but keep service-level authorization for business resources.
- **TLS:** terminate or pass through TLS according to the organization's network/security design; use mTLS for trusted service-to-service paths where required.
- **Rate limiting:** protect expensive or abuse-prone routes; define limits by client identity and business risk.
- **Timeouts:** configure gateway and downstream timeouts deliberately. A gateway timeout does not cancel every downstream operation automatically.
- **Resilience:** use bounded retries only for safe/idempotent operations, circuit breakers, bulkheads and fallbacks where appropriate.
- **Observability:** propagate correlation/trace context and record route, latency, status, and downstream dependency metrics.
- **CORS:** configure allowed origins, methods and headers explicitly; do not use permissive wildcard settings in production.
- **API versioning:** define compatibility and retirement policies for public routes.
- **Security boundary:** do not treat the gateway as the only security control. Services must still validate authorization and input.

This sample demonstrates discovery-based routing only. It intentionally does not implement JWT validation, rate limiting, circuit breakers, or production TLS.

## Common troubleshooting

1. **Gateway starts but returns 503:** verify Eureka is running and both service applications are registered.
2. **No instances found:** check `spring.application.name`, Eureka default zone, and that service ports are not already occupied.
3. **Gateway fails to start with servlet/reactive conflict:** the Gateway module must use the WebFlux Gateway starter and must not include `spring-boot-starter-web`.
4. **Wrong route:** verify the path predicates in `api-gateway/application.yml`; route order matters when patterns overlap.
5. **Port already in use:** stop the old process or change the relevant `server.port`.

## Build

From each module directory:

```powershell
mvn clean test
```

Or package each application:

```powershell
mvn clean package
```

## Suggested Git commit

From the `service-discovery` repository root:

```powershell
git add .
git commit -m "feat: add Eureka-based API gateway routing example"
```

## Next learning step

Add gateway filters for request correlation and header propagation, then implement JWT validation and a rate limiter backed by Redis.
