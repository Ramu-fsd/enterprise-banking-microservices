# Resilience Patterns in Microservices

A hands-on Java 21 and Spring Boot learning repository covering microservices resilience patterns, including timeouts, retries, circuit breakers, bulkheads, rate limiting, fallback strategies, graceful degradation, and production-grade resilience architecture.

The examples use banking and fintech scenarios to demonstrate how distributed systems handle failures, protect downstream services, maintain availability, and deliver reliable business operations.

## Author

**Ramu Boya**

- GitHub: https://github.com/ramu-fsd
- LinkedIn: https://www.linkedin.com/in/ramuboya

## Learning Objectives

By completing these modules, you will understand how to:

- Implement connection and response timeouts for downstream services.
- Configure retry mechanisms with exponential backoff and jitter.
- Prevent cascading failures using circuit breakers.
- Isolate service resources using bulkhead patterns.
- Protect APIs using rate limiting and throttling.
- Implement fallback mechanisms when dependent services become unavailable.
- Apply graceful degradation to maintain critical business functionality.
- Combine multiple resilience patterns in distributed applications.
- Design production-grade resilience architecture for banking applications.
- Define resilience-related non-functional requirements (NFRs).
- Monitor service failures, latency, retries, and circuit breaker states.

## Technology Stack

| Technology | Version / Usage |
|---|---|
| Java | 21 |
| Spring Boot | 4.1.2 |
| Spring Framework | Dependency Injection and REST APIs |
| Spring Cloud | 2025.1.4 |
| Resilience4j | Circuit Breaker, Retry, Bulkhead, Rate Limiter |
| Spring Boot Actuator | Health checks and application metrics |
| Micrometer | Application metrics |
| Prometheus | Metrics collection |
| Grafana | Metrics visualization |
| Docker Compose | Local infrastructure |
| Maven | Build and dependency management |

> Individual modules may use only the dependencies required for that exercise. Check each module's README and `pom.xml` before running it.

## Repository Structure

```text
resilience-patterns/
├── README.md
├── .gitignore
│
├── 01-timeouts-and-retries/
│
├── 02-circuit-breaker/
│
├── 03-bulkhead/
│
├── 04-rate-limiter/
│
├── 05-fallback-and-graceful-degradation/
│
├── 06-combining-resilience-patterns/
│
└── 07-production-banking-resilience-architecture/
```

Each numbered folder represents a focused learning module. Modules progressively move from individual resilience mechanisms to integrated production-oriented banking architecture.

## Learning Roadmap

| Section | Topic | What You Will Learn |
|---|---|---|
| 01 | Timeouts and Retries | Connection timeout, response timeout, retry policies, exponential backoff, jitter, and retry limits |
| 02 | Circuit Breaker | Closed, Open, Half-Open states, failure thresholds, slow-call detection, and recovery |
| 03 | Bulkhead | Thread-pool isolation, semaphore isolation, concurrency limits, and resource protection |
| 04 | Rate Limiter | Request quotas, token bucket concepts, API throttling, and traffic protection |
| 05 | Fallback and Graceful Degradation | Fallback methods, cached responses, default responses, and degraded service behavior |
| 06 | Combining Resilience Patterns | Combining timeout, retry, circuit breaker, bulkhead, and rate limiter |
| 07 | Production Banking Resilience Architecture | End-to-end banking architecture, security, NFRs, monitoring, failure scenarios, and production design decisions |

## Prerequisites

Install the following before running the examples:

- JDK 21
- Maven 3.9+
- Git
- IntelliJ IDEA or another Java IDE
- Docker Desktop (where required by individual modules)

Verify your local setup:

```powershell
java -version
mvn -version
git --version
docker --version
```

## How to Run the Modules

1. Open the required numbered module in IntelliJ IDEA.
2. Read its README for architecture, application startup order, configuration, ports, and test scenarios.
3. Build the application:

   ```powershell
   mvn clean verify
   ```

4. Start the Spring Boot application:

   ```powershell
   mvn spring-boot:run
   ```

5. Execute the documented API requests using `curl.exe` or PowerShell.
6. Simulate downstream failures, latency, traffic spikes, and service unavailability.
7. Observe the resilience behavior through application logs, metrics, and monitoring dashboards.

> Some modules may contain multiple Spring Boot applications. Check their individual README files before starting the applications.

## Understanding Microservices Resilience

In a distributed microservices architecture, services communicate over networks and depend on other services, databases, messaging systems, and external providers.

A failure in one service can affect multiple dependent services if appropriate resilience mechanisms are not implemented.

Typical failure scenarios include:

- Downstream services responding slowly.
- Database connection pool exhaustion.
- External payment gateway unavailability.
- Network connectivity failures.
- Sudden traffic spikes.
- Thread pool exhaustion.
- Repeated failures in dependent services.
- Cascading failures across multiple microservices.

Resilience patterns help isolate these failures and prevent them from spreading across the system.

## Banking / Fintech Example

The examples use a simplified enterprise banking platform.

Consider the following services:

- **Customer Service** manages customer information.
- **Account Service** manages account details and balances.
- **Payment Service** processes payment transactions.
- **Fraud Detection Service** evaluates suspicious transactions.
- **Notification Service** sends SMS, email, and payment notifications.
- **External Payment Gateway** integrates with external banking networks.

Example payment flow:

1. A customer initiates a payment.
2. Payment Service validates the request.
3. Fraud Detection Service evaluates the transaction.
4. Account Service validates account balance.
5. External Payment Gateway processes the payment.
6. Notification Service sends payment confirmation.

If Fraud Detection or an external payment gateway becomes unavailable, the Payment Service must handle the failure without unnecessarily affecting other banking operations.

This is where resilience patterns become essential.

## Important Architecture Considerations

### 1. Timeouts and Retries

Timeouts prevent services from waiting indefinitely for downstream responses.

Retries help recover from temporary failures.

Important considerations:

- Configure connection and response timeouts.
- Use bounded retry attempts.
- Apply exponential backoff.
- Introduce jitter to avoid synchronized retries.
- Retry only operations that are safe to retry.
- Use idempotency keys for payment operations.
- Avoid retry multiplication across multiple service layers.

### 2. Circuit Breaker

Circuit breakers prevent repeated calls to an unhealthy downstream service.

Three important states:

- **Closed:** Requests are allowed.
- **Open:** Requests are rejected immediately or routed to fallback.
- **Half-Open:** A limited number of test requests are allowed to check recovery.

Important considerations:

- Configure failure-rate thresholds.
- Configure slow-call thresholds.
- Define the wait duration in Open state.
- Configure permitted calls in Half-Open state.
- Monitor circuit breaker transitions.
- Avoid unnecessarily aggressive circuit breaker configurations.

### 3. Bulkhead

Bulkhead isolates resources so that failures in one dependency do not consume resources required by other operations.

Important considerations:

- Use separate thread pools where appropriate.
- Configure semaphore-based concurrency limits.
- Define maximum concurrent calls.
- Configure queue capacity carefully.
- Monitor thread pool utilization.
- Isolate critical banking operations from non-critical workloads.

### 4. Rate Limiter

Rate limiting controls the number of requests accepted within a defined time window.

Important considerations:

- Configure request limits.
- Define limits per customer, user, API, or client.
- Protect downstream dependencies.
- Return HTTP 429 when appropriate.
- Use distributed rate limiting when limits must be enforced across multiple application instances.
- Define appropriate policies for trusted internal services.

### 5. Fallback and Graceful Degradation

Fallback mechanisms provide alternative behavior when a dependent service is unavailable.

Examples:

- Return cached customer information when an appropriate cache is available.
- Use a previously calculated exchange rate within an approved validity period.
- Disable non-critical recommendations when recommendation services fail.
- Queue eligible notification requests for later processing.
- Provide a controlled response when an optional downstream service is unavailable.

> Important: Never use a successful-looking fallback to conceal an unsuccessful financial transaction. Payment and account operations must preserve transaction correctness and clearly communicate their actual status.

### 6. Observability

Monitor more than application availability.

Important operational metrics include:

- Request rate and throughput.
- Error rate and HTTP 5xx responses.
- Response time percentiles (P50, P95, P99).
- Retry count and retry exhaustion.
- Circuit breaker state transitions.
- Bulkhead rejected calls.
- Rate limiter rejected requests.
- Thread pool utilization.
- Database connection pool utilization.
- Downstream dependency latency.

Use distributed tracing and correlation IDs to identify failures across multiple microservices.

## Testing Strategy

For each executable module:

- Test successful downstream communication.
- Simulate connection timeouts.
- Simulate slow downstream responses.
- Test retry attempts and backoff behavior.
- Validate circuit breaker state transitions.
- Test bulkhead isolation under concurrent requests.
- Generate traffic spikes to validate rate limiting.
- Test fallback behavior during dependency failures.
- Validate graceful degradation.
- Verify metrics and health endpoints.
- Test recovery after downstream services become available again.

For banking scenarios, additionally validate:

- Payment idempotency.
- Duplicate transaction prevention.
- Transaction status consistency.
- Audit logging.
- Failure recovery and reconciliation.
- No accidental retry of non-idempotent financial operations.

## Production NFR Considerations

A production banking platform must define resilience-related non-functional requirements.

| NFR | Example Consideration |
|---|---|
| Availability | Define service availability targets |
| Latency | Define P95 and P99 response-time objectives |
| Throughput | Define expected TPS and peak traffic |
| Fault Tolerance | Prevent dependency failures from cascading |
| Scalability | Scale application instances based on workload |
| Recovery | Define recovery objectives and procedures |
| Security | Protect APIs and service-to-service communication |
| Observability | Monitor failures, latency, and dependency health |
| Data Consistency | Preserve financial transaction correctness |
| Resilience | Recover from transient failures without compromising business operations |

Actual NFR values must be established based on business criticality, workload characteristics, and system architecture.

## Git Workflow

Run these commands from the `resilience-patterns` repository root:

```powershell
git status
git add .
git commit -m "feat: add microservices resilience patterns"
git push origin main
```

If this folder is already part of a parent Git repository, use the existing repository and do not initialize another Git repository inside it.

## .gitignore Guidance

Keep one `.gitignore` at the `resilience-patterns` repository root.

Ignore:

- `target/`
- IDE-specific workspace files.
- Logs and temporary files.
- Local environment configuration containing secrets.
- Generated certificates and keystores.
- Local monitoring and container data.

Never commit production credentials, private keys, or sensitive configuration.

## Suggested Interview Discussion Topics

Use these modules to prepare clear explanations for:

1. What is resilience in microservices architecture?
2. Why are timeouts important in distributed systems?
3. What is the difference between connection timeout and response timeout?
4. How does exponential backoff work?
5. Why can excessive retries create cascading failures?
6. What are the three circuit breaker states?
7. What is the difference between circuit breaker and retry?
8. What is the difference between semaphore and thread-pool bulkheads?
9. How does rate limiting protect downstream services?
10. What is the difference between rate limiting and throttling?
11. What is graceful degradation?
12. When should a fallback mechanism not be used?
13. How do you combine timeout, retry, circuit breaker, and bulkhead?
14. How would you protect a payment service from an external gateway failure?
15. How do you prevent duplicate payments during retry operations?
16. How would you monitor resilience patterns in production?
17. How would you define resilience-related NFRs for a banking application?
18. How would you implement resilience in a Spring Boot microservices platform deployed on OpenShift on AWS?

## Learning Approach

Recommended sequence:

1. Understand the business failure scenario.
2. Study the resilience pattern and its architecture.
3. Review the Spring Boot configuration and implementation.
4. Run the application locally.
5. Execute successful and failure scenarios.
6. Modify configuration values and observe the behavior.
7. Monitor application logs and metrics.
8. Understand the trade-offs and limitations of each pattern.
9. Combine multiple resilience patterns.
10. Explain the complete design as if presenting a production architecture review.

The goal is not simply to configure Resilience4j annotations. It is to understand how distributed systems behave under failure, how to isolate unhealthy dependencies, how to protect critical business operations, and how to build reliable enterprise-grade microservices.

## License

This repository is licensed under the MIT License. See [LICENSE](LICENSE).
