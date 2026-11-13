# Service Discovery 1.9 – Health Checks, Monitoring and Observability

Java 21 / Spring Boot 4.1.2 / Spring Cloud 2025.1.4 learning project demonstrating health endpoints, Prometheus metrics, and a Grafana dashboard for a small Eureka-based banking microservices setup.

## Learning objectives

- Use Spring Boot Actuator health and info endpoints
- Understand liveness and readiness probes
- Expose Prometheus metrics
- Scrape application metrics using Prometheus
- Visualize service health and request metrics in Grafana
- Distinguish monitoring, logging and distributed tracing
- Understand SLIs, SLOs and alerting basics

## Architecture

```mermaid
flowchart LR
    Client[API Client] --> GW[API Gateway :8080]
    GW --> C[Customer Service :8081]
    GW --> P[Payment Service :8082]
    C -. register .-> E[Eureka :8761]
    P -. register .-> E
    Prom[Prometheus :9090] -->|scrape /actuator/prometheus| GW
    Prom --> C
    Prom --> P
    Grafana[Grafana :3000] --> Prom
```

## Project structure

```text
service-discovery-09-health-monitoring-observability/
├── eureka-server/
├── customer-service/
├── payment-service/
├── api-gateway/
├── monitoring/
│   ├── docker-compose.yml
│   ├── prometheus/prometheus.yml
│   └── grafana/provisioning/datasources/prometheus.yml
├── docs/
│   ├── observability-concepts.md
│   └── slis-slos-alerting.md
├── README.md
├── LICENSE
└── .gitignore
```

## Prerequisites

- JDK 21
- Maven 3.9+
- Docker Desktop with Docker Compose
- PowerShell

## Run the applications

Start Eureka, Customer Service, Payment Service and API Gateway in four terminals.

```powershell
cd eureka-server
mvn spring-boot:run
```

```powershell
cd customer-service
mvn spring-boot:run
```

```powershell
cd payment-service
mvn spring-boot:run
```

```powershell
cd api-gateway
mvn spring-boot:run
```

Wait for the services to register at `http://localhost:8761`.

## Check health endpoints

```powershell
curl.exe http://localhost:8081/actuator/health
curl.exe http://localhost:8082/actuator/health
curl.exe http://localhost:8080/actuator/health
```

Spring Boot Actuator exposes liveness and readiness health groups in this project:

```powershell
curl.exe http://localhost:8081/actuator/health/liveness
curl.exe http://localhost:8081/actuator/health/readiness
```

## Start Prometheus and Grafana

From the `monitoring` directory:

```powershell
docker compose up -d
```

Open:
- Prometheus: `http://localhost:9090`
- Grafana: `http://localhost:3000`

Grafana local lab login:
- Username: `admin`
- Password: `admin`

Change the password when prompted. These credentials are for a local lab only.

Prometheus is configured to scrape:
- Customer Service at `host.docker.internal:8081`
- Payment Service at `host.docker.internal:8082`
- API Gateway at `host.docker.internal:8080`

Prometheus target status: open `http://localhost:9090/targets` and check that each target is `UP`.

## Generate traffic

```powershell
1..20 | ForEach-Object {
    curl.exe -s http://localhost:8080/api/customers/CUST-MON-1001 | Out-Null
    curl.exe -s http://localhost:8080/api/payments/PAY-MON-1001 | Out-Null
}
```

For a simple payment API traffic sample, the endpoint returns a static example response; it does not create a financial transaction.

## Useful Prometheus queries

Request rate (requests per second), grouped by URI:

```promql
sum by (uri) (rate(http_server_requests_seconds_count[5m]))
```

95th percentile HTTP server request latency:

```promql
histogram_quantile(
  0.95,
  sum by (le, uri) (rate(http_server_requests_seconds_bucket[5m]))
)
```

JVM heap used:

```promql
sum by (instance) (jvm_memory_used_bytes{area="heap"})
```

HTTP 5xx rate:

```promql
sum(rate(http_server_requests_seconds_count{status=~"5.."}[5m]))
```

## Observability pillars

- **Metrics:** numeric time-series data, such as request rate, error rate, latency and JVM memory.
- **Logs:** timestamped event records with context such as correlation IDs.
- **Traces:** end-to-end request paths across services, represented by trace and span IDs.

Use all three together to investigate production incidents.

## Production considerations

- Do not expose all Actuator endpoints publicly. Restrict access with network policies and authentication.
- Keep Prometheus and Grafana internal; configure authentication and TLS for real environments.
- Use readiness to decide whether an instance should receive traffic and liveness to detect a process that needs restart. Avoid putting every remote dependency in liveness checks.
- Add business metrics such as payment acceptance/rejection counts, but never expose account numbers, card data, tokens or personal information as metric labels.
- Control metric cardinality. Avoid IDs such as customerId, paymentId, traceId as labels.
- Set alert thresholds based on SLOs and error budgets rather than arbitrary CPU-only thresholds.
- Configure retention, storage capacity, backups and access controls for monitoring systems.
- Add distributed tracing with OpenTelemetry and a trace backend in a later exercise.
- Define ownership and incident runbooks for each alert.

## Build

Run in each Maven module:

```powershell
mvn clean test
```

## Git commit

From the `service-discovery` repository root:

```powershell
git add .
git commit -m "feat: add actuator prometheus and grafana observability"
```

## Next

Create a production-style service discovery architecture with deployment, security, observability, resilience and operational design views.
