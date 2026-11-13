# 04 - Rate Limiter

A Java 21 and Spring Boot lab demonstrating how to limit request rates and protect a downstream Risk Service from excessive traffic.

## Scenario

The Payment Service exposes a risk-assessment endpoint. A token-bucket rate limiter controls how many requests are admitted during a time interval. When no token is available, the API responds with HTTP 429 (Too Many Requests).

```mermaid
flowchart LR
    Client[API Client] --> Payment[Payment Service :8082]
    Payment --> RL{Token Bucket Rate Limiter}
    RL -->|Token available| Risk[Risk Service :8081]
    RL -->|No token available| Reject[HTTP 429]
    Risk --> Payment
```

## What You Will Learn

- Why APIs need rate limits.
- Token-bucket concepts: capacity, refill rate, and available tokens.
- Difference between rate limiting and concurrency limiting.
- HTTP 429 and `Retry-After`.
- Per-process vs distributed rate limiting.
- How to choose limits based on downstream capacity and business requirements.

## Technology

- Java 21
- Spring Boot 4.1.2
- Spring Web / `RestClient`
- Spring Boot Actuator
- JUnit 5

This exercise implements a small in-memory token bucket to make the algorithm visible. It is an educational implementation, not a distributed production rate limiter.

## Project Structure

```text
04-rate-limiter/
├── README.md
├── LICENSE
├── risk-service/
└── payment-service/
```

## Run on Windows

Open two PowerShell terminals.

### Terminal 1 - Risk Service

```powershell
cd .\risk-service
mvn clean verify
mvn spring-boot:run
```

Risk Service runs on `8081`.

### Terminal 2 - Payment Service

```powershell
cd .\payment-service
mvn clean verify
mvn spring-boot:run
```

Payment Service runs on `8082`.

## Try It

### 1. Send a request

```powershell
curl.exe -i http://localhost:8082/api/payments/PAY-RL-1001/risk/CUST-1001
```

Expected: HTTP 200 while tokens are available.

### 2. Exceed the configured limit

Default configuration allows a bucket capacity of 5 tokens and refills 5 tokens every 10 seconds.

```powershell
1..8 | ForEach-Object {
    curl.exe -i http://localhost:8082/api/payments/PAY-RL-1001/risk/CUST-1001
}
```

The first five requests should normally be admitted if the bucket starts full. Additional requests during the same refill interval should receive HTTP 429.

### 3. Inspect rate-limit state

```powershell
curl.exe http://localhost:8082/api/resilience/rate-limiter
```

The endpoint reports current available tokens and configured bucket capacity/refill settings.

### 4. Wait for token refill

```powershell
Start-Sleep -Seconds 10
curl.exe -i http://localhost:8082/api/payments/PAY-RL-1001/risk/CUST-1001
```

## Configuration

`payment-service/src/main/resources/application.yml`:

```yaml
resilience:
  rate-limiter:
    capacity: 5
    refill-tokens: 5
    refill-period: 10s
```

- `capacity`: maximum number of tokens the bucket can hold.
- `refill-tokens`: tokens added each refill period.
- `refill-period`: duration between refill operations.

The bucket is initialized full. Refill is applied in whole configured intervals.

## Rate Limiter vs Bulkhead

| Pattern | Controls | Protects against |
|---|---|---|
| Rate limiter | Number of requests admitted over time | Excessive request arrival rate |
| Bulkhead | Concurrent work / resource usage | Resource exhaustion from in-flight work |

A service may need both. A low request rate can still create high concurrency if requests are slow; a high request rate can be safe if operations are very short and capacity is sufficient.

## Important Design Notes

- This implementation maintains one bucket per Payment Service process. With multiple replicas, each replica has its own capacity. The effective aggregate allowance can therefore multiply with replica count.
- A production API may require per-user, per-client, per-tenant, per-IP, or per-operation limits rather than one global bucket.
- Distributed limits require shared coordination, for example a Redis-backed algorithm or an API gateway's managed rate-limiting capability.
- Apply limits at the correct trust boundary. Gateway limits protect the platform edge; service-level limits can protect expensive downstream operations.
- Return HTTP 429 and, where useful, `Retry-After`. Do not expose internal implementation details.
- Consider separate limits for interactive traffic, batch jobs, partner integrations, and privileged operations.
- Do not use a rate-limit rejection as a payment decision. Preserve business transaction state and let the caller retry according to the API contract.
- This simple bucket does not persist state across restarts and is not intended to resist distributed abuse on its own.

## Test

Run tests from the Payment Service directory:

```powershell
mvn test
mvn clean verify
```

## Interview Questions

1. What problem does rate limiting solve?
2. Explain the token-bucket algorithm.
3. What is the difference between token bucket and fixed window?
4. How is rate limiting different from bulkhead?
5. Why does an in-memory limiter behave differently with multiple replicas?
6. How would you implement per-customer limits across multiple service instances?
7. Why does an API return HTTP 429?
8. What is the purpose of `Retry-After`?
9. Where would you apply rate limits: gateway, service, or both?
10. How would you protect a payment API without rejecting legitimate traffic?

## License

MIT License. See [LICENSE](LICENSE).
