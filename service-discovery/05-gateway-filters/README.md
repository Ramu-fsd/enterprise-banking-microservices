# Service Discovery 1.5 – API Gateway Filters

A Java 21 / Spring Boot 4.1.2 / Spring Cloud 2025.1.4 example that adds a global correlation-ID filter to the Eureka-discovered API Gateway from Section 1.4.

## What you will learn

- What Spring Cloud Gateway filters do
- Global filters versus route-specific filters
- Reading and adding request headers
- Propagating a correlation ID to downstream services
- Adding response headers
- Filter ordering and observability considerations

## Architecture

```mermaid
sequenceDiagram
    participant Client
    participant Gateway as API Gateway :8080
    participant Filter as CorrelationIdGlobalFilter
    participant Registry as Eureka :8761
    participant Service as Backend Service
    Client->>Gateway: GET /api/customers/CUST-5001
    Gateway->>Filter: Apply global filter
    Filter->>Filter: Read or generate X-Correlation-ID
    Filter->>Registry: Resolve CUSTOMER-SERVICE
    Registry-->>Gateway: Available service instance
    Gateway->>Service: Forward request + X-Correlation-ID
    Service-->>Gateway: JSON response
    Gateway-->>Client: Response + X-Correlation-ID
```

## Project structure

```text
service-discovery-05-gateway-filters/
├── eureka-server/
├── customer-service/
├── payment-service/
├── api-gateway/
│   └── src/main/java/com/ram/fintech/gateway/filter/
│       └── CorrelationIdGlobalFilter.java
├── README.md
├── LICENSE
└── .gitignore
```

The three backend modules are intentionally small so you can focus on gateway behavior. The gateway uses explicit routes with `lb://CUSTOMER-SERVICE` and `lb://PAYMENT-SERVICE`.

## Run

Prerequisites: JDK 21 and Maven 3.9+.

Open four terminals and start the applications in this order:

```powershell
cd eureka-server
mvn spring-boot:run
```

```powershell
cd customer-service
mvn spring-boot:run
```

```powershell
cd payment-service
mvn spring-boot:run
```

```powershell
cd api-gateway
mvn spring-boot:run
```

Wait for both backend services to register in `http://localhost:8761`.

## Test the filter

### 1. Let the gateway generate a correlation ID

```powershell
curl.exe -i http://localhost:8080/api/customers/CUST-5001
```

Inspect the response headers for `X-Correlation-ID`. The gateway generates a UUID when the client does not supply one.

### 2. Supply your own correlation ID

```powershell
curl.exe -i -H "X-Correlation-ID: payment-flow-2026-001" http://localhost:8080/api/payments/PAY-5001
```

The response should contain the same correlation ID. The filter also forwards it as a request header to the downstream service.

### 3. Verify with a second request

```powershell
curl.exe -i -H "X-Correlation-ID: customer-flow-002" http://localhost:8080/api/customers/CUST-5002
```

Use a unique ID per logical request/trace. Do not reuse one ID for unrelated user operations.

## How the global filter works

`CorrelationIdGlobalFilter` implements `GlobalFilter` and `Ordered`.

1. It reads `X-Correlation-ID` from the incoming request.
2. If the header is missing or blank, it generates a UUID.
3. It mutates the request to forward the header downstream.
4. It adds the same value to the gateway response.
5. It logs the correlation ID and HTTP method/path.

The sample uses a simple UUID. In a production distributed tracing setup, prefer W3C Trace Context (`traceparent`) and an OpenTelemetry-compatible tracing implementation. A correlation ID is useful for log search, but it is not a replacement for trace/span IDs.

## Global filter versus route filter

- **GlobalFilter:** applies to every gateway route. Appropriate for cross-cutting behavior such as correlation metadata.
- **GatewayFilter:** applies to a particular route. Appropriate when behavior is specific to a route or API family.
- **GatewayFilterFactory:** packages reusable route-filter configuration.

## Production engineering notes

- Validate incoming correlation IDs and enforce a maximum length/allowed character set. This learning sample accepts a supplied nonblank value without strict validation.
- Do not log authorization headers, access tokens, passwords, payment card data, or sensitive personal information.
- Prefer structured JSON logs and propagate trace context consistently.
- Avoid logging full query strings or request/response bodies by default; they can contain sensitive data.
- Define filter ordering deliberately when combining authentication, rate limiting, metrics, and header transformations.
- Never trust client-supplied identity or authorization headers. Strip untrusted identity headers at the edge and derive trusted identity only after token validation.
- Add route-specific filters only when their scope is clear.
- Use centralized observability (for example, OpenTelemetry plus your log platform) rather than relying only on gateway console logs.

This project demonstrates correlation-ID propagation and response metadata. It does not implement authentication, authorization, rate limiting, distributed tracing, or sensitive-data redaction.

## Git commit

From your `service-discovery` repository root:

```powershell
git add .
git commit -m "feat: add API gateway global correlation ID filter"
```

## Next

Implement gateway authentication with OAuth2/JWT validation, then add route-level authorization and a Redis-backed rate limiter.
