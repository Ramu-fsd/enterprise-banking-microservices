# Distributed Systems with Java 21 and Spring Boot

**Author:** Ramu Boya  
**GitHub:** https://github.com/ramu-fsd  
**LinkedIn:** https://www.linkedin.com/in/ramuboya

A practical, banking-oriented learning repository covering distributed systems concepts through Java 21 and Spring Boot projects.

## Roadmap

| # | Section | Topics |
|---|---|---|
| 01 | Distributed Systems Fundamentals | Network boundaries, independent processes, latency, partial failure |
| 02 | CAP Theorem and PACELC | Partition trade-offs and latency/consistency choices |
| 03 | Consistency Models | Strong, eventual, read-your-writes, monotonic reads |
| 04 | Distributed Transactions and Saga | Orchestration, choreography, compensation |
| 05 | Transactional Outbox and CDC | Reliable event publishing and change-data capture |
| 06 | Eventual Consistency | Projections, convergence and reconciliation |
| 07 | Idempotency and Deduplication | At-least-once delivery and duplicate protection |
| 08 | Distributed Locking | Leases, fencing tokens and lock expiry |
| 09 | Leader Election and Coordination | Ownership and split-brain risks |
| 10 | Production Banking Architecture | HLD, NFRs, failure modes and operations |

## Repository structure

```text
distributed-systems/
├── README.md
├── .gitignore
├── 01-distributed-systems-fundamentals/
│   ├── README.md
│   ├── LICENSE
│   ├── docker-compose.yml
│   ├── order-service/
│   └── inventory-service/
├── 02-cap-theorem-pacelc/
├── 03-consistency-models/
├── 04-distributed-transactions-saga/
├── 05-transactional-outbox-cdc/
├── 06-eventual-consistency/
├── 07-idempotency-deduplication/
├── 08-distributed-locking/
├── 09-leader-election-coordination/
└── 10-production-banking-architecture/
```

Keep one `.gitignore` at the repository root; do not duplicate it in every nested Maven project.

## Prerequisites

- JDK 21
- Maven 3.9+
- Docker Desktop with Docker Compose
- IntelliJ IDEA or another Java IDE

## Section 01 — run the first project

Extract the first-project ZIP into this repository root. Then:

```powershell
cd .-distributed-systems-fundamentals
docker compose up --build
```

Test inventory:

```powershell
Invoke-RestMethod http://localhost:8082/api/inventory/PAYMENT-BOOK
```

Create an order:

```powershell
$body = @{
  orderId = "ORD-1001"
  sku = "PAYMENT-BOOK"
  quantity = 2
} | ConvertTo-Json

Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/orders `
  -ContentType "application/json" -Body $body
```

Health endpoints:

```powershell
Invoke-RestMethod http://localhost:8081/actuator/health
Invoke-RestMethod http://localhost:8082/actuator/health
```

Stop:

```powershell
docker compose down
```

Run locally without Docker by starting `inventory-service` and `order-service` separately using `mvn spring-boot:run` in each folder.

## Learning objectives

1. Understand independent service ownership and process boundaries.
2. Explain network latency, serialization and partial failure.
3. Distinguish service health from business transaction success.
4. Understand why remote calls are not equivalent to local method calls.
5. Identify ambiguous outcomes when a remote operation commits but its response is lost.

## Important limitation

Section 01 is a teaching example, not a production banking implementation. It uses in-memory state and does not include durable storage, authentication, distributed transactions, idempotency persistence or production-grade resilience.

## Git commands

Run from this repository root:

```powershell
git init
git add .
git commit -m "feat: add distributed systems fundamentals"
git branch -M main
git remote add origin https://github.com/ramu-fsd/distributed-systems.git
git push -u origin main
```

If the remote already exists, do not add it again.

## Interview discussion

- What is a partial failure?
- Why are network calls less reliable than in-process calls?
- What if inventory reserves stock but the response is lost?
- Why is a distributed transaction different from a database transaction?
- How would you make order creation safe against client retries?

## Validation

The archive and Maven POM XML files are validated during packaging. Maven compilation and Docker builds have not been run in your Windows environment; run the commands above to verify locally.
