# Observability and Operations

## Golden signals
- Availability: Config Server and Vault request success.
- Latency: config fetch, Git resolution, Vault request, refresh propagation.
- Traffic: request rates and refresh event volumes.
- Errors: 4xx/5xx, authentication failures, Git failures, broker errors, lease renewal failures.
- Saturation: CPU, memory, JVM heap, GC pauses, threads, connection pools, broker queues.

## Useful dashboards
- Config Server health, replicas, request latency and error ratio.
- Client bootstrap failures and configuration fetch latency.
- Refresh event publication/consumption and propagation time.
- Vault token/lease renewal and auth failure rates.
- Git provider availability and repository fetch latency.
- Change history: commit, approver, pipeline run, rollout and refresh timestamp.

## Logging rules
Log application name, environment, config commit/label, event ID, correlation ID, and outcome where safe. Never log secret values, Authorization headers, private keys, or full environment dumps.
