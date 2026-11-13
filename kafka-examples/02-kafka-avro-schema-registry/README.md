# 02. Kafka Avro + Schema Registry

A Java 21 and Spring Boot project that publishes and consumes Avro payment events using Confluent Schema Registry.

## What this project demonstrates

- Apache Kafka in local KRaft mode.
- Confluent Schema Registry.
- Avro schema files (`.avsc`) and Maven code generation.
- `KafkaAvroSerializer` and `KafkaAvroDeserializer`.
- Schema IDs stored with serialized Kafka records by the Confluent wire format.
- Subject naming with the default `TopicNameStrategy`.
- Compatibility validation using Schema Registry REST API.
- V1 and V2 payment event contract examples.

This is a local learning environment. It is not a production-grade banking deployment.

## Prerequisites

- JDK 21
- Maven 3.9+
- Docker Desktop with Docker Compose
- PowerShell

Check versions:

```powershell
java -version
mvn -version
docker version
docker compose version
```

## Project structure

```text
02-kafka-avro-schema-registry/
├── .gitignore
├── README.md
├── pom.xml
├── docker-compose.yml
├── scripts/
│   ├── check-registry.ps1
│   └── check-compatibility.ps1
└── src/
    ├── main/
    │   ├── avro/
    │   │   ├── payment-event-v1.avsc
    │   │   └── payment-event.avsc
    │   ├── java/com/example/banking/kafka/
    │   │   ├── KafkaAvroSchemaRegistryApplication.java
    │   │   ├── api/
    │   │   │   ├── PaymentEventController.java
    │   │   │   └── PaymentEventRequest.java
    │   │   ├── config/KafkaTopicConfig.java
    │   │   └── service/
    │   │       ├── PaymentEventProducer.java
    │   │       └── PaymentEventConsumer.java
    │   └── resources/application.yml
    └── test/java/com/example/banking/kafka/
        └── AvroSchemaTest.java
```

## 1. Start Kafka and Schema Registry

From the project directory:

```powershell
docker compose up -d
docker compose ps
```

Kafka is exposed to your Windows host at `localhost:9092`. Schema Registry is exposed at `http://localhost:8081`. Containers communicate with Kafka using `kafka:29092`.

Wait for both services to become healthy/ready. Check logs if necessary:

```powershell
docker compose logs -f kafka
docker compose logs -f schema-registry
```

Check Schema Registry:

```powershell
Invoke-RestMethod -Uri "http://localhost:8081/subjects"
```

Initially, the response should be an empty list.

## 2. Generate Avro Java classes and build

```powershell
mvn clean test
```

The Avro Maven plugin generates Java sources from `src/main/avro/payment-event.avsc` during the build. The generated class is `com.example.banking.events.PaymentEvent` under `target/generated-sources/avro`.

Do not edit generated Java classes manually. Edit the `.avsc` schema and rebuild.

## 3. Run the application

```powershell
mvn spring-boot:run
```

The application starts at `http://localhost:8080`.

## 4. Publish an Avro payment event

In another PowerShell terminal:

```powershell
$body = @{
  paymentId = "PAY-AVRO-10001"
  accountId = "ACC-90001"
  amountMinor = 125000
  currency = "INR"
  channel = "MOBILE"
} | ConvertTo-Json

Invoke-RestMethod `
  -Method Post `
  -Uri "http://localhost:8080/api/avro/payments" `
  -ContentType "application/json" `
  -Body $body
```

The producer serializes the generated Avro record. With `auto.register.schemas=true`, the serializer registers the schema under the default value subject `payment-events-avro-value` if it is not already registered.

## 5. Verify subject and schema version

Run:

```powershell
.\scripts\check-registry.ps1
```

Or use REST directly:

```powershell
Invoke-RestMethod -Uri "http://localhost:8081/subjects"
Invoke-RestMethod -Uri "http://localhost:8081/subjects/payment-events-avro-value/versions"
```

Fetch the latest schema:

```powershell
Invoke-RestMethod `
  -Uri "http://localhost:8081/subjects/payment-events-avro-value/versions/latest"
```

The exact schema ID and version are assigned by Schema Registry and will vary by registry state.

## 6. Verify consumer output

Look at the Spring Boot console. The consumer uses `KafkaAvroDeserializer` with `specific.avro.reader=true`, so it receives the generated `PaymentEvent` class.

The serializer writes a schema identifier into the Confluent Avro wire format. The deserializer uses that identifier to retrieve/cache the writer schema and resolve the record.

## 7. Understand V1 → V2 compatibility

- `payment-event-v1.avsc` represents the original event contract.
- `payment-event.avsc` is the V2 schema used to generate the application's Java class.
- V2 adds `channel` and `riskScore` as nullable fields with `null` defaults.
- The default Schema Registry compatibility level in this Compose setup is `BACKWARD`.

A new reader using V2 can read records written with V1 because the new reader can supply defaults for fields absent from old records.

To validate the current V2 schema against the latest registered subject version:

```powershell
.\scripts\check-compatibility.ps1
```

This checks the supplied V2 schema against the subject's latest version. The subject must already exist for a meaningful latest-version comparison.

Important: The running application currently publishes V2 records. The V1 schema is included for compatibility study and validation; this starter does not yet expose a V1 producer endpoint. To test actual V1-writer/V2-reader resolution, add a V1 producer using a `GenericRecord` built with the V1 schema, register it under the same subject, and consume with a V2 reader. Do not assume that merely storing both schema files proves runtime evolution.

## 8. Important concepts

### Subject naming
Default `TopicNameStrategy` uses `<topic>-key` and `<topic>-value`. For this project, the value subject is `payment-events-avro-value`.

### Compatibility
Registry compatibility is directional. `BACKWARD` checks whether the new schema can read data written with the previous schema. Transitive policies compare against all previous versions rather than only the latest.

### Money representation
The example uses `amountMinor` as a `long` (for example, paise for INR), rather than floating-point values. Define currency scale and rounding rules explicitly in a real contract.

### Production considerations
- Disable automatic schema registration in tightly governed production pipelines and register approved schemas through CI/CD.
- Use authentication and TLS for Schema Registry.
- Store registry credentials in Vault or an approved secret manager.
- Configure multi-broker Kafka with appropriate replication and `min.insync.replicas`.
- Define subject naming and compatibility policy intentionally.
- Validate schema and business semantics; structural compatibility does not guarantee semantic compatibility.
- Do not commit real secrets or customer data.

## 9. Stop the environment

```powershell
docker compose down
```

This local setup uses container-local storage. Removing containers can remove local broker/registry state.

## Exercises

1. Publish multiple events and inspect the subject version.
2. Add an optional `sourceSystem` field with a default and rebuild.
3. Add a required field without a default and run compatibility validation.
4. Change compatibility from BACKWARD to FULL and compare the result.
5. Change the subject strategy and observe the subject names.
6. Implement a V1 `GenericRecord` producer and consume it with the V2 specific reader.
7. Turn off auto registration and pre-register the schema using a controlled script.
8. Add schema validation to a Maven/CI pipeline.

## Troubleshooting

| Symptom | Checks |
|---|---|
| Schema Registry unavailable | Container logs, Kafka health, port 8081 |
| Serializer cannot reach registry | `schema.registry.url`, host port, registry readiness |
| Schema registration rejected | Subject name, compatibility level and schema defaults |
| Generated class not found | Run `mvn clean compile`; check Avro Maven plugin output |
| Deserialization error | Matching subject/schema ID, generated record class and `specific.avro.reader` |
| Kafka connection refused | Advertised listeners and port 9092 |
