# NFR, SLO and Capacity Planning Matrix

These are **illustrative starting targets**, not industry guarantees. Agree targets with product, risk, operations, and platform teams, then validate with production-like load tests.

| Dimension | Example target | Measurement / design response |
|---|---|---|
| Availability | 99.95% monthly for read APIs | Successful eligible requests / eligible requests; exclude agreed client errors |
| Gateway latency | p95 <= 100 ms; p99 <= 250 ms excluding downstream business time | Gateway ingress-to-egress histogram |
| End-to-end latency | Define per journey; e.g. account inquiry p95 <= 500 ms | Trace spans across gateway and service |
| Throughput | Workload-specific; model normal, peak, and burst TPS | Load test with realistic token validation and payload sizes |
| Error rate | < 0.1% gateway-originated 5xx under steady state | Separate gateway failures from downstream and client errors |
| Scalability | Horizontal scale without session affinity | Stateless pods, HPA, load test scale-out/scale-in |
| Recovery | Example gateway RTO 15 minutes; validate business RTO separately | AZ and region failover exercise |
| Security | 100% protected routes require valid token and TLS | Negative tests, policy-as-code, audit |
| Observability | Correlation ID on 100% of accepted requests | Logs, metrics, traces; verify propagation |
| Resilience | No unbounded retries or queues | Deadline, retry budget, circuit breaker, bulkhead |
| Data protection | No secrets or full credentials in logs | Automated log scanning and review |
| Change safety | Canary/rolling deployment with rollback path | Progressive delivery and health gates |

## Capacity estimation worksheet

For each route group, record:

- Average TPS, peak TPS, burst duration, and expected growth.
- Average and p95 request/response payload sizes.
- Number of gateway replicas and measured sustainable RPS per pod at the target latency.
- CPU and memory per pod at steady state and peak.
- Downstream connection pool limits and maximum in-flight requests.
- JWT/JWKS cache behavior and identity-provider dependency.
- Redis operations per request and expected key cardinality.
- TLS handshake reuse, keep-alive, and connection churn.
- Headroom for one replica or one AZ unavailable.

### First-pass formulas

- `peak_RPS = peak_TPS` when one API request represents one business transaction; otherwise derive requests per transaction.
- `required_pods = ceil(peak_RPS / tested_sustainable_RPS_per_pod)`.
- `planned_pods = required_pods + failure_headroom`; validate against AZ distribution and HPA maximum.
- `in_flight_requests ≈ arrival_rate_per_second × average_service_time_seconds` (Little's Law).
- `network_bytes_per_second ≈ RPS × (average_request_bytes + average_response_bytes)`.

Do not size from CPU alone. Validate tail latency, connection pools, GC, TLS, Redis, and downstream saturation under load.

## Load-test scenarios

1. Steady state at expected average load for 30–60 minutes.
2. Peak load and 2x burst for a controlled interval.
3. Sudden ramp and flash crowd.
4. One gateway pod lost during peak.
5. One AZ unavailable.
6. Redis slow/unavailable.
7. JWKS/IdP slow or unreachable with cached keys.
8. One downstream service slow, then failing.
9. Large but valid payloads and rejected oversized payloads.
10. Long soak to identify memory, connection, and queue leaks.
