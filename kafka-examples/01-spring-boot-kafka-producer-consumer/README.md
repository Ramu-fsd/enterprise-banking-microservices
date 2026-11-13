# 01. Spring Boot Kafka Producer and Consumer

A small, runnable Java 21 + Spring Boot application demonstrating a REST endpoint that publishes a payment event to Kafka and a Kafka listener that consumes it.

## What this project demonstrates

- Spring Boot and Spring for Apache Kafka.
- Kafka producer using `KafkaTemplate`.
- Kafka consumer using `@KafkaListener`.
- JSON serialization/deserialization.
- Topic creation with three partitions.
- `paymentId` as the Kafka record key.
- Producer acknowledgement and idempotence settings.
- Local Kafka in KRaft mode using Docker Compose.

This is a learning starter, not a production payment service. The consumer only logs the event. It does not post ledger entries or invoke a payment gateway.

## Prerequisites

- JDK 21
- Maven 3.9+
- Docker Desktop with Docker Compose
- Windows PowerShell (commands below)

Verify:

```powershell
java -version
mvn -version
docker version
docker compose version
```

## 1. Start Kafka

From this project directory:

```powershell
docker compose up -d
docker compose ps
docker compose logs -f kafka
```

The local broker is available at `localhost:9092`. This Compose setup is a single-node development cluster with replication factor 1. It is not suitable for production or durability testing.

Wait until the broker health check passes before starting the application.

## 2. Run the Spring Boot application

Open a second PowerShell terminal in the project directory:

```powershell
mvn clean spring-boot:run
```

The application starts on `http://localhost:8080`.

## 3. Publish a payment event

Open another PowerShell terminal and run:

```powershell
$body = @{
  paymentId = "PAY-10001"
  accountId = "ACC-90001"
  amountMinor = 125000
  currency = "INR"
} | ConvertTo-Json

Invoke-RestMethod `
  -Method Post `
  -Uri "http://localhost:8080/api/events/payment" `
  -ContentType "application/json" `
  -Body $body
```

Example response:

```json
{
  "eventId": "generated-uuid",
  "topic": "payment-events",
  "partition": 1,
  "offset": 0,
  "status": "PUBLISHED"
}
```

The actual partition and offset are assigned by Kafka and will vary.

## 4. Verify consumer output

Look at the Spring Boot terminal. You should see a log similar to:

```text
Consumed payment event: eventId=..., paymentId=PAY-10001, accountId=ACC-90001, amountMinor=125000, currency=INR, status=INITIATED
```

Publish several events with the same `paymentId` and observe that Kafka consistently routes that key to the same partition while the partition mapping remains unchanged.

## 5. Inspect topic and records

List topics:

```powershell
docker exec banking-kafka /opt/kafka/bin/kafka-topics.sh `
  --bootstrap-server localhost:9092 --list
```

Describe the topic:

```powershell
docker exec banking-kafka /opt/kafka/bin/kafka-topics.sh `
  --bootstrap-server localhost:9092 --describe --topic payment-events
```

Read records from the beginning:

```powershell
docker exec -it banking-kafka /opt/kafka/bin/kafka-console-consumer.sh `
  --bootstrap-server localhost:9092 `
  --topic payment-events `
  --from-beginning
```

The console consumer output is JSON because the application uses Spring Kafka's JSON serializer.

## 6. Stop the environment

Stop containers:

```powershell
docker compose down
```

Remove the broker container and its ephemeral data (this Compose file does not mount a persistent volume):

```powershell
docker compose down -v
```

## Project structure

```text
01-spring-boot-kafka-producer-consumer/
├── docker-compose.yml
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/example/banking/kafka/
    │   │   ├── KafkaProducerConsumerApplication.java
    │   │   ├── api/
    │   │   │   ├── PaymentEventController.java
    │   │   │   └── PaymentEventRequest.java
    │   │   ├── config/
    │   │   │   └── KafkaTopicConfig.java
    │   │   ├── model/
    │   │   │   └── PaymentEvent.java
    │   │   └── service/
    │   │       ├── PaymentEventConsumer.java
    │   │       └── PaymentEventProducer.java
    │   └── resources/application.yml
    └── test/java/com/example/banking/kafka/
        └── KafkaProducerConsumerApplicationTests.java
```

## Important implementation notes

- `paymentId` is used as the Kafka key. Kafka ordering is guaranteed only within a partition.
- `acks=all` and `enable.idempotence=true` improve producer reliability. They do not provide exactly-once business processing.
- The local topic uses one replica because this is a single-broker lab. Production durability requires a multi-broker design and appropriate `replication.factor`, `min.insync.replicas` and producer settings.
- The consumer uses manual record acknowledgement mode with auto-commit disabled. The listener container acknowledges after successful listener completion; production error handling and retry/DLT policy still need to be designed.
- No input validation, authentication, authorization, schema registry, outbox, inbox or business idempotency is implemented yet. These are deliberate next learning steps.
- Never use real customer data, live payment credentials or production endpoints in this lab.

## Exercises

1. Publish 10 events with the same `paymentId`. Compare their partition numbers.
2. Publish events with different payment IDs. Observe distribution across partitions.
3. Change the consumer group ID and explain why the new group can read the retained records from the beginning.
4. Stop the consumer, publish events, restart it and observe backlog processing.
5. Add request validation for required fields and positive `amountMinor`.
6. Add a second consumer group and explain independent consumption.
7. Add a retry topic and DLT in a later exercise.
8. Replace log-only handling with a database-backed idempotent consumer.

## Troubleshooting

| Symptom | Checks |
|---|---|
| Connection refused | Kafka container health, port 9092, advertised listener |
| App starts but no consumer log | Topic name, listener startup, consumer group and deserialization errors |
| Serialization/deserialization error | Producer and consumer JSON serializer settings and trusted package |
| Docker command fails | Docker Desktop running and Compose available |
| Maven build fails | JDK 21, Maven version and dependency repository access |
