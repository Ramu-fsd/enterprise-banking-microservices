# Service Discovery in Microservices

A hands-on Java 21 and Spring Boot learning repository covering service registration, discovery, client-side load balancing, API Gateway, security, service-to-service communication, health checks, monitoring, and production architecture.

The examples use banking and fintech scenarios to connect implementation details with real-world architecture decisions.

## Author

**Ramu Boya**

- GitHub: https://github.com/ramu-fsd
- LinkedIn: https://www.linkedin.com/in/ramuboya

## Learning Objectives

By completing these modules, you will understand how to:

- Register and discover microservices dynamically.
- Use Eureka for service registration and discovery.
- Run multiple service instances and distribute requests.
- Handle service failures with timeouts and controlled error responses.
- Route external requests through Spring Cloud Gateway.
- Implement gateway filters and correlation IDs.
- Secure APIs using JWT, OAuth2 scopes, and role-based authorization.
- Secure internal service communication using mutual TLS (mTLS).
- Expose health, metrics, and monitoring endpoints.
- Explain a production-grade service discovery architecture for a banking application.

## Technology Stack

| Technology | Version / Usage |
|---|---|
| Java | 21 |
| Spring Boot | 4.1.2 |
| Spring Cloud | 2025.1.4 |
| Spring Cloud Netflix Eureka | Service registry and discovery |
| Spring Cloud Gateway | API routing and filters |
| Spring Security | JWT and OAuth2 resource-server security |
| Spring Boot Actuator | Health and application metrics |
| Prometheus | Metrics collection |
| Grafana | Metrics visualization |
| Docker Compose | Local monitoring stack |
| Maven | Build and dependency management |

> Individual modules may use only the dependencies required for that exercise. Check each module's README and `pom.xml` before running it.

## Repository Structure

```text
service-discovery/
├── README.md
├── .gitignore
│
├── 01-eureka-server-and-clients/
│   ├── eureka-server/
│   ├── customer-service/
│   └── payment-service/
│
├── 02-multiple-instances-load-balancing/
│
├── 03-failure-handling-resilience/
│
├── 04-api-gateway/
│
├── 05-gateway-filters/
│
├── 06-gateway-jwt-security/
│
├── 07-oauth2-scopes-role-based-authorization/
│
├── 08-service-to-service-communication/
│
├── 09-health-checks-and-monitoring/
│
└── 10-production-service-discovery-architecture/
```

Each numbered folder is a focused learning module. Some modules contain multiple independent Spring Boot applications; run them from their own application directories.

## Learning Roadmap

| Section | Topic | What You Will Learn |
|---|---|---|
| 01 | Eureka Server and Clients | Service registration, discovery, and logical service names |
| 02 | Multiple Instances and Load Balancing | Instance registration and client-side request distribution |
| 03 | Failure Handling and Resilience | Timeouts, simulated failures, and controlled error handling |
| 04 | API Gateway | Centralized routing with Spring Cloud Gateway |
| 05 | Gateway Filters | Global filters, correlation IDs, and request tracing basics |
| 06 | Gateway JWT Security | JWT validation at the gateway |
| 07 | OAuth2 Scopes and Role-Based Authorization | Scope- and role-based endpoint authorization |
| 08 | Service-to-Service Communication | Mutual TLS, certificates, truststores, and secure internal calls |
| 09 | Health Checks and Monitoring | Actuator, liveness/readiness, Prometheus, and Grafana |
| 10 | Production Service Discovery Architecture | Banking architecture, security, NFRs, operations, and design decisions |

## Prerequisites

Install the following before running the examples:

- JDK 21
- Maven 3.9+
- Git
- IntelliJ IDEA or another Java IDE
- Docker Desktop (required for the monitoring module)
- PowerShell (some helper scripts are written for Windows)

Verify your local setup:

```powershell
java -version
mvn -version
git --version
docker --version
```

## How to Run the Modules

1. Clone the repository:

   ```powershell
   git clone https://github.com/ramu-fsd/service-discovery.git
   cd service-discovery
   ```

2. Open the required numbered module in IntelliJ IDEA.

3. Read that module's README for application startup order, ports, configuration, and test scenarios.

4. From each Spring Boot application's directory, build it:

   ```powershell
   mvn clean verify
   ```

5. Start each application in a separate terminal, using the command documented by that module. A typical command is:

   ```powershell
   mvn spring-boot:run
   ```

6. Use the module's sample `curl.exe` or PowerShell commands to exercise the endpoints.

> Do not start every application at once without checking port assignments. Several modules reuse common local ports such as 8080, 8081, 8082, and 8761. Run one module at a time unless its README explicitly describes a multi-module setup.

## Typical Service Discovery Flow

```mermaid
flowchart TD
    Client[Client / API Gateway] -->|Request to logical service name| LB[Client-side Load Balancer]
    LB --> Registry[Eureka Service Registry]
    Registry -->|Available service instances| LB
    LB -->|Forward request to selected instance| Service[Target Microservice]
    Service -->|Register / renew heartbeat| Registry
```

1. A service starts and registers its instance details with Eureka.
2. Eureka maintains the registry of available service instances.
3. A client or load balancer resolves the logical service name.
4. The load balancer selects an available instance.
5. The request is sent to that instance.
6. Services renew their registration through heartbeats; unhealthy or unavailable instances are eventually removed according to registry behavior and configuration.

## Banking / Fintech Example

The examples use a simplified banking domain:

- **Customer Service** manages customer information.
- **Payment Service** handles payment-related operations.
- **API Gateway** provides a single entry point for external clients.
- **Eureka Server** maintains service-instance registration.
- **Security components** validate caller identity and authorization.
- **Monitoring components** expose application health and operational metrics.

A production banking platform would also require domain-specific controls such as transaction idempotency, audit trails, encryption, secrets management, network policies, capacity planning, and disaster recovery. These concerns should be designed and validated in addition to service discovery.

## Important Architecture Considerations

### Service discovery is not resilience

Discovering an instance does not guarantee that it can successfully process a request. Production services still need:

- Connection and response timeouts
- Carefully bounded retries
- Circuit breakers
- Bulkheads and concurrency limits
- Graceful degradation where appropriate
- Idempotency for retryable operations

### Security

- Use an enterprise identity provider and managed signing keys for production JWT validation.
- Validate issuer, audience, expiry, and required scopes/roles.
- Enforce authorization in backend services as well as at the gateway.
- Use mTLS where service identity and encrypted service-to-service transport are required.
- Store private keys, passwords, and certificates securely; define rotation and revocation procedures.
- Never commit real credentials, private keys, or generated local certificates.

### Observability

Monitor more than whether an application is running. Useful operational signals include:

- Request rate, error rate, and latency percentiles
- JVM heap, garbage collection, and thread utilization
- Connection-pool and downstream dependency health
- Service registration and discovery errors
- Gateway 4xx/5xx responses
- Distributed trace and correlation identifiers

Define SLIs and SLOs based on customer-visible behavior and business criticality.

### Deployment

The production architecture module discusses deployment concepts for OpenShift on AWS (ROSA). Actual ingress, load-balancer, gateway, and cluster networking paths depend on the platform configuration; treat the diagram as a logical reference, not a mandatory topology.

## Testing Strategy

For each executable module:

- Run unit tests with `mvn test`.
- Run the full Maven verification lifecycle with `mvn clean verify`.
- Verify health endpoints and expected HTTP status codes.
- Test service registration and discovery.
- Test behavior when a downstream service is slow or unavailable.
- Test missing, invalid, expired, and insufficiently privileged tokens where security is included.
- Confirm that sensitive configuration and generated certificates are not tracked by Git.

For multi-application modules, start the applications in the order documented in the module README and stop them after testing.

## Git Workflow

Run these commands from the `service-discovery` repository root:

```powershell
git status
git add .
git commit -m "feat: add service discovery learning modules"
git push origin main
```

If the repository is already part of a parent Git repository, use the existing repository and do not run `git init` inside this folder.

## .gitignore Guidance

Keep one `.gitignore` at the `service-discovery` repository root. It should ignore generated build output, IDE metadata, logs, local environment files, and generated certificates/keystores.

Do not commit:

- `target/`
- IDE-specific workspace files
- `.env` files containing local secrets
- Private keys, truststores, keystores, and generated certificates
- Local database, container, or monitoring data

A root-level `.gitignore` is sufficient for the numbered modules unless a particular module has a special reason to add more ignore rules.

## Suggested Interview Discussion Topics

Use the modules to prepare clear explanations for:

1. Why is service discovery needed in a dynamic microservices environment?
2. How does Eureka registration and heartbeat renewal work?
3. What is the difference between service discovery and client-side load balancing?
4. What happens when a registered service instance becomes unavailable?
5. Why introduce an API Gateway instead of exposing every service?
6. What responsibilities belong at the gateway and what must remain in backend services?
7. How do JWT scopes differ from roles?
8. How does mTLS authenticate both sides of a service connection?
9. What is the difference between liveness and readiness probes?
10. Which SLIs and SLOs would you define for a payment API?
11. How would you deploy and operate this architecture on OpenShift on AWS?
12. What additional resilience patterns are required beyond service discovery?

## Learning Approach

Recommended sequence:

1. Read the concept and architecture notes.
2. Inspect the configuration and source code.
3. Run the applications locally.
4. Execute the documented success and failure scenarios.
5. Modify one configuration at a time and observe the behavior.
6. Review the tests and add your own edge cases.
7. Explain the design trade-offs as if presenting an architecture review.

The goal is not just to make the applications run. It is to understand the runtime behavior, failure modes, security boundaries, operational requirements, and trade-offs behind a production microservices platform.

## License

This repository is licensed under the MIT License. See [LICENSE](LICENSE).
