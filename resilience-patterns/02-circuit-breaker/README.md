# 02 - Circuit Breaker

A Java 21 and Spring Boot lab demonstrating the Circuit Breaker pattern in a banking-style microservices flow.

## Scenario

The Payment Service calls a downstream Risk Service. When Risk Service repeatedly fails, the circuit breaker opens and rejects calls quickly instead of continuing to send traffic to an unhealthy dependency.

```mermaid
flowchart LR
    Client[API Client] --> Payment[Payment Service :8082]
    Payment --> CB{Circuit Breaker}
    CB -->|CLOSED / HALF_OPEN| Risk[Risk Service :8081]
    CB -->|OPEN| Reject[Fast failure: HTTP 503]
    Risk --> CB
    CB --> Payment
```

## Circuit States

| State | Behavior |
|---|---|
| CLOSED | Calls are allowed. Recent outcomes are recorded. |
| OPEN | Calls are rejected immediately while the open duration has not elapsed. |
| HALF_OPEN | A limited number of trial calls are allowed to check recovery. |
| CLOSED again | Successful trial calls indicate recovery. |
| OPEN again | A failed trial call indicates the dependency is still unhealthy. |

## Technology

- Java 21
- Spring Boot 4.1.2
- Spring Web / `RestClient`
- Spring Boot Actuator
- JUnit 5

This exercise implements a small educational circuit breaker so the state transitions are visible. Later production systems should generally use a well-maintained resilience library and its tested integrations.

## Project Structure

```text
02-circuit-breaker/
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

Port: `8081`

### Terminal 2 - Payment Service

```powershell
cd .\payment-service
mvn clean verify
mvn spring-boot:run
```

Port: `8082`

## Try It

### 1. Normal operation

```powershell
curl.exe -i http://localhost:8082/api/payments/PAY-CB-1001/risk/CUST-1001
```

Expected: HTTP 200.

### 2. Make Risk Service unavailable

```powershell
curl.exe -i -X POST http://localhost:8081/api/risk/simulation/UNAVAILABLE
```

Send at least five calls through Payment Service:

```powershell
1..6 | ForEach-Object {
    curl.exe -i http://localhost:8082/api/payments/PAY-CB-1002/risk/CUST-1001
}
```

The first calls are forwarded and recorded as failures. After the configured failure threshold is reached, the circuit opens and subsequent calls are rejected without calling Risk Service.

### 3. Inspect circuit state

```powershell
curl.exe http://localhost:8082/api/resilience/circuit-breaker
```

Example response:

```json
{
  "name": "risk-service",
  "state": "OPEN",
  "failureCount": 5,
  "windowSize": 5,
  "halfOpenSuccesses": 0
}
```

### 4. Restore Risk Service and allow recovery

```powershell
curl.exe -i -X POST http://localhost:8081/api/risk/simulation/NORMAL
```

The breaker waits for the configured open duration (5 seconds), then permits up to two trial calls in HALF_OPEN. Send calls again:

```powershell
Start-Sleep -Seconds 6
curl.exe -i http://localhost:8082/api/payments/PAY-CB-1003/risk/CUST-1001
curl.exe -i http://localhost:8082/api/payments/PAY-CB-1004/risk/CUST-1001
curl.exe http://localhost:8082/api/resilience/circuit-breaker
```

After two successful trial calls, the circuit closes.

## Configuration

`payment-service/src/main/resources/application.yml`:

```yaml
resilience:
  circuit-breaker:
    window-size: 5
    minimum-calls: 5
    failure-rate-threshold: 50
    open-state-duration: 5s
    half-open-permitted-calls: 2
```

The sample uses a rolling window of the latest five outcomes. It evaluates the failure percentage after at least five calls. A failure rate equal to or greater than 50% opens the circuit.

## Circuit Breaker vs Retry vs Timeout

| Pattern | Main question it answers | Purpose |
|---|---|---|
| Timeout | How long should I wait? | Bound waiting time |
| Retry | Should I try again? | Recover from selected transient failures |
| Circuit Breaker | Should I call this dependency now? | Stop repeated calls to an unhealthy dependency |

These patterns solve different problems and are often combined carefully. A circuit breaker is not a replacement for a timeout.

## Important Design Notes

- A circuit breaker protects the caller and downstream dependency from repeated failing calls; it does not repair the dependency.
- The breaker state in this exercise is in-memory and local to one Payment Service process. Multiple replicas each have their own breaker state.
- The sample is intentionally single-threaded in its state-transition logic for readability. Production implementations must handle concurrent calls safely.
- A production circuit breaker should expose metrics and state-transition events, and should be tuned using real traffic and dependency behavior.
- Avoid using a fallback that reports a payment as successful when its risk decision is unknown.
- Pair the breaker with bounded timeouts. If retries are also used, ensure they do not create excessive traffic or hide the breaker behavior.

## Test

Run tests from the Payment Service directory:

```powershell
mvn test
mvn clean verify
```

## Interview Questions

1. What problem does a circuit breaker solve?
2. Explain CLOSED, OPEN, and HALF_OPEN states.
3. How is failure rate calculated?
4. Why is a minimum number of calls useful?
5. What is the purpose of trial calls in HALF_OPEN?
6. How is a circuit breaker different from retry?
7. Should a timeout count as a circuit-breaker failure?
8. Does each service replica share the same breaker state?
9. How would you monitor circuit-breaker behavior?
10. How would you prevent a fallback from violating payment correctness?

## License

MIT License. See [LICENSE](LICENSE).
