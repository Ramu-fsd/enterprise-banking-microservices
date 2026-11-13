# 14. Observability and Distributed Tracing

## Learning objectives

Design observability for a distributed banking platform so engineers can detect user impact, understand system behavior, trace requests across services and Kafka, and resolve incidents using evidence.

## 1. Monitoring vs observability

Monitoring tells you whether known signals are healthy. Observability helps you investigate why a system behaves in an unexpected way.

The three core telemetry signals are:

- **Metrics:** numeric measurements over time, such as request rate, error rate, latency, CPU, memory, queue lag.
- **Logs:** timestamped records describing events and application behavior.
- **Traces:** a causal view of one request or business operation as it crosses services and infrastructure.

These signals complement each other. A metric can identify a latency spike, a trace can locate the slow dependency, and correlated logs can explain the failure.

## 2. Architecture overview

```text
Users / Channels
      |
      v
WAF / API Gateway
      |
      v
Spring Boot Services --------------------> Databases / Redis
      |                                         |
      +-----------------> Kafka ----------------+
      |
      | metrics + logs + traces
      v
OpenTelemetry SDK / Agent
      |
      v
OpenTelemetry Collector
      |
      +------> Metrics backend (Prometheus)
      |                 |
      |                 v
      |             Grafana
      |
      +------> Trace backend (Jaeger / Tempo / vendor platform)
      |
      +------> Log pipeline / Splunk
                         |
                         v
                  Search, dashboards,
                  alerting and incident response
```

The OpenTelemetry Collector can receive, process, batch, filter, enrich, and export telemetry. It decouples application instrumentation from individual observability backends.

## 3. Metrics: RED and USE

For request-driven services, use the RED method:

- **Rate:** requests per second.
- **Errors:** failed requests or business operations.
- **Duration:** request latency distribution.

For infrastructure and resources, use USE:

- **Utilization:** percentage of resource capacity in use.
- **Saturation:** queued or waiting work.
- **Errors:** resource-level errors.

Useful service metrics:

- Request count by service, route, and outcome.
- Latency histogram (p50, p90, p95, p99).
- HTTP 4xx and 5xx rates.
- JVM heap, allocation, GC pause and thread metrics.
- HikariCP active, idle, pending connections and acquisition time.
- Kafka consumer lag, processing duration and rebalance count.
- Redis latency, hit ratio, evictions and connection errors.
- Kubernetes/OCP pod restarts, CPU throttling, memory working set and readiness.

Prefer histograms for aggregatable latency percentiles. Avoid calculating global percentiles by averaging per-instance p95 values.

## 4. Logs: structured logging

Prefer structured JSON logs over unstructured text. Include useful fields:

```json
{
  "timestamp": "2026-11-07T10:15:30.123Z",
  "level": "INFO",
  "service": "payment-service",
  "environment": "production",
  "traceId": "4bf92f3577b34da6a3ce929d0e0e4736",
  "spanId": "00f067aa0ba902b7",
  "correlationId": "pay-req-78231",
  "event": "payment.authorized",
  "paymentReference": "masked-reference",
  "outcome": "SUCCESS"
}
```

Guidelines:

- Use consistent field names and timestamp formats.
- Include service name, environment, version, trace ID and relevant business correlation ID.
- Log meaningful state transitions and failures, not every line of execution.
- Use appropriate log levels and avoid noisy stack traces for expected validation errors.
- Never log passwords, access tokens, secret values, full payment credentials, or unnecessary PII.
- Define retention, access control, masking, and deletion policies.

## 5. Correlation IDs and trace context

A correlation ID is useful for following a business operation across logs and systems. A trace ID identifies a distributed trace; each operation within it is represented by a span.

Do not confuse them:

- Correlation ID: business or request-level identifier, often generated at the edge.
- Trace ID: distributed tracing identifier propagated using W3C Trace Context.
- Span ID: identifier for an individual operation in a trace.

Accept externally supplied correlation IDs only after validation and length/character limits. Do not blindly trust arbitrary inbound trace baggage or place sensitive data in baggage.

## 6. Distributed tracing with OpenTelemetry

OpenTelemetry (OTel) provides vendor-neutral APIs, SDKs, semantic conventions, and collection components for telemetry.

A trace consists of spans. A span typically records:

- Operation name and start/end time.
- Parent-child relationship.
- Attributes such as service, route, dependency, and outcome.
- Events and exception information.
- Status and links to related spans.

Example synchronous trace:

```text
POST /payments                         420 ms
  API Gateway                           12 ms
  payment-service                      360 ms
    validate-request                    18 ms
    fraud-service                       95 ms
    account-service                    110 ms
    payment-db                          90 ms
```

Use automatic instrumentation where suitable, then add manual spans around important business operations. Avoid high-cardinality or sensitive span attributes.

## 7. Spring Boot instrumentation

For Spring Boot applications, use the supported OpenTelemetry or Micrometer-based instrumentation approach selected by the platform. Keep versions aligned with the Spring Boot and observability stack.

Illustrative dependencies vary by chosen instrumentation distribution and version. A common Micrometer observation approach uses Spring Boot Actuator and a tracing bridge/exporter appropriate to the selected backend.

Example application properties (illustrative; exporter endpoint and dependency must match your chosen stack):

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      probes:
        enabled: true
  tracing:
    sampling:
      probability: 0.10
```

A sampling probability of `0.10` is only an example. Choose head/tail sampling and rates based on traffic, cost, diagnostic needs, and compliance. Consider always retaining error traces or high-value business traces through a supported tail-sampling policy.

Do not expose sensitive actuator endpoints publicly. Protect operational endpoints with network controls and authentication.

## 8. Kafka trace propagation

A Kafka message crosses an asynchronous boundary. Propagate trace context in message headers so producer and consumer activity can be correlated.

Conceptual flow:

```text
Payment API span
   |
   v
Kafka producer span
   |
   | message headers: traceparent / tracestate
   v
Kafka topic
   |
   v
Kafka consumer span
   |
   v
Ledger update span
```

Important considerations:

- Use standard W3C Trace Context headers where supported by the instrumentation.
- Ensure producer and consumer instrumentation extracts and injects context.
- For batch processing, use span links where a single parent-child relationship does not accurately represent multiple source messages.
- Do not assume message key equals trace ID.
- Do not put PII or secrets in headers.
- Preserve business correlation IDs separately when needed.
- Account for retries, dead-letter topics, replay, and long processing delays.

## 9. Prometheus and Grafana

Prometheus commonly scrapes metrics endpoints and stores time-series data. Grafana visualizes metrics and can correlate dashboards with logs and traces.

Example PromQL:

```promql
# Request rate over five minutes
sum(rate(http_server_requests_seconds_count[5m]))

# 5xx error ratio
sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m]))
/
sum(rate(http_server_requests_seconds_count[5m]))

# p95 latency from a histogram
histogram_quantile(
  0.95,
  sum by (le) (rate(http_server_requests_seconds_bucket[5m]))
)
```

Metric names and labels depend on instrumentation. Verify the actual exported series before using queries in production.

Dashboard design should answer operational questions quickly:

- Is the service healthy?
- Are customers affected?
- Which route, dependency, region, or version is responsible?
- Is the issue increasing or recovering?
- Is the service approaching a capacity limit?

## 10. Centralized logging with Splunk

A common enterprise pattern is to collect application and platform logs, normalize fields, redact sensitive data, and forward them to Splunk or another log analytics platform.

Recommended fields:

- `timestamp`, `level`, `service`, `environment`, `version`
- `traceId`, `spanId`, `correlationId`
- `event`, `outcome`, `errorCode`
- `region`, `cluster`, `namespace`, `pod`

Use consistent indexes, source types, retention, access controls, and field extraction. Avoid creating indexes or high-cardinality fields without a governance plan.

Illustrative Splunk search:

```spl
index=payments environment=production service=payment-service
| stats count by level, outcome, errorCode
| sort - count
```

Illustrative trace lookup:

```spl
index=payments traceId="4bf92f3577b34da6a3ce929d0e0e4736"
| sort timestamp
```

Field names and index conventions must match the actual Splunk deployment.

## 11. SLIs, SLOs and error budgets

- **SLI:** a measured indicator of service behavior, such as successful payment API requests within a latency threshold.
- **SLO:** a target for an SLI over a defined window.
- **SLA:** an externally committed service agreement, often with business consequences.
- **Error budget:** the allowed unreliability implied by an SLO.

Example (illustrative only):

- SLI: percentage of eligible payment API requests completed successfully within 500 ms.
- SLO: 99.9% over a rolling 30-day window.
- Error budget: 0.1% of eligible requests may miss the target.

Define eligible traffic, exclusions, measurement windows, and dependencies carefully. Do not hide customer-impacting failures by excluding too much traffic.

## 12. Alerting and incident response

Alerts should be actionable and tied to customer impact or a meaningful risk.

Good alert characteristics:

- Clear symptom, affected service, severity, and runbook.
- Threshold or burn-rate logic that avoids noise.
- Ownership and escalation path.
- Links to relevant dashboards, logs, and traces.
- Deduplication and grouping for related failures.

Example incident investigation:

1. An alert indicates payment API p99 latency has breached its SLO.
2. Check request rate, error rate, saturation, and deployment timeline.
3. Filter traces by slow route and identify the slow dependency.
4. Use trace ID and correlation ID to inspect related Splunk logs.
5. Check DB connection pool wait, query latency, Kafka lag, and downstream health.
6. Mitigate safely: rollback, scale, shed load, disable a noncritical feature, or apply a tested fallback.
7. Verify customer impact has recovered.
8. Complete RCA and track preventive actions.

## 13. OpenShift / Kubernetes observability

For OCP/ROSA workloads, combine application telemetry with platform signals:

- Pod restarts, readiness/liveness failures and rollout status.
- CPU requests/limits, throttling, memory and OOM kills.
- HPA desired/current replicas and scaling events.
- Node pressure and scheduling failures.
- Route/Ingress, service, network and storage health.
- Container logs and platform events.

Keep application health endpoints distinct:
- Liveness: should the process be restarted?
- Readiness: should this instance receive traffic?
- Startup: has a slow-starting application completed initialization?

Do not make liveness depend on every downstream system; a temporary database outage should not cause all pods to restart continuously.

## 14. Observability NFRs and design choices

| Area | Design question |
|---|---|
| Coverage | Are all critical services and dependencies instrumented? |
| Latency | How quickly are metrics, logs, and traces searchable? |
| Availability | Can telemetry backends fail without taking down business traffic? |
| Cost | What are ingestion, retention, and cardinality limits? |
| Privacy | Are secrets and sensitive data redacted before export? |
| Sampling | Which traces are sampled, retained, or prioritized? |
| Resilience | Are buffers bounded and exporters protected from backpressure? |
| Operability | Does each critical alert have an owner and runbook? |
| Audit | Are access and retention controls appropriate for regulated data? |

Telemetry should not block request processing indefinitely. Use bounded queues, batching, timeouts, and graceful degradation when exporters are unavailable.

## 15. Hands-on exercises

1. Expose Actuator health and metrics endpoints in a Spring Boot service.
2. Add structured JSON logs with trace and correlation IDs.
3. Instrument a REST request and downstream HTTP call with OpenTelemetry.
4. Propagate trace context through a Kafka producer and consumer.
5. Build a Grafana dashboard for RED metrics and JVM health.
6. Create PromQL queries for request rate, error ratio, and p95/p99 latency.
7. Search correlated logs in Splunk using a trace ID.
8. Define an SLI and SLO for a payment API and calculate its error budget.
9. Simulate a slow database dependency and investigate the trace.
10. Test telemetry-backend unavailability and confirm business traffic remains healthy.

## 16. Architect-level interview questions

1. Explain the difference between monitoring and observability.
2. How do metrics, logs, and traces complement each other during an incident?
3. What are RED and USE methods?
4. Why should you use latency histograms instead of averaging instance-level p95 values?
5. What is the difference between a correlation ID, trace ID, and span ID?
6. How does W3C Trace Context propagate through REST and Kafka?
7. How would you trace an asynchronous payment flow with retries and dead-letter topics?
8. How do you choose trace sampling rates for a high-volume banking system?
9. How would you correlate OpenTelemetry traces with Splunk logs?
10. What is the difference between an SLI, SLO, SLA, and error budget?
11. Why should liveness probes not depend on every downstream dependency?
12. How do you prevent telemetry pipelines from affecting application availability?
13. How would you investigate a sudden p99 latency increase after a deployment?
14. How do you control telemetry cost and high-cardinality metrics?

## 17. Suggested repository structure

```text
14-observability-and-distributed-tracing/
├── README.md
└── observability-production-readiness-checklist.md
```

## Further reading

- OpenTelemetry documentation: https://opentelemetry.io/docs/
- W3C Trace Context: https://www.w3.org/TR/trace-context/
- Prometheus documentation: https://prometheus.io/docs/
- Grafana documentation: https://grafana.com/docs/
- Splunk documentation: https://docs.splunk.com/
- Spring Boot Actuator: https://docs.spring.io/spring-boot/reference/actuator/
