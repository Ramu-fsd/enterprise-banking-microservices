# Kafka Streams Fraud Detection

Java 21 + Spring Boot + Kafka Streams example for streaming payment transaction analysis and suspicious-activity alerts.

## Rules implemented

1. **High-value transaction:** emit an alert when one transaction amount exceeds the configured threshold (default 10,000).
2. **High transaction velocity:** group by account and count transactions in a 60-second tumbling event-time window. Emit an alert when the count exceeds 3.

The account ID is used as the Kafka key so events for the same account are routed to the same partition and can be aggregated together.

## Architecture

```text
REST API
   |
   v
payment-transactions topic (key = accountId)
   |
   v
Kafka Streams: payment-fraud-detector
   |                                  |
   | high-value filter                | groupBy account + 60s window + count
   v                                  v
HIGH_VALUE_TRANSACTION          HIGH_TRANSACTION_VELOCITY
   \                                  /
    \                                /
     v                              v
          suspicious-payment-alerts
                     |
                     v
             FraudAlertConsumer
```

## Technology

- Java 21
- Spring Boot 3.5.3
- Kafka Streams 3.9.1
- Apache Kafka 3.9.1 (KRaft)
- Maven

## Project layout

```text
07-kafka-streams-fraud-detection/
├── docker-compose.yml
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/example/fraud/
    │   │   ├── api/
    │   │   ├── config/StreamsConfiguration.java
    │   │   ├── consumer/
    │   │   └── model/
    │   └── resources/application.yml
    └── test/java/com/example/fraud/model/
```

## Run on Windows PowerShell

### 1. Start Kafka

```powershell
docker compose up -d
docker compose ps
```

Wait for the broker to be ready.

### 2. Build and run

```powershell
mvn clean test
mvn spring-boot:run
```

The API is available at `http://localhost:8080`.

### 3. Submit a high-value transaction

```powershell
$body = @{
  transactionId = "TX-HIGH-1001"
  accountId = "ACC-100"
  merchantId = "MERCHANT-01"
  amount = 15000.00
  currency = "USD"
} | ConvertTo-Json

Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/transactions" `
  -ContentType "application/json" -Body $body
```

Expected: a `HIGH_VALUE_TRANSACTION` alert is written to `suspicious-payment-alerts` and logged by the alert consumer.

### 4. Trigger velocity detection

Submit at least four transactions with the same `accountId` inside the configured 60-second window. Use distinct transaction IDs:

```powershell
1..4 | ForEach-Object {
  $body = @{
    transactionId = "TX-VELOCITY-$_"
    accountId = "ACC-VELOCITY-01"
    merchantId = "MERCHANT-02"
    amount = 25.00
    currency = "USD"
  } | ConvertTo-Json

  Invoke-RestMethod -Method Post `
    -Uri "http://localhost:8080/api/transactions" `
    -ContentType "application/json" -Body $body
}
```

Expected: once the count crosses 3 for the account/window, a `HIGH_TRANSACTION_VELOCITY` alert is emitted. Window results are event-time based; allow the configured 5-second grace period for late events.

### 5. Inspect Kafka topics

```powershell
docker exec streams-fraud-kafka /opt/kafka/bin/kafka-topics.sh `
  --bootstrap-server localhost:9092 --list
```

Read alerts:

```powershell
docker exec -it streams-fraud-kafka /opt/kafka/bin/kafka-console-consumer.sh `
  --bootstrap-server localhost:9092 `
  --topic suspicious-payment-alerts --from-beginning
```

Stop Kafka:

```powershell
docker compose down
```

## Important Kafka Streams concepts

- **KStream:** an unbounded stream of transaction records.
- **Keying:** account ID is the aggregation key; same-account events need consistent partitioning.
- **Windowing:** groups records by event-time windows rather than processing-time batches.
- **Grace period:** allows a bounded interval for late-arriving records.
- **State store:** the windowed count is materialized in a local state store and backed by Kafka changelog topics.
- **Application ID:** identifies the Streams application, consumer group and internal state resources.
- **Processing guarantee:** this sample uses `at_least_once`; exactly-once v2 is a production exercise.

## Production architecture considerations

1. A fixed threshold is only a demonstration. Real fraud detection needs currency normalization, customer risk profile, merchant category, device/IP signals and contextual rules.
2. Use event timestamps from a trusted source and define out-of-order/late-event behavior explicitly.
3. Tune partitions and key strategy. Account-keying preserves per-account locality but hot accounts can create partition skew.
4. Use `processing.guarantee=exactly_once_v2` when the end-to-end Kafka processing requirements justify it, and configure broker transaction-state replication appropriately.
5. Add schema governance (Avro/Protobuf/JSON Schema), compatibility rules and event versioning.
6. Add DLQ/error handling for malformed events and deserialization failures.
7. Monitor consumer lag, processing latency, state-store/changelog health, rebalance frequency, dropped late records and alert rates.
8. Secure topics with TLS/SASL/ACLs and protect account/customer information.
9. Treat fraud alerts as signals for a downstream decisioning workflow; do not automatically decline payments based only on this toy rule.
10. Plan state-store recovery, standby replicas, rolling upgrades and disaster recovery.

## Architect-level exercises

- Add a sliding window and compare it with tumbling windows.
- Add per-customer rolling spend aggregation.
- Normalize amounts into a common base currency before threshold evaluation.
- Add a merchant-level velocity rule.
- Configure exactly-once v2 and test transactional output behavior.
- Add a REST endpoint to query alert history from a durable alert store.
- Build a replay strategy for historical events and avoid duplicate alert actions.

## Limitations

- One local Kafka broker, no HA.
- Simple fixed rules and in-memory/local Kafka Streams state; no ML model or real fraud decisioning.
- The sample uses `at_least_once`; it does not claim end-to-end exactly-once business effects.
- Alert consumer logs events; it does not persist alerts or trigger payment blocks.
- Maven and Docker commands are provided for your Windows environment; this generated archive has not been run locally.
