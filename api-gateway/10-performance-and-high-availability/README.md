# 10 — Performance and High Availability

A practical API Gateway module covering latency budgets, connection pooling, reactive capacity, horizontal scaling, multi-AZ deployment, health checks and performance testing.

## Architecture

```mermaid
flowchart TB
  C[Clients] --> DNS[DNS]
  DNS --> EDGE[WAF / ALB]
  EDGE --> G1[Gateway replica A]
  EDGE --> G2[Gateway replica B]
  G1 --> SVC[Internal service endpoints]
  G2 --> SVC
  G1 --> OBS[Metrics / Logs / Traces]
  G2 --> OBS
  SVC --> OBS
```

The gateway tier should be horizontally scalable and preferably stateless. Shared state such as rate-limit counters or distributed sessions belongs in an appropriate shared platform, not in a single gateway process.

## Technology
- Java 21
- Spring Boot 3.4.4
- Spring Cloud 2024.0.1
- Spring Cloud Gateway WebFlux
- Actuator and Micrometer
- Maven multi-module project

## Run the lab

From this directory:

```powershell
mvn clean package
```

Start account-service:

```powershell
mvn -pl account-service spring-boot:run
```

Start the gateway:

```powershell
mvn -pl gateway-service -am spring-boot:run
```

Try:

```powershell
Invoke-RestMethod http://localhost:8080/api/accounts/1001
```

The sample includes a controllable delay endpoint for basic latency experiments:

```powershell
Invoke-RestMethod "http://localhost:8080/api/accounts/1001?delayMs=500"
```

## Performance test scripts

The `scripts` directory contains:
- `smoke-test.ps1`: validates basic route availability.
- `load-test-k6.js`: a k6 starter script for throughput and latency measurements.
- `run-k6.ps1`: runs the k6 script if k6 is installed.

Example:

```powershell
k6 run .\scripts\load-test-k6.js
```

Do not treat a single local laptop run as a production capacity result. Run tests from a separate load-generator host, define realistic traffic mixes, warm up the system, repeat runs and record environment details.

## Performance dimensions

| Dimension | What to measure |
|---|---|
| Latency | p50, p95, p99 end-to-end and per-hop |
| Throughput | requests per second |
| Errors | 4xx/5xx, timeouts, connection failures |
| Saturation | CPU, heap, GC, event-loop pressure, connection pools |
| Network | connect time, TLS handshake, bytes and retransmits |
| Downstream | service and database latency |

## High-availability design

- Run multiple gateway replicas across availability zones.
- Put a health-aware load balancer in front of the gateway.
- Use readiness probes to prevent routing to instances that cannot serve traffic.
- Configure graceful shutdown and connection draining.
- Keep gateway instances stateless where possible.
- Ensure downstream services and shared dependencies are also highly available.
- Test zone loss, instance termination, deployment rollout and dependency failure.
- Avoid a single Redis, registry, telemetry collector or certificate service becoming an unnoticed single point of failure.

## OCP on AWS / ROSA discussion

For an OpenShift deployment, a common pattern is:
- multiple gateway pods managed by a Deployment;
- a ClusterIP Service for internal routing;
- readiness/liveness/startup probes;
- HPA based on CPU and/or appropriate custom metrics;
- topology spread or pod anti-affinity across zones;
- PodDisruptionBudget to protect availability during voluntary disruptions;
- ingress/router or AWS load balancer integration for north-south traffic.

Exact configuration depends on cluster topology, ingress architecture, security requirements and the organization's platform standards. Do not copy generic replica counts or resource limits without load testing.

## Exercises

1. Capture baseline p50/p95/p99 with no artificial delay.
2. Add downstream latency and observe gateway tail latency.
3. Compare one gateway instance with two instances behind a load balancer.
4. Test graceful shutdown while requests are in flight.
5. Define an HPA signal and explain why CPU alone may not represent saturation.
6. Create a multi-AZ failure test plan.
7. Explain the impact of retries on throughput and downstream load.

## Interview checkpoints

- How do you scale an API gateway horizontally?
- What is the difference between readiness and liveness?
- How do connection pools and event-loop threads affect performance?
- Why do p99 latency and tail amplification matter?
- How do you design a multi-AZ gateway tier?
- What should happen during rolling deployment and graceful shutdown?
- How do you capacity-plan using RPS, concurrency and latency?
