# Observability concepts

## Metrics, logs and traces

- Metrics are numeric time-series signals: request rate, error rate, latency, JVM memory, thread counts.
- Logs are timestamped event records with contextual details such as correlation IDs.
- Traces represent a request's path across components using trace and span identifiers.

## Health endpoint semantics

- Liveness answers whether the process should be restarted.
- Readiness answers whether the instance should receive traffic.
- Startup probes can protect slow-starting applications from premature liveness failures.

Do not make liveness depend on every remote dependency: a database outage could otherwise cause restart storms.

## Useful service signals

- Traffic: requests/second, throughput
- Errors: 4xx/5xx rates and business failure rates
- Latency: p50, p95, p99
- Saturation: CPU, heap, GC pauses, thread pools, connection pools, queue depth
