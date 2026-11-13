# Failure-mode test plan

| Scenario | How to trigger | Expected learning |
|---|---|---|
| Normal response | no query parameters | request reaches service |
| Slow downstream | `?delayMs=4000` | gateway response timeout |
| Downstream 503 | `?fail=true` | configured retry applies to GET |
| Circuit open | repeat failing requests | calls eventually short-circuit |
| Recovery | wait beyond open-state duration and send healthy requests | HALF_OPEN probes then CLOSED |
| Customer slow response | `/api/customers/2001?delayMs=4000` | customer route timeout |

Observe gateway logs and Actuator health/metrics. The exact circuit transition timing depends on the number of recorded calls and configured sliding window.

## Production extensions

- Add Micrometer observations and export to Prometheus.
- Add dashboards for latency, timeout count, retries, circuit state and fallback count.
- Add bulkheads for expensive or isolated downstream dependencies.
- Add integration tests with controllable downstream stubs.
- Verify cancellation and resource cleanup for timed-out reactive requests.
