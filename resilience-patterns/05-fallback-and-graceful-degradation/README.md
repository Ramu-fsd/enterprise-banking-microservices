# 05 - Fallback and Graceful Degradation

A Java 21 and Spring Boot lab demonstrating how a service can respond safely when a downstream dependency is unavailable, without pretending that an unsuccessful business operation succeeded.

## Scenario

The Payment Service calls a Risk Service before proceeding with a payment decision. When Risk Service is unavailable, the Payment Service returns an explicit `RISK_CHECK_PENDING` outcome. It does not approve the payment by default.

```mermaid
flowchart TD
    Client[API Client] --> Payment[Payment Service :8082]
    Payment --> Risk[Risk Service :8081]
    Risk -->|Available| Decision[Risk assessment result]
    Risk -->|Unavailable / timeout| Fallback[Fallback outcome: RISK_CHECK_PENDING]
    Decision --> Response[API response]
    Fallback --> Response
    Response --> Client
```

## What You Will Learn

- Difference between fallback and graceful degradation.
- How to define a safe fallback response.
- How to preserve business correctness during technical failures.
- Why a fallback must not silently approve a payment.
- How to expose a clear degraded/pending outcome to API clients.
- How to restore normal behavior when the dependency recovers.

## Technology

- Java 21
- Spring Boot 4.1.2
- Spring Web / `RestClient`
- Spring Boot Actuator
- JUnit 5

This exercise uses explicit exception handling and a fallback result object. It intentionally does not add a resilience library; later modules combine the patterns.

## Project Structure

```text
05-fallback-and-graceful-degradation/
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

### 1. Normal risk assessment

```powershell
curl.exe -i http://localhost:8082/api/payments/PAY-FB-1001/risk/CUST-1001
```

Expected: HTTP 200 with `status: RISK_CHECK_COMPLETED` and the actual risk assessment.

### 2. Make Risk Service unavailable

```powershell
curl.exe -i -X POST http://localhost:8081/api/risk/simulation/UNAVAILABLE
```

Call the Payment Service again:

```powershell
curl.exe -i http://localhost:8082/api/payments/PAY-FB-1002/risk/CUST-1001
```

Expected: HTTP 202 Accepted with `status: RISK_CHECK_PENDING`. The response explains that the risk check could not be completed and that the payment must not proceed until the check is resolved.

### 3. Restore Risk Service

```powershell
curl.exe -i -X POST http://localhost:8081/api/risk/simulation/NORMAL
curl.exe -i http://localhost:8082/api/payments/PAY-FB-1003/risk/CUST-1001
```

Expected: HTTP 200 with a completed risk assessment.

## Example Responses

### Successful assessment

```json
{
  "paymentId": "PAY-FB-1001",
  "customerId": "CUST-1001",
  "status": "RISK_CHECK_COMPLETED",
  "riskLevel": "LOW",
  "decision": "APPROVE",
  "message": "Risk assessment completed."
}
```

### Degraded response

```json
{
  "paymentId": "PAY-FB-1002",
  "customerId": "CUST-1001",
  "status": "RISK_CHECK_PENDING",
  "riskLevel": null,
  "decision": "PENDING",
  "message": "Risk assessment is temporarily unavailable. Payment must remain pending."
}
```

## Important Banking Design Notes

### Never convert technical failure into business approval

A fallback is not permission to bypass a required risk, fraud, sanctions, or compliance check. If a mandatory control cannot run, the system should preserve a safe business state such as pending or rejected according to the institution's policy.

### Graceful degradation must be domain-aware

Examples of possible degraded behavior:

- A product catalogue may show cached product details when its recommendation service is unavailable.
- A dashboard may display the last successfully refreshed data with a clear stale-data timestamp.
- A payment workflow may retain a pending state while a mandatory risk check is unavailable.
- A notification service may queue a notification for later delivery without changing the payment outcome.

These examples have different business semantics. A fallback must be selected by the domain owner and risk policy, not merely by the technical team.

### Fallback vs retry vs circuit breaker

| Pattern | Purpose |
|---|---|
| Retry | Attempt a transiently failing operation again within a bounded policy |
| Circuit Breaker | Stop calling a dependency that is failing repeatedly |
| Fallback | Provide an alternate response or action when the primary operation cannot complete |
| Graceful Degradation | Preserve essential service behavior while non-essential capabilities are reduced |

## Test

Run tests from the Payment Service directory:

```powershell
mvn test
mvn clean verify
```

## Interview Questions

1. What is a fallback in microservices?
2. How is graceful degradation different from fallback?
3. Why is returning a cached response not always safe?
4. What should a payment API return when a mandatory risk check is unavailable?
5. Can a fallback be used to approve a transaction?
6. How do fallback and circuit breaker work together?
7. What is the difference between HTTP 200, 202, and 503 for a degraded workflow?
8. How should pending transactions be reconciled?
9. Which business owners should approve fallback behavior?
10. How would you monitor fallback invocation rates?

## License

MIT License. See [LICENSE](LICENSE).
