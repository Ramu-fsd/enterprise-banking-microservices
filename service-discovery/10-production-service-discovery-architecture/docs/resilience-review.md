# Resilience design review

For every synchronous dependency, document:
- connect and response timeout
- concurrency limit / bulkhead
- retry count, backoff and jitter
- idempotency requirements
- circuit-breaker threshold and open duration
- fallback or controlled failure behavior
- telemetry and alert
- owner and runbook

For financial writes, retries must not create duplicate transactions. Use idempotency keys, durable transaction state and reconciliation. Do not retry non-idempotent operations blindly.
