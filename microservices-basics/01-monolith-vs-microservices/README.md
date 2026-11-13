# 01 — Monolithic vs Microservices

A practical Java 21 / Spring Boot learning module comparing a modular monolith with independently deployable services through a fintech payment example.

**Author:** Ramu Boya  
[GitHub](https://github.com/ramu-fsd) · [LinkedIn](https://www.linkedin.com/in/ramuboya)

## Contents

| Project / document | Purpose | Default port |
|---|---|---:|
| `docs/` | Concepts, trade-offs, architecture and interview notes | — |
| `monolith-payment-app/` | One deployable Spring Boot application containing customer, account and payment capabilities | 8080 |
| `customer-service/` | Standalone customer service | 8081 |
| `payment-service/` | Standalone payment service calling Customer Service over HTTP | 8082 |

## Prerequisites

- JDK 21
- Maven 3.9+
- IntelliJ IDEA or another Java IDE
- PowerShell on Windows

## Build all projects

Run each command from its project directory:

```powershell
cd monolith-payment-app
mvn clean verify

cd ..\customer-service
mvn clean verify

cd ..\payment-service
mvn clean verify
```

## Run the modular monolith

```powershell
cd monolith-payment-app
mvn spring-boot:run
```

Try:

```powershell
curl.exe http://localhost:8080/api/payments/PAY-1001
```

## Run the two-service example

Terminal 1:

```powershell
cd customer-service
mvn spring-boot:run
```

Terminal 2:

```powershell
cd payment-service
mvn spring-boot:run
```

Try:

```powershell
curl.exe http://localhost:8082/api/payments/PAY-2001
```

The payment service calls the customer service at `http://localhost:8081`. Start Customer Service first.

## Important learning notes

- The monolith is still organized into business capabilities; it is not intentionally written as one giant class.
- The two-service example demonstrates a network boundary and independent application processes. It is a teaching example, not a production-ready banking platform.
- In-memory data is used. Restarting an application resets its data.
- No authentication, durable database, retries, circuit breaker, distributed tracing or deployment automation is included yet. These are later sections.
- A successful `mvn clean verify` verifies compilation and tests; it does not start the application.

## Suggested study order

1. Read `docs/01-concepts.md`.
2. Review `docs/02-architecture.md`.
3. Run the monolith and inspect the package boundaries.
4. Run Customer Service and Payment Service separately.
5. Compare the operational trade-offs in `docs/03-trade-offs.md`.
6. Practice the questions in `docs/04-interview-questions.md`.

## License

MIT. See `LICENSE`.
