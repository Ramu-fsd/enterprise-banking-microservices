# API Gateway — Enterprise Banking Microservices

A structured learning and implementation repository for API Gateway patterns in enterprise and banking microservices.

## Objectives

- Understand gateway responsibilities and the boundary between edge concerns and business services.
- Implement routing, predicates, filters, authentication integration and resilience.
- Explore rate limiting, throttling, request validation, observability and security.
- Design highly available gateways for cloud and Kubernetes/OpenShift deployments.
- Practice production trade-offs through Java 21, Spring Boot and Spring Cloud Gateway examples.

## Recommended technology baseline

- Java 21
- Spring Boot 3.x
- Spring Cloud Gateway (choose a Spring Cloud release train compatible with the selected Spring Boot version)
- Spring Security OAuth2 Resource Server for JWT validation
- Redis for distributed rate limiting where appropriate
- Micrometer / Prometheus for metrics
- Docker Compose for local dependencies
- Kubernetes / OpenShift concepts for deployment

> Pin compatible Spring Boot and Spring Cloud versions together. Do not copy version numbers from unrelated projects without checking the Spring compatibility matrix.

## Repository structure

```text
api-gateway/
├── README.md
├── 01-fundamentals-architecture/
├── 02-spring-cloud-gateway-basics/
├── 03-routing-predicates-and-filters/
├── 04-authentication-jwt-and-oauth2/
├── 05-rate-limiting-throttling-and-quotas/
├── 06-resilience-timeouts-retries-and-circuit-breakers/
├── 07-load-balancing-service-discovery/
├── 08-security-mtls-cors-and-request-hardening/
├── 09-observability-logging-metrics-and-tracing/
├── 10-performance-and-high-availability/
├── 11-kubernetes-openshift-and-cloud-deployment/
├── 12-production-banking-api-gateway/
└── 13-testing-versioning-and-governance/
```

## Learning roadmap

| Folder | Focus |
|---|---|
| `01-fundamentals-architecture` | Gateway role, north-south traffic, topology, trade-offs and banking reference architecture |
| `02-spring-cloud-gateway-basics` | Build a Java 21 / Spring Cloud Gateway application |
| `03-routing-predicates-and-filters` | Path/header/method predicates, global and route filters |
| `04-authentication-jwt-and-oauth2` | JWT validation, OAuth2 resource server, identity propagation |
| `05-rate-limiting-throttling-and-quotas` | Redis-backed rate limiting, client quotas and burst control |
| `06-resilience-timeouts-retries-and-circuit-breakers` | Timeouts, retries, circuit breakers, bulkheads and fallback |
| `07-load-balancing-service-discovery` | Service discovery, load balancing and upstream health |
| `08-security-mtls-cors-and-request-hardening` | TLS/mTLS, trusted headers, CORS and request limits |
| `09-observability-logging-metrics-and-tracing` | Correlation IDs, structured logs, metrics and distributed tracing |
| `10-performance-and-high-availability` | Capacity, connection pools, backpressure and multi-zone design |
| `11-kubernetes-openshift-and-cloud-deployment` | Deployment on Kubernetes/ROSA/OpenShift and AWS ingress patterns |
| `12-production-banking-api-gateway` | End-to-end banking gateway architecture and operational runbooks |
| `13-testing-versioning-and-governance` | Contract tests, route governance, API versioning and safe rollout |

## Suggested progression

Complete each numbered folder in order. Keep each project self-contained. Place repository-wide `.gitignore` and `LICENSE` at this parent folder only; do not duplicate them inside every nested project.

## Author

**Ramu Boya**

- GitHub: https://github.com/ramu-fsd
- LinkedIn: https://www.linkedin.com/in/ramuboya
