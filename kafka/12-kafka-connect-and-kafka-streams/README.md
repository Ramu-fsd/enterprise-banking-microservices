# 12. Kafka Connect and Kafka Streams

## Why this matters

Kafka Connect and Kafka Streams solve different problems in an event-driven platform:

- **Kafka Connect** moves data between Kafka and external systems using reusable connectors.
- **Kafka Streams** is a Java library for building stream-processing applications that read Kafka topics, transform and aggregate events, and write results back to Kafka.

In a banking environment, Connect can ingest database change events or export selected topics to a data platform. Streams can calculate rolling transaction totals, enrich events, and maintain real-time fraud indicators.

## Learning objectives

- Explain Kafka Connect workers, connectors, tasks and converters.
- Compare standalone and distributed Connect modes.
- Understand source and sink connectors and Single Message Transforms (SMTs).
- Explain Kafka Streams topology, KStream, KTable and state stores.
- Understand joins, aggregations, windowing and processing guarantees.
- Choose between Connect, Streams and a custom consumer/producer service.

## 1. Kafka Connect architecture

Kafka Connect is a framework for integrating Kafka with external systems.

### Core components

| Component | Responsibility |
|---|---|
| Worker | JVM process that runs connectors and tasks |
| Connector | Defines integration with a source or destination system |
| Task | Parallel unit of connector work |
| Converter | Converts between Kafka byte arrays and data formats such as JSON or Avro |
| SMT | Lightweight per-record transformation in the Connect pipeline |
| Offset storage | Tracks source progress for source connectors |
| Config/status storage | Stores connector configuration and runtime status in distributed mode |

### Source and sink connectors

- **Source connector:** reads from an external system and publishes records to Kafka.
- **Sink connector:** consumes Kafka records and writes them to an external system.

Examples:
- Database CDC source → `account-changes` topic.
- Kafka topic → object storage/data lake sink.
- Kafka topic → search index sink.

See [connect-architecture.mmd](diagrams/connect-architecture.mmd).

### Standalone vs distributed mode

| Mode | Characteristics | Typical use |
|---|---|---|
| Standalone | One worker process; configuration and offsets are local/file-backed depending on setup | Local development, small experiments |
| Distributed | Multiple workers share connector configuration, status and offset storage topics | Production, scale and fault tolerance |

Distributed mode provides worker coordination and task redistribution. It does not make every connector automatically scalable; connector task parallelism and external-system limits still matter.

## 2. Connect configuration example

The following is a **shape/example**, not a deploy-ready connector. Connector class, database settings, topic naming and security options depend on the connector vendor and version.

```json
{
  "name": "account-cdc-source",
  "config": {
    "connector.class": "YOUR_VENDOR_SPECIFIC_SOURCE_CONNECTOR",
    "tasks.max": "3",
    "topic.prefix": "banking",
    "key.converter": "org.apache.kafka.connect.storage.StringConverter",
    "value.converter": "YOUR_AVRO_OR_JSON_CONVERTER"
  }
}
```

Do not copy a placeholder class into production. Select and validate a supported connector for the actual database and deployment platform.

## 3. Single Message Transforms (SMTs)

SMTs apply lightweight transformations to individual records in the Connect pipeline, for example:
- Rename or remove fields.
- Insert static metadata.
- Route records to a different topic.
- Mask or drop selected fields where supported.

SMTs are not a replacement for complex business processing. For multi-record joins, stateful aggregation, enrichment requiring external lookups, or complex branching, use Kafka Streams or a dedicated application.

## 4. Kafka Streams architecture

Kafka Streams is a Java client library. An application defines a topology of source topics, processors and sink topics. It runs as a normal application process and uses Kafka for input, output, state changelogs and coordination.

See [streams-topology.mmd](diagrams/streams-topology.mmd).

### Core abstractions

| Abstraction | Meaning |
|---|---|
| KStream | Record-by-record stream of events; each record is an independent fact |
| KTable | Changelog view of the latest value for each key |
| GlobalKTable | Fully replicated table view available to each application instance |
| Processor API | Lower-level API for custom processing logic |
| State store | Local state used for aggregation, joins and other stateful operations |
| Changelog topic | Kafka-backed log used to restore state stores after restart |

A KTable is not simply a Java `Map`; it represents a continuously updated table view derived from a changelog.

## 5. KStream vs KTable

Example:
- `payment-events` as a KStream: every payment event is meaningful.
- `account-balance-updates` as a KTable: latest known balance per account key.

A payment stream may contain multiple events for the same account. A KTable keyed by account ID represents the latest value for that key, subject to the topology's semantics.

## 6. Windowing

Windowing groups records by time boundaries for calculations.

Common concepts:
- **Tumbling window:** fixed-size, non-overlapping windows.
- **Hopping window:** fixed-size windows that advance by a smaller hop interval; windows overlap.
- **Sliding window:** windows based on record timestamps and a defined time difference, commonly used for joins.
- **Session window:** groups activity separated by periods of inactivity.

Use event timestamps and configure grace/late-arrival behavior deliberately. Event time, processing time, out-of-order records and retention affect correctness.

See [windowed-aggregation.mmd](diagrams/windowed-aggregation.mmd).

## 7. Example: rolling payment aggregation

Illustrative Java DSL sketch (API details can vary by Kafka Streams version):

```java
KStream<String, PaymentEvent> payments =
    builder.stream("payment-events");

KTable<Windowed<String>, Long> totals =
    payments
        .groupByKey()
        .windowedBy(TimeWindows.ofSizeAndGrace(
            Duration.ofMinutes(5),
            Duration.ofSeconds(30)
        ))
        .aggregate(
            () -> 0L,
            (accountId, event, total) -> total + event.amountMinor(),
            Materialized.as("account-payment-totals")
        );
```

This example assumes the records are correctly keyed by account ID and `amountMinor` is a suitable integer representation. Production code must decide how to handle reversals, duplicate business events, currency, late events and account-level hot keys.

## 8. Joins and enrichment

Kafka Streams supports joins between streams and tables:
- KStream-KStream joins are time/window sensitive.
- KStream-KTable joins enrich each event with the latest table value for its key.
- KStream-GlobalKTable joins can use a lookup key and are useful for replicated reference data.

Example: enrich a payment event with the latest customer risk tier. Ensure key design, table update semantics, retention and data freshness match business requirements.

## 9. Processing guarantees and state

Kafka Streams supports processing guarantee modes including at-least-once and exactly-once variants, depending on the configured version and deployment. Exactly-once processing coordinates Kafka input offsets, output records and state-store changelog updates within Kafka's transactional model.

It does not atomically include arbitrary external API calls or database side effects. Use an outbox/inbox or idempotency strategy for those boundaries.

State stores are commonly backed by local disk and changelog topics. Plan local storage, restoration time, standby replicas (where appropriate), state size, changelog replication and rebalance impact.

## 10. Connect vs Streams vs custom application

| Requirement | Good starting point | Why |
|---|---|---|
| Copy data from a supported database into Kafka | Kafka Connect source | Reusable integration framework |
| Deliver Kafka records to supported storage | Kafka Connect sink | Connector handles integration lifecycle |
| Rename a field or route a record | Connect SMT | Lightweight per-record transform |
| Stateful aggregation/windowing/join | Kafka Streams | Stateful stream-processing library |
| Complex domain workflow with external APIs | Spring Boot consumer/producer service | Explicit domain logic and integration control |
| Custom processing with advanced control | Streams Processor API or custom service | Depends on state, topology and operational needs |

## 11. Banking architecture example

1. Database CDC connector publishes account and payment changes to Kafka.
2. Kafka Streams application joins payment events with a customer risk table.
3. A windowed aggregation computes short-interval transaction velocity per account.
4. The application writes risk indicators to an output topic.
5. A Spring Boot fraud decision service consumes the indicators and applies domain rules.
6. A sink connector exports approved analytical events to a data platform.

Apply PII minimization, encryption, access control, retention, lineage and replay governance across the pipeline. CDC must be designed carefully around database load, transaction-log retention and snapshot behavior.

## 12. Operational checklist

- Set `tasks.max` based on connector capability and external-system capacity.
- In distributed mode, configure stable, unique Connect internal topic names and appropriate replication.
- Secure worker REST endpoints and connector credentials.
- Monitor connector/task state, source lag, sink throughput, retries and dead-letter behavior.
- Validate SMT behavior and error tolerance; do not silently drop critical financial records.
- For Streams, monitor consumer lag, rebalance frequency, state restoration, processing latency and RocksDB/local disk.
- Plan application scaling around partition count and task parallelism.
- Test replay, duplicate events, late events, schema changes and connector restarts.

## 13. Interview questions

1. What is Kafka Connect and when would you use it?
2. Explain worker, connector and task.
3. Compare standalone and distributed mode.
4. What is the difference between source and sink connectors?
5. What are converters and SMTs?
6. When should you avoid SMTs?
7. Explain KStream vs KTable with a banking example.
8. What is a state store and how is it restored?
9. Compare tumbling, hopping and session windows.
10. How does Kafka Streams exactly-once differ from an external database transaction?
11. How would you size Connect tasks and Streams instances?
12. When would you choose a Spring Boot consumer over Kafka Streams?

## Architect's checklist

- [ ] Use Connect for supported integrations, not complex domain workflows.
- [ ] Validate connector vendor/version and source/sink semantics.
- [ ] Choose standalone or distributed mode intentionally.
- [ ] Secure worker APIs, connector configs and external credentials.
- [ ] Use SMTs only for lightweight stateless transformations.
- [ ] Design Streams keys, windows, state stores and retention carefully.
- [ ] Define late-event, duplicate and replay behavior.
- [ ] Document the processing guarantee and external side-effect boundary.

## Exercises

Complete [exercises/README.md](exercises/README.md).
