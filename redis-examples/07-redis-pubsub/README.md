# Section 07 — Redis Pub/Sub

**Java 21 · Spring Boot 3.5.7 · Spring Data Redis · Redis 7**

A small publish/subscribe example that broadcasts payment-status notifications to subscribers listening on a Redis channel.

## What this demonstrates

- Redis channel-based publish/subscribe.
- Spring `StringRedisTemplate.convertAndSend`.
- `RedisMessageListenerContainer` and a `MessageListener`.
- JSON event payloads with event IDs and timestamps.
- Multiple app instances can subscribe to the same channel and each receive a published message while connected.

## Architecture

```text
Payment Status API
       |
       | PUBLISH payments.status <JSON>
       v
  Redis Pub/Sub channel
       |
       +--------------------+
       |                    |
 Subscriber instance A  Subscriber instance B
       |                    |
  notification/log      notification/log
```

Pub/Sub is broadcast, not a work queue: every currently connected subscriber to the channel receives the publication. There is no consumer-group distribution.

## Run on Windows PowerShell

```powershell
docker compose up -d
mvn clean test
mvn spring-boot:run
```

Application: `http://localhost:8097`

## Publish a payment status notification

```powershell
$body = @{
  paymentId = "PAY-1001"
  status = "SETTLED"
} | ConvertTo-Json

Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8097/api/payment-status/publish" `
  -ContentType "application/json" -Body $body
```

Check messages received by this application instance:

```powershell
Invoke-RestMethod -Uri "http://localhost:8097/api/payment-status/stats"
```

Expected application log (example):

```text
Received payment status: eventId=..., paymentId=PAY-1001, status=SETTLED
```

## See broadcast behavior with two subscribers

Run a second copy of the application on another port (for example, set `server.port=8098` through an environment-specific configuration). Both instances subscribe to `payments.status`. Publish one event and observe both instances receive it, provided both are connected at publish time.

## Pub/Sub limitations — important for fintech

1. **No persistence:** Redis does not retain a Pub/Sub message for later consumption.
2. **No replay:** a subscriber that is disconnected during publication cannot replay missed messages.
3. **No acknowledgement:** publishers do not receive proof that subscribers processed a message.
4. **No consumer groups:** Pub/Sub broadcasts to every active subscriber; it does not distribute one message to exactly one worker.
5. **No built-in retry or dead-letter queue:** implement a separate durable mechanism if required.
6. **Ordering and delivery guarantees:** do not treat Pub/Sub as a durable ordered event log for financial state transitions.

Use Pub/Sub for transient notifications such as cache invalidation hints, dashboard refresh signals, or best-effort UI updates. For durable payment events, audit trails, replay, retries, or consumer recovery, prefer Redis Streams or Kafka as appropriate.

## Redis CLI

```powershell
docker exec -it redis-pubsub redis-cli
```

Then subscribe to the channel:

```text
SUBSCRIBE payments.status
```

Open another terminal and publish:

```text
PUBLISH payments.status "{\"eventId\":\"EVT-CLI-1\",\"paymentId\":\"PAY-1001\",\"status\":\"SETTLED\",\"occurredAt\":\"2026-11-06T10:15:30Z\"}"
```

## Production considerations

- Do not publish secrets, account credentials, full card data, or sensitive customer information.
- Authenticate and authorize the publishing API; restrict Redis network access.
- Keep payloads small and version event schemas.
- Treat notifications as hints; consumers should reload authoritative state from a trusted store.
- Monitor subscriber connection health and application-level processing failures.
- If losing a message is unacceptable, use a durable stream or broker instead.

## Interview questions

1. How does Redis Pub/Sub differ from Redis Streams?
2. Does Pub/Sub retain messages for disconnected subscribers?
3. Does Redis Pub/Sub support consumer groups?
4. When would you choose Pub/Sub over Kafka?
5. Why is Pub/Sub unsuitable as the only transport for a payment ledger event?
6. What patterns can make cache invalidation robust when Pub/Sub notifications are missed?

## Scope note

This sample logs received notifications and maintains an in-memory count for the current process. It is intentionally a best-effort notification demo, not a durable payment event processor.

## License

MIT. Copyright (c) Ramu Boya.
