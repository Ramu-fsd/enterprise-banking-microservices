# Resilience and Fault Tolerance - Architecture Review Checklist

## Failure model
- [ ] Critical dependencies and failure modes are documented.
- [ ] Business rejections are distinguished from transient technical failures.
- [ ] Unknown outcomes are considered for commands that may have been accepted.
- [ ] Cascading-failure paths are identified.

## Timeouts and retries
- [ ] Every remote call has explicit connection and response timeouts.
- [ ] An end-to-end deadline is defined and propagated where supported.
- [ ] Per-hop budgets fit within the caller's remaining deadline.
- [ ] Retryable failures are explicitly allow-listed.
- [ ] Retry attempts and total retry budget are bounded.
- [ ] Backoff and jitter are used where appropriate.
- [ ] Retries are not duplicated across every layer.
- [ ] Financial commands use idempotency and unknown-outcome reconciliation.

## Circuit breaker and isolation
- [ ] Circuit breaker thresholds and sliding window are justified by measurements.
- [ ] CLOSED, OPEN, and HALF_OPEN behavior is understood.
- [ ] Bulkheads isolate critical dependency/resource pools.
- [ ] Concurrency and queue sizes are bounded.
- [ ] Rate limits use trusted caller identities.
- [ ] Load shedding preserves capacity for critical operations.

## Fallback and business correctness
- [ ] Fallback behavior is explicit for each critical dependency.
- [ ] Financial decisions are not made using unapproved fallback data.
- [ ] Stale read data is labeled and not used for unsafe write decisions.
- [ ] Optional side effects can be durably deferred where appropriate.
- [ ] Errors are not silently converted into misleading success responses.

## Spring Boot / Resilience4j
- [ ] Dependency versions align with the application's Spring Boot release.
- [ ] Annotation/proxy behavior and fallback signatures are tested.
- [ ] TimeLimiter cancellation assumptions are verified.
- [ ] Metrics are exported and observable.
- [ ] Retry, breaker, timeout, and bulkhead policies are coordinated.

## Testing and operations
- [ ] Latency, 5xx, connection reset, and dependency outage tests are performed.
- [ ] Pool exhaustion and concurrency rejection are tested.
- [ ] Recovery does not create a retry storm.
- [ ] Circuit breaker state, retry attempts, and bulkhead rejections are monitored.
- [ ] p95/p99 latency and business outcome SLOs are defined.
- [ ] Runbooks cover degraded mode, recovery, and unknown financial outcomes.
