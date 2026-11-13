# 01 — Distributed Systems Fundamentals

## Scenario

Order Service receives an order and asks Inventory Service to reserve stock. Each service is an independently running Spring Boot process and owns its own state.

```mermaid
flowchart LR
  Client[Client] -->|POST /api/orders| O[Order Service :8081]
  O -->|HTTP POST reserve| I[Inventory Service :8082]
  I -->|Reservation response| O
  O --> Client
```

## APIs

| Service | Method | Endpoint |
|---|---|---|
| Inventory | GET | `/api/inventory/{sku}` |
| Inventory | POST | `/api/inventory/{sku}/reserve` |
| Order | POST | `/api/orders` |
| Order | GET | `/api/orders/{orderId}` |

## Run

```powershell
docker compose up --build
```

Sample order:

```json
{
  "orderId": "ORD-1001",
  "sku": "PAYMENT-BOOK",
  "quantity": 2
}
```

## Observe partial failure

Stop Inventory Service while Order Service is still running, then submit an order. The Order Service reports `502 Bad Gateway` because its dependency is unavailable.

A subtle distributed-systems problem: if Inventory commits a reservation but its HTTP response is lost, Order Service cannot know whether the reservation happened. A blind retry may reserve stock twice. Later modules cover idempotency, saga compensation and reliable messaging.

The demo is intentionally simplified: state is in memory, and its duplicate-order check is not atomic under concurrent requests. Do not use it for real financial or inventory processing.

## Tests

```powershell
cd .\inventory-service
mvn test
cd ..\order-service
mvn test
```
