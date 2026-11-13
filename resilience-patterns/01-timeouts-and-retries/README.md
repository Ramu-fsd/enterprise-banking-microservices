# 01 - Timeouts and Retries

A runnable two-service Spring Boot lab demonstrating how a Payment Service protects itself when calling a downstream Risk Service.

## Scenario

```mermaid
flowchart LR
    Client[API Client] --> Payment[Payment Service :8082]
    Payment -->|HTTP call with connect/read timeout| Risk[Risk Service :8081]
    Risk -->|Risk decision| Payment
    Payment --> Client
```

The Risk Service supports three simulation modes:

- `NORMAL`: responds immediately.
- `SLOW`: waits four seconds before responding.
- `UNAVAILABLE`: returns HTTP 503.

The Payment Service uses:
- 500 ms connection timeout
- 1200 ms response/read timeout
- Maximum 3 attempts (including the first attempt)
- 150 ms fixed delay between attempts
- Retries for connection/response failures and HTTP 5xx exceptions
- No retry for ordinary 4xx client errors

This is an intentionally small teaching implementation. It uses a bounded retry loop so the retry decision is visible in the code; later modules introduce dedicated resilience libraries and additional patterns.

## Technology

- Java 21
- Spring Boot 4.1.2
- Spring Web / RestClient
- Spring Boot Actuator
- JUnit 5 and Mockito through `spring-boot-starter-test`

## Project Structure

```text
01-timeouts-and-retries/
├── LICENSE
├── README.md
├── risk-service/
│   ├── pom.xml
│   └── src/
└── payment-service/
    ├── pom.xml
    └── src/
```

## Run on Windows

Open two PowerShell terminals.

### Terminal 1 - Risk Service

```powershell
cd .\risk-service
mvn clean verify
mvn spring-boot:run
```

Runs on `http://localhost:8081`.

### Terminal 2 - Payment Service

```powershell
cd .\payment-service
mvn clean verify
mvn spring-boot:run
```

Runs on `http://localhost:8082`.

## Test the Scenarios

### 1. Normal response

```powershell
curl.exe -i http://localhost:8082/api/payments/PAY-1001/risk/CUST-1001
```

Expected: HTTP 200 with a low-risk assessment.

### 2. Slow Risk Service - timeout and retries

```powershell
curl.exe -i -X POST http://localhost:8081/api/risk/simulation/SLOW
curl.exe -i http://localhost:8082/api/payments/PAY-1002/risk/CUST-1001
```

The Risk Service takes four seconds, while the Payment Service read timeout is 1.2 seconds. The caller makes at most three attempts, with a 150 ms delay between attempts, then returns HTTP 503.

The downstream server may continue processing after the caller has timed out. This is an important distributed-systems behavior: a client timeout does not necessarily cancel server-side work.

### 3. Downstream returns HTTP 503

```powershell
curl.exe -i -X POST http://localhost:8081/api/risk/simulation/UNAVAILABLE
curl.exe -i http://localhost:8082/api/payments/PAY-1003/risk/CUST-1001
```

Expected: Payment Service makes no more than three attempts and then returns a controlled HTTP 503 response.

### 4. Restore normal behavior

```powershell
curl.exe -i -X POST http://localhost:8081/api/risk/simulation/NORMAL
```

## Configuration

Payment Service `application.yml`:

```yaml
clients:
  risk:
    base-url: http://localhost:8081
    connect-timeout: 500ms
    read-timeout: 1200ms

resilience:
  retry:
    max-attempts: 3
    backoff: 150ms
```

Change values and repeat the scenarios. Keep the maximum attempt count small during experiments.

## Important Design Notes

### Connection timeout vs response timeout

- **Connection timeout** limits how long the client waits to establish a connection.
- **Response/read timeout** limits how long the client waits for response data after the connection is established.

These are different phases of an outbound call. Production HTTP clients may expose additional pool-acquisition, TLS-handshake, and overall-call deadlines.

### Why bounded retries?

Retries can help with transient failures, but they also create extra load. A retry policy should define:
- Which exceptions/status codes are retryable
- Maximum attempts
- Backoff and jitter
- An overall deadline / latency budget
- A retry budget to avoid traffic amplification

This sample uses fixed backoff to keep the first exercise simple. Exponential backoff with jitter is a common production improvement.

### Payment idempotency warning

This lab calls a read-only risk assessment endpoint. Do not copy this retry policy blindly to a payment submission or money-transfer command.

A timeout may occur after the downstream system has already completed an operation. Before retrying a non-idempotent financial command, implement an idempotency key, durable request tracking, and server-side duplicate detection. The caller must represent uncertain outcomes accurately; it must not report a failed payment as successful or submit duplicate transfers.

### Why not retry 4xx?

Most 4xx responses indicate a caller/request problem (for example, invalid input or unauthorized access). Retrying the same request usually does not fix it. Retry rules should be based on the semantics of the downstream API, not merely on exception type.

### Limitations of this teaching example

- Fixed backoff; no jitter.
- No overall end-to-end deadline beyond the per-attempt HTTP timeout and retry count.
- No circuit breaker, bulkhead, or rate limiter yet.
- No distributed tracing or retry metrics.
- The simulation mode is in-memory and resets when Risk Service restarts.
- This example is for learning, not a production payment implementation.

## Useful Commands

```powershell
# Health endpoints
curl.exe http://localhost:8081/actuator/health
curl.exe http://localhost:8082/actuator/health

# Run tests
mvn test

# Full verification (run inside each service directory)
mvn clean verify
```

## Interview Questions

1. Why should every remote call have a timeout?
2. What is the difference between connect and read timeout?
3. Why can retrying a slow service increase its load?
4. Which HTTP status codes should normally be retried?
5. Why should 400 and 401 responses not be retried automatically?
6. What is exponential backoff with jitter?
7. What is retry amplification?
8. Why is retrying a payment POST dangerous without idempotency?
9. How do you choose timeout values from an end-to-end latency budget?
10. When would you use a circuit breaker in addition to retries?

## License

MIT License. See [LICENSE](LICENSE).
