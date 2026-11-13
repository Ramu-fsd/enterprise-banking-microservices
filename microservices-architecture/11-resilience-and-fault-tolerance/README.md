# 11 - Resilience and Fault Tolerance

## 1. Purpose

Distributed systems fail in partial and unpredictable ways. A database may respond slowly, a downstream service may become unavailable, a network connection may reset, or a dependency may accept a request but lose the response.

**Resilience** is the ability to continue providing an acceptable level of service during faults and recover safely. **Fault tolerance** is the ability to keep operating despite defined component failures.

The goal is not to hide every failure. It is to prevent local faults from becoming platform-wide outages, preserve business correctness, and recover within agreed service objectives.

## 2. Failure modes in microservices

Common failure modes:
- Slow dependency or latency spike.
- Connection timeout, read timeout, or connection reset.
- HTTP 5xx or overload response.
- Thread, connection-pool, or queue exhaustion.
- Database connection exhaustion or lock contention.
- Broker outage or consumer lag.
- DNS or service-discovery failure.
- Partial network partition.
- Deployment defect or incompatible contract.
- Dependency returns an unknown outcome after the caller times out.

Distinguish a business rejection (for example, insufficient funds) from a transient technical failure. Retrying a business rejection usually wastes capacity and can create confusing behavior.

## 3. Resilience patterns at a glance

| Pattern | Primary purpose | Main risk if misused |
|---|---|---|
| Timeout | Bound how long a caller waits | Too-short values cause false failures |
| Retry | Recover from transient faults | Retry storms and duplicate effects |
| Circuit breaker | Stop calls to a failing dependency temporarily | Poor thresholds cause unnecessary blocking |
| Bulkhead | Isolate resource pools or concurrency | Excessive fragmentation and low utilization |
| Rate limiter | Bound request rate | Rejecting legitimate traffic or unfair keys |
| Time limiter | Bound asynchronous execution duration | Cancellation may not stop underlying work |
| Fallback | Return a defined degraded result | Hiding important failures or stale data |
| Load shedding | Reject work before resources are exhausted | Poor prioritization |
| Health checks | Identify instances that should not receive traffic | Incorrect probes cause cascading restarts |

These patterns complement each other; none replaces capacity planning, observability, or correct business semantics.

## 4. Timeout design and propagation

Every remote call should have explicit connection and response timeouts. Set an end-to-end deadline and allocate smaller budgets to downstream calls.

Example budget:

```text
Client deadline                 2,000 ms
  API Gateway budget            1,800 ms
    Payment Service budget      1,500 ms
      Fraud Service budget        500 ms
      Account Service budget      500 ms
      Database operation          300 ms
```

This is illustrative, not a universal configuration. Account for parallel versus sequential calls, network overhead, retries, and response serialization.

Rules:
- A downstream timeout must be shorter than the remaining caller deadline.
- Do not give every hop the full original timeout.
- Bound connection acquisition, connection establishment, and response wait separately where the client supports it.
- Propagate a deadline or remaining budget when the protocol and platform support it.
- Do not assume cancelling a future or HTTP request always stops server-side work.
- For a timed-out financial command, the outcome may be unknown; reconcile using an idempotency or operation ID before issuing a new command.

## 5. Retry with exponential backoff and jitter

Retry only failures that are plausibly transient and operations that are safe to retry.

A common delay schedule is:

```text
delay(n) = min(maxDelay, initialDelay * 2^n) + jitter
```

Use a maximum attempt count, total retry budget, and overall deadline. Jitter reduces synchronized retries from many clients.

Usually retry candidates:
- Connection reset before the request is accepted.
- Temporary service unavailable response, subject to API contract.
- Explicit throttling response with a retry hint.
- Transient broker or network errors.

Usually do not retry:
- Validation errors.
- Authentication/authorization failures.
- Insufficient funds or other business rejection.
- Non-idempotent payment commands without an idempotency contract.
- A timeout with unknown outcome until the operation is reconciled.

Avoid retries at every layer. If a client, gateway, service, and mesh each retry three times, one original request can multiply into many downstream attempts.

## 6. Circuit breaker

A circuit breaker prevents repeated calls to a dependency that is likely failing.

States:
- **CLOSED:** requests flow; failures are measured.
- **OPEN:** calls are rejected quickly for a configured wait period.
- **HALF_OPEN:** a limited number of probe calls test recovery.

```mermaid
stateDiagram-v2
    [*] --> CLOSED
    CLOSED --> OPEN: failure threshold reached
    OPEN --> HALF_OPEN: wait duration elapsed
    HALF_OPEN --> CLOSED: probe calls succeed
    HALF_OPEN --> OPEN: probe calls fail
```

Configure:
- Failure-rate and/or slow-call-rate threshold.
- Minimum number of calls before evaluating.
- Sliding window type and size.
- Open-state wait duration.
- Half-open permitted calls.
- Which exceptions and response statuses count as failures.
- Metrics and alert thresholds.

A circuit breaker is not a retry policy. A breaker protects a dependency by failing fast after a threshold; retries are separate and should be coordinated.

## 7. Bulkhead isolation

Bulkheads isolate resource consumption so one slow dependency does not consume all capacity.

Options:
- Separate thread pools for critical dependency groups.
- Semaphore-based concurrency limits.
- Separate connection pools.
- Bounded queues with rejection behavior.
- Workload or pod isolation for high-risk operations.

Example: payment authorization calls to a slow fraud-scoring service should not occupy every request thread needed for balance inquiries.

Choose limits using measured concurrency, latency, throughput, and downstream capacity. An unbounded queue only postpones overload and increases memory use and latency.

## 8. Rate limiting and load shedding

Rate limiting controls how quickly requests are admitted. Load shedding rejects lower-priority or excess work before the system exhausts its resources.

Design questions:
- What is the identity key: client, tenant, account, API, or workload?
- Are limits global, per instance, or distributed?
- Are bursts permitted?
- Which requests have higher business priority?
- What response and retry guidance should clients receive?
- What happens when the rate-limit store is unavailable?

For a banking platform, protect critical payment and account operations while ensuring one partner or tenant cannot consume all shared capacity. Do not make a lower-priority classification override security or financial controls.

## 9. Fallback and graceful degradation

A fallback is a defined alternative response when a dependency is unavailable. It must preserve business correctness.

Reasonable examples:
- Show a clearly marked cached product catalogue when the authoritative catalogue is unavailable.
- Return a read-only account summary with a freshness timestamp if policy allows.
- Defer a non-critical notification to a durable queue.
- Return a clear retryable status for a payment operation whose outcome is not yet known.

Unsafe examples:
- Approve a payment because fraud scoring timed out without an approved business policy.
- Return a cached balance as authoritative for a debit decision.
- Report a payment as failed when it may have been accepted downstream.
- Swallow errors and return HTTP 200 with an ambiguous payload.

Fallback behavior must be designed with product, risk, compliance, and business owners.

## 10. Resilience4j with Spring Boot

Resilience4j provides composable resilience modules commonly used with Spring applications:
- CircuitBreaker
- Retry
- Bulkhead
- RateLimiter
- TimeLimiter

Example dependency coordinates for a Maven project (select versions compatible with the Spring Boot and Spring Cloud release train used by the application):

```xml
<dependency>
    <groupId>io.github.resilience4j</groupId>
    <artifactId>resilience4j-spring-boot3</artifactId>
</dependency>
```

Illustrative configuration:

```yaml
resilience4j:
  circuitbreaker:
    instances:
      fraudService:
        slidingWindowType: COUNT_BASED
        slidingWindowSize: 20
        minimumNumberOfCalls: 10
        failureRateThreshold: 50
        waitDurationInOpenState: 10s
        permittedNumberOfCallsInHalfOpenState: 3

  retry:
    instances:
      fraudService:
        maxAttempts: 2
        waitDuration: 200ms

  timelimiter:
    instances:
      fraudService:
        timeoutDuration: 700ms

  bulkhead:
    instances:
      fraudService:
        maxConcurrentCalls: 30
        maxWaitDuration: 0

  ratelimiter:
    instances:
      partnerApi:
        limitForPeriod: 100
        limitRefreshPeriod: 1s
        timeoutDuration: 0
```

Treat these values as a learning example, not production defaults. Confirm the exact dependency/version alignment and configuration property names for the release train in use.

Illustrative annotation-based service:

```java
@Service
public class FraudClient {

    @CircuitBreaker(name = "fraudService", fallbackMethod = "fallback")
    @Retry(name = "fraudService")
    @TimeLimiter(name = "fraudService")
    public CompletableFuture<FraudDecision> evaluate(Payment payment) {
        return CompletableFuture.supplyAsync(
            () -> fraudApi.evaluate(payment)
        );
    }

    private CompletableFuture<FraudDecision> fallback(
            Payment payment, Throwable error) {
        // Only return a fallback allowed by the approved fraud policy.
        return CompletableFuture.failedFuture(error);
    }
}
```

Important implementation notes:
- The example illustrates composition; it does not define a safe fraud-approval policy.
- Annotation ordering and aspect behavior depend on the integration and version.
- TimeLimiter commonly applies to asynchronous types; it does not guarantee underlying work is cancelled.
- Self-invocation may bypass proxy-based annotations.
- A fallback signature must match the method parameters and include the supported exception parameter.
- Do not configure retries for financial commands without idempotency and unknown-outcome handling.
- Test the actual runtime behavior, not just whether the application starts.

## 11. Banking scenarios

### Scenario A: Fraud service becomes slow

- Payment service has a strict downstream deadline.
- A bounded bulkhead protects payment request capacity.
- Circuit breaker opens when slow/failing calls cross the configured threshold.
- Business policy decides whether the payment is declined, held for review, or processed through an approved alternate path.
- The system does not silently approve because the fraud dependency is unavailable.

### Scenario B: Notification service is unavailable

- Payment completion should not be rolled back solely because an optional notification provider is down.
- Persist a notification request through a durable outbox or queue.
- Retry asynchronously with bounded backoff.
- Track oldest pending notification and dead-letter volume.

### Scenario C: Account service is overloaded

- Apply admission control and per-caller limits.
- Bound connection pools and in-flight concurrency.
- Use circuit breaking for failing dependencies.
- Preserve capacity for critical operations.
- Scale based on measured saturation, while investigating the underlying bottleneck.

### Scenario D: Payment command times out

- Do not assume the payment failed.
- Query status using the same operation/idempotency reference.
- Reconcile the authoritative payment and ledger state.
- Return a pending/unknown status if the business contract requires it.

## 12. Cascading failures and retry amplification

A slow dependency increases in-flight requests. More in-flight requests consume threads, connections, memory, and queue slots. As latency rises, clients time out and retry, adding more load. This can spread upstream.

Break the cycle using:
- Deadlines and timeouts.
- Bounded concurrency and queues.
- Circuit breakers.
- Rate limits and load shedding.
- Retry budgets and jitter.
- Bulkheads.
- Capacity headroom and autoscaling.
- Dependency isolation and graceful degradation.

Autoscaling alone may not solve a saturated database or a dependency that is already failing.

## 13. Testing resilience

Use controlled fault injection in a non-production environment:
- Add latency to a downstream dependency.
- Return intermittent 5xx responses.
- Reset connections.
- Stop a service instance.
- Exhaust a bounded pool.
- Pause a broker consumer.
- Simulate a dependency timeout after it accepted a command.
- Restart a pod while requests are in flight.

Verify:
- The caller returns within its deadline.
- Retries are bounded.
- Duplicate financial effects do not occur.
- Circuit breaker transitions are visible.
- Bulkhead limits reject excess work safely.
- Fallback behavior matches business policy.
- Recovery does not trigger a retry storm.
- Metrics, traces, logs, and runbooks support diagnosis.

## 14. NFRs and operational metrics

| Concern | Example metric / target definition |
|---|---|
| Availability | Successful valid requests over total valid requests |
| Latency | p95/p99 end-to-end and dependency latency |
| Timeout | Timeout count and percentage by dependency |
| Retry | Attempts per original request and retry success rate |
| Circuit breaker | State transitions, rejected calls, slow-call rate |
| Bulkhead | Active calls, queue depth, rejected executions |
| Rate limiting | Rejected requests by trusted client/tenant |
| Saturation | CPU, memory, threads, connections, queue utilization |
| Recovery | Time to restore normal service after dependency recovery |
| Correctness | Duplicate effects, unknown outcomes, reconciliation differences |

Define SLOs around business operations. A low error rate is not enough if the service is returning stale data or leaving transfers unresolved.

## 15. Anti-patterns

- **Retry everything:** repeats permanent failures and amplifies load.
- **No timeout:** threads and connections wait indefinitely.
- **Retry at every layer:** multiplies attempts.
- **Circuit breaker as a fix:** hides an unresolved capacity or dependency issue.
- **Unbounded bulkhead queue:** stores overload in memory.
- **Unsafe fallback:** makes a financial decision with missing authoritative data.
- **Liveness cascade:** restarts every pod because a shared dependency is down.
- **No idempotency:** retries create duplicate debits or credits.
- **No recovery test:** assume a breaker closes and the system recovers correctly.
- **Static thresholds without measurement:** tune resilience based on guesses rather than traffic and latency distributions.

## 16. Architecture decision record exercise

Create an ADR for resilience policies in a banking payment platform.

Include:
- Criticality and dependency map.
- End-to-end deadline and per-hop timeout budgets.
- Retryable versus non-retryable failures.
- Idempotency and unknown-outcome strategy.
- Circuit breaker thresholds and state behavior.
- Bulkhead and connection-pool limits.
- Rate-limit and load-shedding policy.
- Fallback behavior approved by business/risk owners.
- Metrics, alerts, and recovery runbooks.
- Fault-injection and load-test evidence.

## 17. Hands-on exercises

1. Add Resilience4j circuit breaker around a mock downstream service.
2. Configure bounded retry with exponential backoff and jitter.
3. Compare circuit breaker behavior with and without retry.
4. Add a semaphore bulkhead and test concurrency rejection.
5. Add a TimeLimiter to an asynchronous call and inspect cancellation behavior.
6. Configure a rate limiter for a simulated partner API.
7. Propagate a request deadline through a two-service call chain.
8. Simulate a timeout after a payment command was accepted and verify idempotent reconciliation.
9. Add Micrometer metrics and inspect breaker, retry, and bulkhead behavior.
10. Run a fault-injection test and document recovery time and user-visible behavior.

## 18. Architect-level interview questions

1. What is the difference between resilience and fault tolerance?
2. Explain circuit breaker states and configuration parameters.
3. How is a circuit breaker different from retry?
4. Why are timeouts essential in microservices?
5. How do you choose retryable exceptions and HTTP statuses?
6. What is retry amplification and how do you prevent it?
7. Explain bulkhead isolation and its implementation options.
8. How do rate limiting and load shedding differ?
9. What makes a fallback safe or unsafe in banking?
10. Does a TimeLimiter guarantee cancellation of the underlying task?
11. How would you protect a payment service when fraud scoring is slow?
12. How do you handle an unknown payment outcome after a timeout?
13. Where should resilience policies live: client, gateway, service, or mesh?
14. How do you test resilience without creating production risk?
15. Which metrics indicate a cascading failure?

## 19. Suggested interview answer

**Question: A downstream fraud service becomes slow during peak payment traffic. How would you protect the payment platform?**

“I would first establish an end-to-end request deadline and allocate a smaller budget to the fraud dependency. I would use bounded connection and concurrency limits so slow fraud calls cannot consume all payment-service capacity. A circuit breaker would stop repeated calls after a measured failure or slow-call threshold, while bounded retries with backoff and jitter would be used only for transient failures and only within the remaining deadline.

The most important point is the business fallback. I would not automatically approve a payment because fraud scoring timed out. The risk and product policy must define whether to decline, hold for review, or use an approved alternate decision path. For any timed-out payment command, I would preserve idempotency and reconcile the operation outcome rather than submit a duplicate.

I would monitor fraud latency, timeout rate, breaker state, bulkhead rejections, payment p95/p99 latency, and the number of payments held or awaiting review. I would test the scenario under peak load and verify that recovery does not cause a retry storm.”

## 20. Completion criteria

- [ ] Dependency failure modes and criticality are documented.
- [ ] End-to-end deadlines and per-hop timeouts are configured.
- [ ] Retry rules are bounded and safe for the operation.
- [ ] Idempotency and unknown-outcome handling protect financial commands.
- [ ] Circuit breaker thresholds are based on observed traffic.
- [ ] Bulkheads and queues have explicit limits.
- [ ] Rate limiting and load shedding protect critical capacity.
- [ ] Fallback behavior is approved and preserves business correctness.
- [ ] Metrics and alerts expose degradation and recovery.
- [ ] Fault-injection tests demonstrate safe behavior.
