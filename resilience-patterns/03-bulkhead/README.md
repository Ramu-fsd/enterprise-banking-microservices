# 03 - Bulkhead Pattern

A Java 21 and Spring Boot lab demonstrating how to isolate downstream calls so one slow dependency cannot consume all request-processing resources.

## Scenario

The Payment Service calls a Risk Service. A bounded executor isolates risk-assessment work from the web request threads. When the executor is saturated, new work is rejected quickly instead of building an unbounded queue.

```mermaid
flowchart LR
    Client[API Client] --> Payment[Payment Service :8082]
    Payment --> Bulkhead[Bounded Bulkhead]
    Bulkhead -->|Accepted work| Worker[Dedicated worker threads]
    Worker --> Risk[Risk Service :8081]
    Bulkhead -->|Saturated| Reject[HTTP 503 - capacity unavailable]
```

## What You Will Learn

- Why resource isolation matters in microservices.
- Semaphore bulkhead vs thread-pool bulkhead.
- Bounded concurrency and bounded queues.
- Fast rejection when capacity is exhausted.
- Why timeouts are still required with bulkheads.
- How to size concurrency limits using downstream capacity and latency.

## Technology

- Java 21
- Spring Boot 4.1.2
- Spring Web / `RestClient`
- Spring Boot Actuator
- JUnit 5

This module implements a small thread-pool bulkhead using a bounded `ThreadPoolExecutor` and `CompletableFuture`, so its resource limits are visible. It is an educational implementation; production systems should prefer a maintained resilience library or a carefully tested executor configuration.

## Project Structure

```text
03-bulkhead/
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

### 1. Normal operation

```powershell
curl.exe -i http://localhost:8082/api/payments/PAY-BH-1001/risk/CUST-1001
```

Expected: HTTP 200.

### 2. Make Risk Service slow

```powershell
curl.exe -i -X POST http://localhost:8081/api/risk/simulation/SLOW
```

The Risk Service waits three seconds before returning.

### 3. Saturate the bulkhead

The default configuration allows 2 concurrent worker tasks and has a queue capacity of 1. Submit multiple requests concurrently:

```powershell
1..8 | ForEach-Object -Parallel {
    try {
        Invoke-WebRequest -Uri "http://localhost:8082/api/payments/PAY-BH-1002/risk/CUST-1001" -TimeoutSec 10
    } catch {
        $_.Exception.Message
    }
} -ThrottleLimit 8
```

Some requests should be rejected with HTTP 503 when the worker threads and queue are full. The exact number of accepted requests depends on timing and machine scheduling.

### 4. Inspect bulkhead capacity

```powershell
curl.exe http://localhost:8082/api/resilience/bulkhead
```

The response shows active worker count, queued tasks, remaining queue capacity, and configured pool limits.

### 5. Restore normal behavior

```powershell
curl.exe -i -X POST http://localhost:8081/api/risk/simulation/NORMAL
```

## Configuration

`payment-service/src/main/resources/application.yml`:

```yaml
clients:
  risk:
    base-url: http://localhost:8081
    connect-timeout: 500ms
    read-timeout: 5s

resilience:
  bulkhead:
    core-threads: 2
    max-threads: 2
    queue-capacity: 1
    acquire-timeout: 100ms
```

- `core-threads` and `max-threads` define concurrent worker capacity.
- `queue-capacity` bounds waiting work.
- `acquire-timeout` limits how long the caller waits to submit work to the executor.

The executor uses a bounded queue and an abort rejection policy. A saturated executor rejects new work rather than silently growing its queue.

## Semaphore vs Thread-Pool Bulkhead

| Type | How it isolates | Typical use |
|---|---|---|
| Semaphore bulkhead | Limits concurrent executions with permits | Lightweight isolation when calls can use caller threads |
| Thread-pool bulkhead | Uses dedicated worker threads and a bounded queue | Isolating blocking calls from request-processing threads |

A thread-pool bulkhead has additional scheduling and context-propagation considerations. Do not assume request context, security context, or tracing context automatically follows work to another thread.

## Important Design Notes

- A bulkhead limits resource consumption; it does not make a failing dependency healthy.
- Keep queues bounded. Large queues increase latency and can cause requests to wait long after their useful deadline.
- Set an outbound HTTP timeout even when a bulkhead exists. A worker thread can otherwise remain blocked indefinitely.
- Ensure the bulkhead's concurrency limit does not exceed the downstream service's safe capacity.
- Avoid creating a new executor per request.
- Monitor active threads, queue depth, rejected tasks, task duration, and downstream latency.
- When the service runs multiple replicas, each replica has its own local bulkhead. Aggregate downstream concurrency can be higher than the per-instance limit.
- For financial operations, do not convert a rejected or timed-out risk check into an approval. Return a clear unavailable/unknown outcome and preserve transaction state.

## Test

Run tests from the Payment Service directory:

```powershell
mvn test
mvn clean verify
```

## Interview Questions

1. What is the bulkhead pattern and why is it named that?
2. How does a semaphore bulkhead differ from a thread-pool bulkhead?
3. Why should an executor queue be bounded?
4. What happens when the bulkhead is full?
5. Why do bulkheads not replace timeouts?
6. How would you size concurrency for a downstream Risk Service?
7. What happens to aggregate concurrency when there are multiple Payment Service replicas?
8. Which metrics would you monitor?
9. What context-propagation issues can occur with worker threads?
10. How would you handle bulkhead rejection in a payment workflow?

## License

MIT License. See [LICENSE](LICENSE).
