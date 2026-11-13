# 06 — Synchronous vs Asynchronous Communication

Compare REST request-response with Kafka event-driven communication using a payment notification scenario.

**Author:** Ramu Boya  
[GitHub](https://github.com/ramu-fsd) · [LinkedIn](https://www.linkedin.com/in/ramuboya)

## Projects

| Project | Purpose | Port |
|---|---|---:|
| `payment-rest-service` | Synchronous REST request-response | 8084 |
| `payment-event-producer` | REST endpoint publishes a Kafka payment event | 8085 |
| `notification-event-consumer` | Consumes payment events asynchronously | No HTTP port |

## Prerequisites

- JDK 21
- Maven 3.9+
- Docker Desktop with Docker Compose
- PowerShell / Windows Terminal

## 1. Start Kafka

From this module root:

```powershell
docker compose up -d
docker compose ps
```

Kafka is exposed at `localhost:9092` for applications running on your Windows host.

## 2. Build projects

```powershell
cd payment-rest-service
mvn clean verify

cd ..\payment-event-producer
mvn clean verify

cd ..\notification-event-consumer
mvn clean verify
```

## 3. Run the REST example

Terminal 1:

```powershell
cd payment-rest-service
mvn spring-boot:run
```

Terminal 2:

```powershell
curl.exe http://localhost:8084/api/payments/PAY-6001/confirmation
```

The caller receives the confirmation response directly.

## 4. Run the Kafka example

Terminal 1 — consumer:

```powershell
cd notification-event-consumer
mvn spring-boot:run
```

Terminal 2 — producer:

```powershell
cd payment-event-producer
mvn spring-boot:run
```

Terminal 3 — publish a payment event:

```powershell
curl.exe -X POST http://localhost:8085/api/payment-events -H "Content-Type: application/json" -d "{\"eventId\":\"EVT-6001\",\"paymentId\":\"PAY-6001\",\"customerId\":\"CUST-6001\",\"status\":\"ACCEPTED\"}"
```

Observe the consumer terminal. It should log the received event. The producer returns an acknowledgement that the event was submitted to Kafka; it does not wait for the notification consumer to finish.

## 5. Stop Kafka

```powershell
docker compose down
```

To remove local Kafka data:

```powershell
docker compose down -v
```

## Key comparison

- REST: request-response; caller waits for the downstream response.
- Kafka: event publication; producer and consumer operate independently in time.
- Kafka delivery is not a guarantee that a business side effect happens exactly once. Consumers should be idempotent and failures must be handled deliberately.

## Scope and production caveats

This is a learning sample. It does not implement authentication, TLS, schema registry, Avro, retries, dead-letter topics, idempotent persistence, transactional outbox, distributed tracing, or production-grade broker configuration. The event consumer logs the event only; it does not send real notifications. See `docs/` for design and interview notes.

## License

MIT. See `LICENSE`.
