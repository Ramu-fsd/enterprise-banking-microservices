# 05 — Database per Service

A practical Java 21 / Spring Boot example showing independent data ownership. Account Service owns the account database. Payment Service owns the payment database and obtains account information through an HTTP contract rather than querying the account database directly.

**Author:** Ramu Boya  
[GitHub](https://github.com/ramu-fsd) · [LinkedIn](https://www.linkedin.com/in/ramuboya)

## Architecture

```mermaid
flowchart LR
  Client[API Client] --> P[Payment Service :8082]
  P -->|REST API| A[Account Service :8081]
  P --> PDB[(payment_db)]
  A --> ADB[(account_db)]
```

Each service has its own PostgreSQL instance, database, credentials and schema lifecycle. No service reads or writes another service's tables.

## Prerequisites

- JDK 21
- Maven 3.9+
- Docker Desktop with Docker Compose
- PowerShell / Windows Terminal

## 1. Start the databases

From this module's root directory:

```powershell
docker compose up -d
docker compose ps
```

Database ports on your Windows host:
- Account DB: `localhost:5433`, database `account_db`
- Payment DB: `localhost:5434`, database `payment_db`

The databases are initialized with separate users and sample account data.

## 2. Build both services

```powershell
cd account-service
mvn clean verify

cd ..\payment-service
mvn clean verify
```

## 3. Run Account Service

Terminal 1:

```powershell
cd account-service
mvn spring-boot:run
```

## 4. Run Payment Service

Terminal 2:

```powershell
cd payment-service
mvn spring-boot:run
```

## 5. Test

Terminal 3:

```powershell
curl.exe http://localhost:8081/api/accounts/ACC-5001
curl.exe -X POST http://localhost:8082/api/payments -H "Content-Type: application/json" -d "{\"accountId\":\"ACC-5001\",\"amount\":1250.50}"
```

Payment creation calls Account Service to validate the account, then persists the payment in `payment_db`.

## Stop databases

```powershell
docker compose down
```

To delete database volumes and all local sample data:

```powershell
docker compose down -v
```

## Configuration overrides

Database URLs and credentials are externalized in each service's `application.yml` through environment variables. Never commit production credentials.

## Key learning outcomes

- Each service owns its persistence model and database.
- Cross-service data access happens through a service contract, not SQL joins across service databases.
- A single PostgreSQL server can technically host multiple databases, but this exercise uses separate containers, ports and credentials to make isolation visible.
- The HTTP call and local database write are not one distributed ACID transaction.
- Database-per-service does not mean every service must use a different database product.

## Production considerations not implemented here

This is a learning sample. It does not include authentication, TLS, migration tooling, connection pool tuning, retries, circuit breakers, distributed tracing, outbox, idempotency, backups or high availability. Do not use the sample credentials or configuration in production.

## License

MIT. See `LICENSE`.
