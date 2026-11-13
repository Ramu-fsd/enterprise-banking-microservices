# 09 — Observability, Logging, Metrics and Distributed Tracing

A practical API Gateway observability lab using Spring Boot Actuator, Micrometer, Prometheus, Grafana, Micrometer Tracing and Zipkin.

## Architecture

```mermaid
flowchart LR
  C[API Client] --> G[Spring Cloud Gateway]
  G --> A[Account Service]
  G --> U[Customer Service]
  G -. trace spans .-> Z[Zipkin :9411]
  A -. trace spans .-> Z
  U -. trace spans .-> Z
  G -->|/actuator/prometheus| P[Prometheus :9090]
  A -->|/actuator/prometheus| P
  U -->|/actuator/prometheus| P
  P --> D[Grafana :3000]
```

## Technology
- Java 21
- Spring Boot 3.4.4
- Spring Cloud 2024.0.1
- Spring Cloud Gateway WebFlux
- Spring Boot Actuator + Micrometer
- Prometheus + Grafana
- Micrometer Tracing + Zipkin

## Start observability infrastructure

From this directory:

```powershell
docker compose up -d
```

Services:
- Prometheus: `http://localhost:9090`
- Grafana: `http://localhost:3000` (default local lab credentials: `admin` / `admin`)
- Zipkin: `http://localhost:9411`

## Build and run applications

```powershell
mvn clean package
```

Start each application in a separate terminal:

```powershell
mvn -pl account-service spring-boot:run
mvn -pl customer-service spring-boot:run
mvn -pl gateway-service -am spring-boot:run
```

## Generate traffic

```powershell
1..20 | ForEach-Object {
  Invoke-RestMethod http://localhost:8080/api/accounts/1001
  Invoke-RestMethod http://localhost:8080/api/customers/2001
}
```

Open Prometheus and query metrics such as:
- `http_server_requests_seconds_count`
- `http_server_requests_seconds_sum`
- `jvm_memory_used_bytes`
- `process_cpu_usage`

Spring Cloud Gateway also exposes gateway metrics when enabled by the relevant actuator integration. Metric names and available tags can vary by dependency version and configuration; inspect `/actuator/prometheus` rather than assuming every metric exists.

Open Zipkin and search for recent traces. A trace should show the gateway and downstream service spans when context propagation and sampling are configured correctly.

## Correlation IDs

The gateway accepts a valid inbound `X-Correlation-Id` or generates one, then forwards it downstream and returns it in the response. In production, validate length/characters and avoid using caller-controlled values as security identities. A correlation ID is for log correlation; a distributed trace ID is managed by tracing instrumentation and is not necessarily the same value.

## Grafana

A starter dashboard JSON is included under `observability/grafana/dashboards/`. Import it in Grafana or provision it using the included configuration. Prometheus is preconfigured as a data source.

## Production guidance

- Define SLIs and SLOs for availability, latency and error rate.
- Use RED metrics for request-driven services: Rate, Errors, Duration.
- Use USE metrics for infrastructure resources: Utilization, Saturation, Errors.
- Monitor p50, p95 and p99 latency, not just averages.
- Keep high-cardinality labels out of metrics (customer ID, account ID, raw URL).
- Redact authorization headers, tokens, cookies and sensitive banking payloads from logs.
- Sample traces thoughtfully; do not assume 100% tracing is affordable at high volume.
- Synchronize clocks and preserve trace context across async messaging boundaries.
- Alert on user-impacting symptoms and SLO burn, not every individual metric fluctuation.

## Exercises

1. Generate traffic and compare request count and latency in Prometheus.
2. Add a deliberate 1-second delay to an endpoint and observe p95 latency.
3. Add a controlled 5xx response and build an error-rate query.
4. Search Zipkin by service name and inspect the gateway-to-service trace.
5. Add a metric for a business operation without exposing customer identifiers as labels.
6. Draft availability and latency SLOs for an account inquiry API.

## Interview checkpoints

- Difference between logs, metrics and traces.
- Correlation ID versus trace ID.
- RED and USE methods.
- Why p95/p99 are more useful than averages for tail latency.
- Metric cardinality and label design.
- Sampling, context propagation and distributed tracing.
- SLIs, SLOs, error budgets and alert fatigue.
