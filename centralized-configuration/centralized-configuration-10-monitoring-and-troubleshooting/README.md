# 10 — Monitoring and Troubleshooting

A practical monitoring lab for Spring Cloud Config Server and Config Client using Spring Boot Actuator, Micrometer, Prometheus, and Grafana.

## Learning objectives
- Expose safe health and info endpoints.
- Export application metrics in Prometheus format.
- Build a basic Grafana dashboard for Config Server and client health.
- Troubleshoot Git backend, client startup, profile resolution, and refresh issues.
- Define operational signals for a banking configuration platform.

## Architecture

```mermaid
flowchart LR
  CS[Config Server :8895] --> G[Local Git config repository]
  CL[Account Config Client :8096] --> CS
  PR[Prometheus :9090] -->|scrape /actuator/prometheus| CS
  PR -->|scrape /actuator/prometheus| CL
  GF[Grafana :3000] --> PR
  OP[Operations team] --> GF
```

## Prerequisites
- JDK 21, Maven 3.9+, Git, PowerShell
- Docker Desktop with Docker Compose
- Java 21 / Spring Boot 3.4.4 / Spring Cloud 2024.0.1

## Run

1. Start monitoring services:
   ```powershell
   docker compose up -d
   ```
2. Start Config Server (Terminal 1):
   ```powershell
   .\scripts\run-config-server.ps1
   ```
3. Start Account Config Client (Terminal 2):
   ```powershell
   .\scripts\run-client.ps1
   ```
4. Verify endpoints:
   - Config Server health: `http://localhost:8895/actuator/health`
   - Config Server metrics: `http://localhost:8895/actuator/prometheus`
   - Client health: `http://localhost:8096/actuator/health`
   - Client metrics: `http://localhost:8096/actuator/prometheus`
5. Open Prometheus: `http://localhost:9090`
6. Open Grafana: `http://localhost:3000` (local demo credentials `admin` / `admin`).

Prometheus is preconfigured to scrape both Spring Boot applications. Add Prometheus as a Grafana data source at `http://prometheus:9090`, then import or create a dashboard using JVM, HTTP server, process, and custom application metrics.

## Important security notes
- The demo exposes the Prometheus endpoint on local ports. In production, restrict scrape access to the monitoring network and protect the management interface.
- Do not expose environment, configprops, heapdump, or thread dump endpoints publicly.
- Do not put secrets or sensitive customer/transaction data into metric labels.
- Avoid high-cardinality labels such as account IDs, transaction IDs, request IDs, or raw URLs.

## Troubleshooting workflow
1. Confirm process health and readiness.
2. Check Config Server logs and Git backend connectivity.
3. Verify application name, profile, label, and returned property sources.
4. Check client startup logs for Config Data import failures.
5. Inspect HTTP request latency, error rate, JVM memory, GC, and thread metrics.
6. Correlate with Git, Vault, broker, DNS, and network events.
7. Record the incident timeline, impact, root cause, and corrective actions.

Maven and Docker have not been executed in your Windows environment.
