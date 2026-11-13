# 03 — Producers and Producer Configurations

## Learning objectives

- Understand the producer send path and partition selection.
- Configure acknowledgements, retries, idempotence, batching, compression, and timeouts.
- Distinguish delivery guarantees from application-level business processing guarantees.
- Select producer settings based on banking workload requirements.

## 1. Producer send path

```mermaid
flowchart LR
  A[Application] --> B[KafkaProducer]
  B --> C[Serializer]
  C --> D[Partitioner]
  D --> E[Record Accumulator]
  E --> F[Sender thread]
  F --> G[Broker leader]
  G --> H[Broker acknowledgement]
  H --> B
```

A producer serializes the key and value, selects a partition, buffers records into batches, and sends requests to the broker. The producer's acknowledgement behavior determines when the send is considered complete.

## 2. Synchronous and asynchronous sends

- `send()` is asynchronous and returns a `Future`.
- A callback can handle success or failure without blocking the calling thread.
- Calling `.get()` waits for the result and turns the operation into a blocking call.
- Avoid blocking on every send in high-throughput paths unless required by the business workflow.

Illustrative Java:

```java
ProducerRecord<String, String> record =
        new ProducerRecord<>("payment-events", "ACC-100045", payload);

producer.send(record, (metadata, exception) -> {
    if (exception != null) {
        // Record failure and apply a deliberate recovery strategy.
        logger.error("Kafka publish failed", exception);
        return;
    }

    logger.info("Published topic={}, partition={}, offset={}",
            metadata.topic(), metadata.partition(), metadata.offset());
});
```

## 3. Important producer configurations

| Property | Purpose | Design consideration |
|---|---|---|
| `bootstrap.servers` | Initial broker addresses | Use multiple reachable brokers |
| `key.serializer` | Serializes record keys | Must match key type |
| `value.serializer` | Serializes record values | Use schema governance for business events |
| `acks` | Required broker acknowledgement | Durability versus latency |
| `retries` | Retry transient failures | Coordinate with idempotence and delivery timeout |
| `enable.idempotence` | Prevents duplicate log entries from producer retries within its supported scope | Does not make external DB updates exactly once |
| `max.in.flight.requests.per.connection` | Limits unacknowledged requests | Ordering and throughput trade-off; understand version constraints |
| `linger.ms` | Waits briefly to form larger batches | More batching can improve throughput at a latency cost |
| `batch.size` | Target batch size per partition | Tune with throughput and memory |
| `compression.type` | Compresses batches | Compare CPU, network and payload characteristics |
| `delivery.timeout.ms` | Upper bound for delivery completion | Must align with retry and request timeouts |
| `request.timeout.ms` | Broker request timeout | Avoid values inconsistent with broker/network behavior |
| `buffer.memory` | Producer buffer capacity | Monitor buffer exhaustion and blocking |
| `max.block.ms` | Maximum wait for metadata/buffer availability in relevant producer calls | Application latency and backpressure |

Defaults and exact interactions can change by Kafka client version. Confirm the version-specific producer configuration reference before production rollout.

## 4. Acknowledgement modes

### `acks=0`

The producer does not wait for a broker acknowledgement. Lowest acknowledgement overhead, but the producer cannot know whether the broker received the record.

### `acks=1`

The leader acknowledges after writing the record to its local log. A leader failure before followers replicate the record can result in data loss.

### `acks=all`

The leader waits for the current in-sync replica set to acknowledge according to Kafka's replication rules. Combine this with an intentional `min.insync.replicas` policy.

For a payment event, a typical starting point to evaluate is:

```properties
acks=all
enable.idempotence=true
```

Also review topic replication factor and `min.insync.replicas`; no single producer property independently guarantees end-to-end business correctness.

## 5. Retries and idempotence

Transient network errors and broker leadership changes can cause retryable failures. Idempotent producer support prevents duplicates caused by producer retries within Kafka's supported producer session semantics.

```properties
enable.idempotence=true
acks=all
```

Important distinctions:

- Producer idempotence protects Kafka writes from duplicate records caused by supported producer retry scenarios.
- It does not prevent an application from intentionally sending the same business event twice.
- It does not make a database update and Kafka publish atomic.
- Use a stable business `eventId` and consumer-side idempotency for end-to-end duplicate handling.

## 6. Batching and throughput

Producers accumulate records by partition and send batches. `batch.size` and `linger.ms` influence batch formation.

```properties
batch.size=65536
linger.ms=5
compression.type=zstd
```

These are illustrative values, not universal recommendations. Benchmark representative event sizes and throughput. Compression codec availability depends on client/broker versions and deployment packaging.

## 7. Timeouts and backpressure

- `request.timeout.ms` bounds a broker request wait.
- `delivery.timeout.ms` bounds the overall time allowed for a record to be delivered, including retries.
- `max.block.ms` can bound waits for metadata or buffer availability in producer operations.
- Producer buffer exhaustion can cause application threads to block or sends to fail.

Set timeout relationships intentionally and expose producer errors, latency, retry counts, and buffer pressure in telemetry.

## 8. Banking scenario: publishing payment events

For a payment service:

1. Validate the request and apply business rules.
2. Persist payment state.
3. Publish a domain event through a reliable publication design.
4. Record publish outcome and correlation identifiers.
5. Consumers process idempotently.

A direct database write followed by a Kafka send has a dual-write failure window. If the database commits but the Kafka send fails, downstream services may never see the event. The transactional outbox pattern is a common solution; it will be explored in the examples track.

Never log full payment payloads or secrets. Use correlation IDs and carefully selected non-sensitive metadata.

## 9. Spring Boot configuration example

```yaml
spring:
  kafka:
    bootstrap-servers: ${KAFKA_BOOTSTRAP_SERVERS:localhost:9092}
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer
      acks: all
      retries: 10
      properties:
        enable.idempotence: true
        max.in.flight.requests.per.connection: 5
        compression.type: zstd
        linger.ms: 5
        batch.size: 65536
        delivery.timeout.ms: 120000
        request.timeout.ms: 30000
```

Validate property names and defaults against the Spring Kafka and Kafka client versions used by your application. This is a configuration illustration, not a complete runnable service.

## 10. Common interview questions

1. What happens internally when `KafkaProducer.send()` is called?
2. What is the difference between `acks=0`, `acks=1`, and `acks=all`?
3. How does idempotent producer work at a high level?
4. Does idempotence prevent duplicate business events?
5. What is the relationship between `linger.ms` and `batch.size`?
6. How do you tune producer throughput without violating latency targets?
7. What is the difference between request timeout and delivery timeout?
8. What happens when the producer buffer is full?
9. How do retries affect ordering?
10. How would you reliably publish an event after committing a payment database transaction?

## 11. Hands-on exercises

- Compare callback-based send with blocking `.get()`.
- Configure a producer with `acks=all` and idempotence enabled.
- Publish records with and without keys; inspect partition assignment.
- Measure throughput with different `linger.ms` and compression settings.
- Simulate a broker restart and observe retry behavior.
- Design a payment event publication flow that handles database/Kafka dual-write failure.

## Solution Architect checklist

- Define durability and latency objectives before selecting `acks`.
- Set replication factor and `min.insync.replicas` with broker/platform teams.
- Enable idempotence where supported and validate compatible settings.
- Define event identity and consumer idempotency.
- Benchmark batching and compression with representative traffic.
- Align request, delivery, and application timeouts.
- Monitor send rate, error rate, retries, latency, buffer availability, and failed sends.
- Define a reliable database-to-event publication strategy.

## Further reading

- [Producer configuration reference](https://kafka.apache.org/documentation/#producerconfigs)
- [KafkaProducer API](https://kafka.apache.org/documentation/#producerapi)

## Next section

**04 — Consumers, Consumer Groups and Rebalancing**
