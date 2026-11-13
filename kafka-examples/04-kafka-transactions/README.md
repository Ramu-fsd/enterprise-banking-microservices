# Kafka Transactions with Spring Boot

Java 21 + Spring Boot example: Kafka transactional producer, atomic writes to multiple topics, transaction abort, and `read_committed` consumers.

## What it demonstrates

- A transactional producer configured with a unique `transaction-id-prefix`.
- One Kafka transaction writes a payment event and its audit event to two topics.
- A simulated application exception aborts the transaction.
- `read_committed` consumers should only receive committed transactional records.
- `KafkaTransactionManager` integrates Spring transaction support with Kafka producer transactions.

## Stack

Java 21, Spring Boot 3.5.3, Spring Kafka (Boot-managed), Apache Kafka 3.9.1 KRaft, Maven.

## Run on Windows PowerShell

Start Kafka:

```powershell
docker compose up -d
docker compose ps
```

Build and start the application:

```powershell
mvn clean test
mvn spring-boot:run
```

Application URL: `http://localhost:8080`.

### A. Successful committed transaction

```powershell
$body = @{
  paymentId = "PAY-TX-SUCCESS-1001"
  sourceAccount = "ACC-101"
  destinationAccount = "ACC-202"
  amount = 120.00
  currency = "USD"
  simulateFailure = $false
} | ConvertTo-Json

Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/transactional-payments" `
  -ContentType "application/json" -Body $body
```

Expected: one payment event and one audit event are sent in the same Kafka transaction. The two `read_committed` listeners log both.

### B. Simulate an abort

```powershell
$body = @{
  paymentId = "PAY-TX-ABORT-1002"
  sourceAccount = "ACC-101"
  destinationAccount = "ACC-303"
  amount = 450.00
  currency = "USD"
  simulateFailure = $true
} | ConvertTo-Json

try {
  Invoke-RestMethod -Method Post `
    -Uri "http://localhost:8080/api/transactional-payments" `
    -ContentType "application/json" -Body $body
} catch {
  Write-Host "Expected simulated failure: $($_.Exception.Message)"
}
```

Expected: the exception is raised after both send operations. The Kafka transaction interceptor rolls back the transaction. Neither `read_committed` listener should receive either aborted record. The API returns an error for this deliberately simulated failure.

## Inspect Kafka

List topics:

```powershell
docker exec kafka-transactions /opt/kafka/bin/kafka-topics.sh `
  --bootstrap-server localhost:9092 --list
```

Read committed payment records:

```powershell
docker exec -it kafka-transactions /opt/kafka/bin/kafka-console-consumer.sh `
  --bootstrap-server localhost:9092 `
  --topic payment-events-transactional --from-beginning `
  --isolation-level read_committed
```

Read committed audit records:

```powershell
docker exec -it kafka-transactions /opt/kafka/bin/kafka-console-consumer.sh `
  --bootstrap-server localhost:9092 `
  --topic payment-audit-events --from-beginning `
  --isolation-level read_committed
```

For comparison, run another consumer with `--isolation-level read_uncommitted` to inspect aborted transactional records. Do not use that isolation level for business consumers that must ignore aborted writes.

Stop Kafka:

```powershell
docker compose down
```

## Key concepts

### Kafka transaction guarantee

A Kafka producer transaction can atomically commit or abort records written to multiple Kafka partitions/topics. A `read_committed` consumer does not return records from aborted transactions.

### `transaction-id-prefix`

Spring Kafka uses this prefix to create transactional producer IDs. Concurrent application instances must have unique prefixes to avoid producer fencing. This local example uses `${random.uuid}` to make the prefix unique at startup.

### Isolation levels

| Isolation level | Visibility |
|---|---|
| `read_uncommitted` | Committed and aborted transactional records |
| `read_committed` | Only committed transactional records |

A `read_committed` consumer can be held behind the Last Stable Offset while an earlier transaction remains open.

### Kafka transaction vs database transaction

Kafka transactions do not create one distributed ACID transaction across Kafka and PostgreSQL/Oracle. If a business operation updates a database and publishes to Kafka, use an Outbox pattern or another explicitly designed consistency strategy. Project 05 covers the Outbox pattern.

## Production considerations

- Use unique transactional ID prefixes across active instances.
- Configure transaction-state replication and ISR for cluster availability; this single-broker compose setup is for learning only.
- Keep transactions short; long-running transactions can hold back the Last Stable Offset.
- Tune transaction timeout to align with broker settings.
- Monitor transaction aborts, producer fencing, retries, request latency and consumer lag.
- Kafka transactions do not make external database or payment-provider side effects exactly once.
- Kafka exactly-once semantics apply to Kafka read-process-write flows when configured correctly; external side effects need separate consistency and idempotency design.

## Architect-level exercises

1. Add Kafka Streams with `processing.guarantee=exactly_once_v2`.
2. Build a transactional consume-process-produce flow and explain offset commits.
3. Compare Kafka transactions with idempotent producer semantics.
4. Implement PostgreSQL update + Kafka publish using the Outbox pattern.
5. Run two app instances and validate unique transactional ID prefixes and producer fencing.

## Limitations

- One local broker with replication factor 1; no broker HA.
- This demonstrates atomic Kafka writes to two topics, not a distributed transaction with a database.
- Consumers only log events; no external side effects.
- The project has not been executed in your Windows environment; run the commands above to validate Maven and Docker locally.
