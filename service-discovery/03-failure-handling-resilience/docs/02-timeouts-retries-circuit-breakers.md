# Timeouts, retries and circuit breakers

- **Timeout:** bounds how long a caller waits. Use an end-to-end deadline and allocate a sensible budget across downstream calls.
- **Retry:** retry only transient failures, with a small retry budget, exponential backoff and jitter. Avoid retry storms. Protect non-idempotent operations with durable idempotency.
- **Circuit breaker:** tracks failures and temporarily stops calls to a failing dependency. Common states are closed, open and half-open. Fallbacks must be semantically safe.
- **Bulkhead:** isolates resource pools or concurrency so one slow dependency cannot consume all resources used by unrelated operations.

These patterns complement service discovery; they do not replace it.
