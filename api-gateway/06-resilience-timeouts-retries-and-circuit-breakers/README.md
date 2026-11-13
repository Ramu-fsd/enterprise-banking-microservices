# 06 — Resilience, Timeouts, Retries and Circuit Breakers

A focused Java 21 / Spring Cloud Gateway lab demonstrating edge resilience for banking APIs using route-level timeouts, retry filters and Resilience4j circuit breakers.

## Architecture

```mermaid
flowchart LR
  C[Client] --> G[Spring Cloud Gateway :8080]
  G -->|timeout + retry + circuit breaker| A[Account Service :8081]
  G -->|timeout + retry + circuit breaker| U[Customer Service :8082]
  G -. fallback .-> F[Gateway fallback response]
```

## Technology
- Java 21
- Spring Boot 3.4.4
- Spring Cloud 2024.0.1
- Spring Cloud Gateway WebFlux
- Resilience4j Circuit Breaker
- Maven multi-module project

## Run

From this directory:

```powershell
mvn clean package
```

Start the account and customer services in separate terminals:

```powershell
mvn -pl account-service spring-boot:run
mvn -pl customer-service spring-boot:run
```

Start the gateway:

```powershell
mvn -pl gateway-service -am spring-boot:run
```

## Try the endpoints

```powershell
Invoke-RestMethod http://localhost:8080/api/accounts/1001
Invoke-RestMethod http://localhost:8080/api/customers/2001
```

Simulate a slow account dependency:

```powershell
Invoke-RestMethod "http://localhost:8080/api/accounts/1001?delayMs=4000"
```

The account route has a 2-second response timeout. Depending on timing and retry behavior, the gateway may retry and then return a gateway timeout or fallback response.

Simulate an account-service failure:

```powershell
Invoke-RestMethod "http://localhost:8080/api/accounts/1001?fail=true"
```

The service returns HTTP 503. The gateway retry filter retries configured 5xx responses. Repeated failures can open the circuit breaker; when open, the fallback route responds without calling the downstream service.

## Key concepts

| Mechanism | Protects against | Important caution |
|---|---|---|
| Timeout | Hung/slow downstream calls | Must fit the end-to-end latency budget |
| Retry | Transient failures | Can amplify load; retry only safe/idempotent operations |
| Circuit breaker | Repeated calls to an unhealthy dependency | It is not a substitute for timeout |
| Bulkhead | Resource exhaustion from concurrency | Bound queues and thread/resource pools |
| Fallback | Graceful degradation | Never fabricate a successful financial outcome |

## Banking-specific guidance

- Do not blindly retry payment creation, money movement or other non-idempotent operations.
- Use an idempotency key and domain-level deduplication before retrying a write.
- For read-only account/customer queries, bounded retries may be acceptable for selected transient failures.
- Use exponential backoff and jitter in clients or service-level retry policies where supported.
- Avoid retry multiplication across browser, gateway, service and database layers.
- A fallback may return a clear temporary-unavailable response; it must not return a fabricated balance or payment status.
- Define separate latency budgets for authentication, gateway processing, service calls and database access.
- Circuit-breaker state is local to each gateway instance unless an explicit distributed coordination design is implemented.

## Configuration locations

- `gateway-service/src/main/resources/application.yml`: route filters, timeout, retry and circuit-breaker settings.
- `gateway-service/src/main/java/.../GatewayFallbackController.java`: fallback endpoint.
- `account-service`: controllable delay/failure endpoints for experiments.
- `docs/`: policy, latency budget and failure-mode guidance.

## Exercises

1. Change account timeout from 2 seconds to 1 second and observe the effect.
2. Change retry attempts from 2 to 1. Explain the trade-off.
3. Configure a stricter customer route.
4. Explain why retrying a payment POST without idempotency can create duplicate transfers.
5. Add metrics for circuit-breaker state transitions and fallback count.
6. Design a bulkhead for a slow downstream reporting API.

## Interview checkpoints

- Difference between timeout, retry, circuit breaker and bulkhead.
- Circuit-breaker states: CLOSED, OPEN and HALF_OPEN.
- Failure rate versus slow-call rate thresholds.
- Why retries can cause a cascading failure.
- How to calculate a timeout from an end-to-end latency budget.
- Why a gateway fallback must not misrepresent a financial transaction result.
