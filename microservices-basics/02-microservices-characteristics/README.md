# 02 — Microservices Characteristics

A practical Java 21 and Spring Boot example exploring independent deployment, loose coupling, business capability ownership, configuration autonomy, observability and independent scaling.

**Author:** Ramu Boya  
[GitHub](https://github.com/ramu-fsd) · [LinkedIn](https://www.linkedin.com/in/ramuboya)

## Projects

| Project | Responsibility | Port |
|---|---|---:|
| `customer-service` | Owns and exposes customer profile data | 8081 |
| `payment-service` | Owns payment request behavior and calls Customer Service through HTTP | 8082 |

## Prerequisites

- JDK 21
- Maven 3.9+
- PowerShell / Windows Terminal

## Build

```powershell
cd customer-service
mvn clean verify
cd ..\payment-service
mvn clean verify
```

## Run

Start Customer Service in Terminal 1:

```powershell
cd customer-service
mvn spring-boot:run
```

Start Payment Service in Terminal 2:

```powershell
cd payment-service
mvn spring-boot:run
```

Call the services from another terminal:

```powershell
curl.exe http://localhost:8081/api/customers/CUST-3001
curl.exe http://localhost:8082/api/payments/PAY-3001
```

Payment Service uses `CUSTOMER_SERVICE_URL` to locate Customer Service. Default: `http://localhost:8081`.

```powershell
$env:CUSTOMER_SERVICE_URL = "http://localhost:8081"
mvn spring-boot:run
```

## Demonstrations

1. **Independent deployment:** build and run each application separately.
2. **Loose coupling:** Payment Service depends on the Customer Service HTTP contract, not its Java classes.
3. **Business capability ownership:** customer profile behavior stays in Customer Service; payment behavior stays in Payment Service.
4. **Configuration autonomy:** the downstream base URL is externalized.
5. **Observability:** each service has its own application name and Actuator health endpoint.
6. **Independent scaling:** conceptually, run multiple Payment Service instances behind a load balancer without scaling Customer Service by the same factor. This local sample does not include a load balancer or orchestration platform.

## Health checks

```powershell
curl.exe http://localhost:8081/actuator/health
curl.exe http://localhost:8082/actuator/health
```

## Architecture

See `docs/architecture.md` and `docs/characteristics.md`.

## Scope and limitations

This is a learning sample, not a production banking implementation. Data is in-memory and resets on restart. There is no authentication, database, service discovery, API gateway, timeout/retry policy, circuit breaker, distributed tracing, container orchestration or load balancer. Those concerns are addressed in later modules.

## License

MIT. See `LICENSE`.
