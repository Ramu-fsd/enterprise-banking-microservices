# Section 06 — Redis Streams and Consumer Groups

**Java 21 · Spring Boot 3.5.7 · Spring Data Redis · Redis 7**

A runnable learning example that appends payment events to a Redis Stream and consumes them through a consumer group.

## Concepts covered

- Append-only stream entries with generated IDs.
- Consumer groups and named consumers.
- Reading new entries with `XREADGROUP` semantics.
- Explicit acknowledgement after the handler returns.
- Pending-entry visibility and stream length.
- Why idempotent handlers and pending-entry recovery matter.

## Architecture

```text
Payment API
    |
    | XADD payments:events
    v
Redis Stream: payments:events
    |
    | Consumer group: payment-processors
    +---------------------+
    |                     |
consumer-1             consumer-2
    |                     |
process event          process event
    |                     |
    +---- XACK after durable business success
```

This sample uses one configured consumer (`consumer-1`) to keep the exercise simple. Multiple application instances should use distinct consumer names within the same group.

## Run on Windows PowerShell

```powershell
docker compose up -d
mvn clean test
mvn spring-boot:run
```

Application: `http://localhost:8096`

## Publish a payment event

```powershell
$event = @{
  paymentId = "PAY-1001"
  customerId = "CUST-42"
  amount = 1250.50
  currency = "INR"
  status = "AUTHORIZED"
} | ConvertTo-Json

Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8096/api/payment-events" `
  -ContentType "application/json" -Body $event
```

## Consume new events

```powershell
Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8096/api/payment-events/consume?count=10"
```

Check stream and pending counts:

```powershell
Invoke-RestMethod -Uri "http://localhost:8096/api/payment-events/stats"
```

## Useful Redis CLI commands

```powershell
docker exec -it redis-streams redis-cli
```

Then:

```text
XLEN payments:events
XRANGE payments:events - +
XINFO STREAM payments:events
XINFO GROUPS payments:events
XPENDING payments:events payment-processors
```

## Delivery and recovery considerations

- `XACK` removes an entry from the group's pending-entry list; it does not delete the stream entry.
- The application acknowledges only after the handler returns. In a real service, the handler must complete a durable business action before acknowledgement.
- If a consumer crashes after reading but before acknowledgement, the entry remains pending. This sample reports pending count but does not implement reclaiming. Production consumers need a recovery loop using `XAUTOCLAIM` (or `XCLAIM`) with an idle threshold.
- A crash after the business action but before `XACK` can cause redelivery. Make the handler idempotent using a durable event/payment ID and a database uniqueness or processed-event record.
- Consumer groups distribute entries among consumers; they do not broadcast every entry to every consumer.
- Define stream trimming/retention deliberately. Do not trim entries that are still needed for pending recovery or audit requirements.
- Redis persistence and replication settings affect durability. Redis Streams should not automatically be treated as a regulated financial ledger.

## Redis Streams vs Pub/Sub vs Kafka

| Capability | Redis Pub/Sub | Redis Streams | Kafka |
|---|---|---|---|
| Retains messages | No | Yes, until trimmed/deleted | Yes, by retention policy |
| Offline consumer replay | No | Yes, subject to retention/group state | Yes, subject to retention/offsets |
| Consumer groups | No | Yes | Yes |
| Acknowledgement / pending work | No | Yes | Offset commits |
| Typical fit | Transient notifications | Lightweight retained work/event log | Durable, scalable event streaming |

For critical financial event pipelines, assess Kafka or another durable platform against throughput, retention, replay, audit, and operational requirements.

## Production improvements

1. Use a distinct consumer name per running instance.
2. Implement pending-entry recovery with `XAUTOCLAIM`.
3. Add idempotent persistence before acknowledging.
4. Add bounded retries and a dead-letter stream for poison messages.
5. Configure stream retention/trimming and monitor lag/pending age.
6. Add integration tests against real Redis (for example, Testcontainers).
7. Secure Redis with network isolation, authentication/TLS where supported, and least-privilege access.

## Interview questions

1. How does a Redis Stream differ from Pub/Sub?
2. What is a consumer group, and how does it distribute entries?
3. What does `XACK` do?
4. What happens to an unacknowledged entry when a consumer crashes?
5. How would you reclaim pending entries?
6. Why is idempotency required even with acknowledgements?
7. How do you handle poison messages and stream retention?

## Scope note

This is a learning implementation, not a production-ready payment processor. The event handler currently logs the event; replace it with a durable, idempotent business operation before relying on acknowledgements.

## License

MIT. Copyright (c) Ramu Boya.
