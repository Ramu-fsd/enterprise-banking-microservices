# 10. Schema Registry, Avro and Schema Evolution

## Why this matters

Kafka transports bytes. Producers and consumers need an agreed event contract to interpret those bytes. In a banking platform, independently deployed services must evolve payment, account and fraud events without silently breaking downstream consumers.

A **schema** defines the structure and types of a record. **Avro** is a compact, schema-based serialization format. A **Schema Registry** stores versioned schemas and supports compatibility checks before a new schema is used.

## Learning objectives

- Explain why a schema registry is useful in an event-driven architecture.
- Understand Avro records, fields, unions, defaults and reader/writer schema resolution.
- Explain schema IDs and how serializers/deserializers use them.
- Compare BACKWARD, FORWARD, FULL and transitive compatibility.
- Choose a subject naming strategy and design safe event evolution.
- Diagnose common producer/consumer schema failures.

## 1. Schema Registry flow

1. A producer creates a domain event using its schema.
2. The Avro serializer obtains or registers the schema under a subject.
3. The registry returns a schema ID; the serialized record carries a reference to that ID in the format expected by the serializer.
4. Kafka stores and transports the serialized bytes. Kafka brokers do not need to interpret the Avro record.
5. A consumer deserializer reads the schema ID, retrieves/caches the writer schema, and resolves the record against the consumer's reader schema.
6. Compatibility policy can reject an incompatible schema registration before the producer starts publishing it.

The registry is a separate service from the Kafka brokers. Configure availability, authentication, TLS, backups and monitoring for it as a production dependency.

See [schema-registry-flow.mmd](diagrams/schema-registry-flow.mmd).

## 2. Avro record essentials

An Avro record typically declares:
- `type`: `record`
- `name` and optionally `namespace`
- `fields`: ordered field definitions with names and types

Common Avro types include `string`, `int`, `long`, `boolean`, `double`, `bytes`, records, arrays, maps, enums, and unions.

A nullable string with a default null is commonly written as:

```json
{ "name": "channel", "type": ["null", "string"], "default": null }
```

The default is important for schema resolution when a reader expects a field absent from older writer data. A union's default must match its first branch, so `null` comes first when the default is `null`.

Example files:
- [payment-event-v1.avsc](examples/payment-event-v1.avsc)
- [payment-event-v2.avsc](examples/payment-event-v2.avsc)

## 3. Schema IDs and subjects

A **schema ID** identifies a registered schema version in the registry. The serialized payload format is serializer/registry-specific; consumers should use the matching Avro deserializer rather than manually assuming a wire layout.

A **subject** is the registry namespace under which schemas are versioned and compatibility is enforced. Common subject naming strategies include:

- **TopicNameStrategy**: normally creates `<topic>-key` and `<topic>-value` subjects. Convenient when a topic has one primary value contract.
- **RecordNameStrategy**: uses the fully qualified Avro record name. Useful when multiple record types are intentionally written to a topic.
- **TopicRecordNameStrategy**: combines topic and record name, isolating a record contract per topic.

Choose deliberately. Subject naming affects compatibility boundaries and schema reuse. Do not change strategies casually in an established platform.

## 4. Compatibility modes

Compatibility is directional and describes whether data written with one schema can be read using another schema.

| Mode | Core guarantee | Typical use |
|---|---|---|
| BACKWARD | New reader can read data written with the previous writer schema | Upgrade consumers/readers before or with producers |
| FORWARD | Previous reader can read data written with the new writer schema | Upgrade producers/writers while old readers remain |
| FULL | Both backward and forward compatibility | Safer rolling deployments where both directions matter |
| BACKWARD_TRANSITIVE | New schema is backward compatible with all prior versions | Long-lived retained event history |
| FORWARD_TRANSITIVE | New schema is forward compatible with all prior versions | Long-lived mixed-version consumers |
| FULL_TRANSITIVE | Both directions against all prior versions | Strongest common evolution constraint |

Non-transitive modes generally compare with the latest registered version; transitive modes compare with all earlier versions in the subject. Exact behavior and supported configuration names should be checked against the deployed registry product/version.

See [compatibility-matrix.md](examples/compatibility-matrix.md).

## 5. Practical evolution rules

Usually safe patterns (subject to selected compatibility mode and actual schema):
- Add a field with a suitable default when older records do not contain it.
- Add a nullable field with `default: null`.
- Remove a field only after understanding old/new reader behavior and compatibility direction.
- Keep field names and types stable where possible.
- Use a new field for changed meaning rather than silently repurposing an existing field.
- Use a new event type or versioned contract for breaking semantic changes.

Risky or breaking patterns:
- Add a required field without a default when older records lack it.
- Rename a field without an alias or migration plan.
- Change a field type incompatibly.
- Change units or meaning while keeping the same field name (for example, cents to dollars).
- Reorder business meaning or reinterpret enum values without a consumer migration plan.

Schema compatibility is not the same as business-semantic compatibility. A structurally compatible change can still break downstream logic.

## 6. Banking payment event example

The sample V1 event contains an event ID, payment ID, amount and currency. V2 adds an optional `channel` field with a null default and an `eventVersion` field with a default.

Architectural points:
- Prefer integer minor units (for example, `amountMinor: long`) over floating-point money in real financial contracts. The supplied simple example uses `double` only to keep the introductory schema compact; do not copy that choice into a production ledger/payment contract.
- Define currency scale and rounding rules explicitly.
- Include stable identifiers, event time, producer/source metadata and correlation/trace context where required by the platform contract.
- Define PII classification, retention, encryption and access controls for every field.
- Keep event schemas immutable once published; evolve by adding compatible fields or introducing a new contract.

## 7. Spring Boot / Spring Kafka configuration sketch

Illustrative configuration only; exact property names depend on the serializer and registry client version:

```yaml
spring:
  kafka:
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: io.confluent.kafka.serializers.KafkaAvroSerializer
    consumer:
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: io.confluent.kafka.serializers.KafkaAvroDeserializer
      properties:
        specific.avro.reader: true

# Supply registry URL and credentials through environment-specific secret injection.
# Do not commit registry credentials, API keys, keystores or passwords.
```

For a Confluent serializer, the registry URL and authentication/TLS settings are typically supplied as client properties. Keep secrets in Vault or an equivalent secret manager and inject them at runtime.

## 8. Production controls

- Enforce compatibility checks in CI/CD before schema registration.
- Review schema changes as API changes; require producer and consumer owner approval.
- Test old-writer/new-reader and new-writer/old-reader combinations required by the compatibility policy.
- Monitor registry availability, request latency, authentication failures and cache behavior.
- Cache schemas in clients; avoid a registry lookup for every record.
- Plan registry disaster recovery and schema export/backup.
- Do not delete old schemas merely because the current producer no longer uses them; retained Kafka data may still require them.
- Document ownership, subject naming, compatibility policy and deprecation timelines.

## 9. Troubleshooting checklist

| Symptom | Likely area to inspect |
|---|---|
| Registration rejected | Compatibility policy, subject selection, field/default changes |
| Consumer cannot resolve schema ID | Registry reachability, auth/TLS, missing/deleted schema |
| Deserialization error | Wrong deserializer, wrong subject/schema, malformed payload, incompatible reader |
| New field appears null/default | Older writer schema did not contain the field |
| Works in dev but fails in prod | Different registry, subject strategy, compatibility setting or credentials |
| Duplicate subjects/versions | Inconsistent subject naming strategy or deployment configuration |

## 10. Interview questions

1. Why use Schema Registry when Kafka already stores messages?
2. What is the difference between a schema ID and a subject?
3. Explain Avro writer schema and reader schema resolution.
4. Compare BACKWARD, FORWARD and FULL compatibility.
5. What does transitive compatibility change?
6. Why should a nullable field put `null` first when its default is null?
7. What happens if a required field is added without a default?
8. How would you roll out a payment event schema change across independently deployed services?
9. Why is schema compatibility not enough to guarantee business compatibility?
10. How do you secure and make Schema Registry highly available?

## Architect's checklist

- [ ] Select the subject naming strategy intentionally.
- [ ] Set compatibility per event contract based on rollout and retention needs.
- [ ] Validate schema changes in CI before deployment.
- [ ] Test compatibility against retained historical events.
- [ ] Store credentials and TLS material outside source control.
- [ ] Define schema ownership and deprecation policy.
- [ ] Use precise money types and explicit business semantics.
- [ ] Keep Kafka event contracts backward-evolvable wherever possible.

## Exercises

Work through [exercises/README.md](exercises/README.md).
