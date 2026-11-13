# Interview questions — service communication

## 1. What is the difference between synchronous and asynchronous communication?

Synchronous request-response makes the caller wait for a response. Asynchronous messaging allows a producer to publish work or a fact and continue while consumers process independently. The choice affects latency, coupling, consistency and failure handling.

## 2. When would you choose REST over Kafka?

Use REST when the caller needs an immediate response or query result. Use Kafka when multiple consumers need to react independently, processing can be delayed, or event streaming and replay are valuable. A system can use both.

## 3. What happens if a downstream REST service is unavailable?

The call fails or times out and may cause the upstream request to fail. Set bounded timeouts, control concurrency, use circuit breakers where appropriate, and define fallbacks only when business-safe. Avoid indiscriminate retries.

## 4. Why is retry dangerous for payment operations?

A request may have succeeded downstream even if the response was lost. Retrying without idempotency can execute the same payment twice. Use idempotency keys, durable operation state and explicit retry semantics.

## 5. What is an event versus a command?

A command requests an action, for example `ProcessPayment`. An event records a fact, for example `PaymentAccepted`. Events are usually named in past tense and should describe something that occurred.

## 6. How do you preserve ordering in Kafka?

Kafka guarantees ordering within a partition. Use a suitable key, such as paymentId, to route related events to the same partition. There is no general total ordering across all partitions.

## 7. How do you handle duplicate Kafka messages?

Make consumers idempotent. Use a stable event identifier and durable deduplication/processing state, and make side effects safe against repeated delivery.

## 8. What is the Transactional Outbox pattern?

The service writes its business change and an outgoing event record in the same local database transaction. A separate publisher relays the outbox record to the broker. This reduces the risk of a database commit succeeding while event publication is lost.

## 9. What is the difference between REST and gRPC?

REST commonly uses HTTP resource-oriented APIs and JSON. gRPC uses RPC contracts defined with Protocol Buffers and commonly HTTP/2. The choice depends on clients, streaming needs, performance, tooling and governance.
