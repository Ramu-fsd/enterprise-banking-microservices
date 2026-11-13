# 06 - Combining Resilience Patterns

A Java 21 and Spring Boot capstone lab that combines timeout, retry, circuit breaker, bulkhead, rate limiter, and fallback behavior in one Payment Service to Risk Service flow.

## Architecture

```mermaid
flowchart TD
    Client[API Client] --> Payment[Payment Service :8082]
    Payment --> RL[Rate Limiter]
    RL --> CB[Circuit Breaker]
    CB --> BH[Semaphore Bulkhead]
    BH --> Retry[Bounded Retry]
    Retry -->|HTTP call with connect/read timeout| Risk[Risk Service :8081]
    RL -->|Limit exceeded| R429[HTTP 429]
    CB -->|Circuit open| Fallback[Safe pending outcome]
    BH -->|Capacity exhausted| Fallback
    Retry -->|Attempts exhausted / timeout| Fallback
    Risk --> Result[Risk assessment]
    Result --> Payment
    Fallback --> Payment
    Payment --> Client
```

## Pattern Responsibilities and Order

| Pattern | Applied at | Responsibility |
|---|---|---|
| Rate limiter | Incoming Payment API | Limits request arrival rate |
| Circuit breaker | Around downstream operation | Stops calls when Risk Service is unhealthy |
| Bulkhead | Around each downstream attempt | Limits concurrent in-flight risk calls |
| Retry | Inside the protected downstream call | Retries selected transient failures, bounded to 2 attempts |
| Timeout | HTTP client | Bounds each downstream attempt |
| Fallback | Payment workflow | Returns `RISK_CHECK_PENDING`; never auto-approves |

The order is deliberate for this teaching example. Rate limiting protects the Payment API before it consumes downstream resources. The circuit breaker can reject calls before bulkhead permits are acquired. Each actual attempt must acquire a bulkhead permit, and each HTTP attempt is bounded by a timeout. Retry is bounded and only handles the selected transient technical failures.

## Technology

- Java 21
- Spring Boot 4.1.2
- Spring Web / `RestClient`
- Spring Boot Actuator
- JUnit 5

The patterns are implemented with small educational components to make control flow visible. For production, prefer a maintained library such as Resilience4j and validate its Spring Boot integration/version compatibility with your platform.

## Project Structure

```text
06-combining-resilience-patterns/
├── README.md
├── LICENSE
├── risk-service/
└── payment-service/
```

## Run on Windows

### Terminal 1 - Risk Service

```powershell
cd .\risk-service
mvn clean verify
mvn spring-boot:run
```

Risk Service: `http://localhost:8081`

### Terminal 2 - Payment Service

```powershell
cd .\payment-service
mvn clean verify
mvn spring-boot:run
```

Payment Service: `http://localhost:8082`

## Test Scenarios

### 1. Normal request

```powershell
curl.exe -i http://localhost:8082/api/payments/PAY-COMBO-1001/risk/CUST-1001
```

Expected: HTTP 200 with a completed risk assessment.

### 2. Rate limit

The default bucket starts with 10 tokens and refills 10 tokens every 10 seconds.

```powershell
1..12 | ForEach-Object {
    curl.exe -i http://localhost:8082/api/payments/PAY-COMBO-1002/risk/CUST-1001
}
```

Requests beyond the available tokens return HTTP 429.

### 3. Circuit breaker and fallback

```powershell
curl.exe -i -X POST http://localhost:8081/api/risk/simulation/UNAVAILABLE
```

Send enough requests to cross the configured failure threshold:

```powershell
1..6 | ForEach-Object {
    curl.exe -i http://localhost:8082/api/payments/PAY-COMBO-1003/risk/CUST-1001
}
```

Initial downstream failures produce a safe HTTP 202 pending response. After the failure threshold is crossed, the circuit opens and subsequent requests receive the same safe pending outcome without reaching Risk Service.

Inspect status:

```powershell
curl.exe http://localhost:8082/api/resilience/status
```

### 4. Restore service

```powershell
curl.exe -i -X POST http://localhost:8081/api/risk/simulation/NORMAL
Start-Sleep -Seconds 6
```

Send requests again. Half-open trial calls determine whether the circuit closes.

## Configuration

`payment-service/src/main/resources/application.yml`:

```yaml
clients:
  risk:
    base-url: http://localhost:8081
    connect-timeout: 300ms
    read-timeout: 800ms

resilience:
  rate-limiter:
    capacity: 10
    refill-tokens: 10
    refill-period: 10s
  bulkhead:
    max-concurrent-calls: 3
  retry:
    max-attempts: 2
    backoff: 100ms
  circuit-breaker:
    window-size: 5
    minimum-calls: 5
    failure-rate-threshold: 50
    open-state-duration: 5s
    half-open-permitted-calls: 2
```

## Important Engineering Considerations

- **Retries and circuit breakers:** A retry policy can increase downstream load. Keep attempts bounded and ensure the circuit breaker observes the final outcome of a logical operation, not every retry as an unrelated user request.
- **Timeout budget:** Two attempts at an 800 ms read timeout plus backoff can exceed 1.7 seconds, before gateway/network overhead. Set an overall request deadline in production.
- **Bulkhead placement:** This sample acquires/releases a semaphore around each attempt. Production designs must size the permit count against the downstream service's capacity.
- **Fallback correctness:** A missing risk decision is not an approval. The sample returns pending and leaves payment execution to a separate business workflow.
- **Rate limiter scope:** The in-memory limiter is per process. Multi-replica global quotas need a distributed mechanism.
- **Circuit breaker scope:** The in-memory breaker is per process. Each replica learns independently.
- **Observability:** Track request rate, rejected requests, retries, timeout count, breaker transitions, bulkhead rejections, fallback count, and downstream latency.
- **Idempotency:** Do not apply this retry policy to a non-idempotent payment command without idempotency keys and durable duplicate detection.

## Test

From Payment Service:

```powershell
mvn test
mvn clean verify
```

## Interview Questions

1. Why does the sample apply rate limiting before calling downstream?
2. Why should a circuit breaker reject before acquiring a bulkhead permit?
3. Should retry be inside or outside a circuit breaker, and what behavior does each choice produce?
4. How do you calculate an end-to-end timeout budget?
5. How can retries amplify an outage?
6. How do you size bulkhead permits?
7. Why are local rate limits and breaker states different across replicas?
8. What metrics indicate that the system is degrading?
9. Why is a pending fallback safer than an approval when risk is unavailable?
10. Which parts would you replace with Resilience4j in production?

## License

MIT License. See [LICENSE](LICENSE).
