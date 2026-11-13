# 09 — Kafka Security: SSL, SASL and ACLs

## Learning objectives

- Distinguish encryption, authentication, and authorization.
- Understand TLS/SSL for encryption in transit and broker identity verification.
- Understand common SASL mechanisms used for client authentication.
- Explain Kafka ACLs and least-privilege access.
- Design secure producer and consumer access for enterprise banking workloads.

## 1. Kafka security layers

Kafka security commonly combines three controls:

| Control | Question answered | Typical mechanism |
|---|---|---|
| Encryption in transit | Can network traffic be read or modified by an unauthorized party? | TLS |
| Authentication | Who is connecting? | TLS client certificates or SASL |
| Authorization | What is this identity allowed to do? | Kafka ACLs |

TLS does not automatically authorize a client to read or write a topic. Authentication identifies a principal; authorization evaluates permissions for that principal.

## 2. TLS / SSL

Kafka uses TLS to protect network communication and authenticate the broker to clients. Mutual TLS (mTLS) can additionally require clients to present certificates.

```mermaid
flowchart LR
  App["Producer / Consumer"] <-->|"TLS protected connection"| Broker["Kafka Broker"]
  App -. "Client certificate for mTLS" .-> Broker
  Broker -. "Broker certificate" .-> App
```

Common trust material:

- Keystore: contains a private key and certificate chain used by a process.
- Truststore: contains trusted CA certificates or certificates used to validate peers.
- Certificate authority (CA): issues and signs certificates.
- SAN (Subject Alternative Name): identifies hostnames/IPs covered by a certificate.

Operational requirements include certificate issuance, secure private-key storage, expiry monitoring, rotation, and trust-chain management. Never commit real keystores, private keys, passwords, or production certificates to Git.

## 3. SASL authentication

SASL provides a framework for client authentication. Common Kafka mechanisms include:

| Mechanism | Description | Consideration |
|---|---|---|
| `PLAIN` | Username/password exchange | Use only over TLS; protect credentials |
| `SCRAM-SHA-256` | Challenge-response password authentication | Requires credential provisioning and secure storage |
| `SCRAM-SHA-512` | Stronger SCRAM hash variant | Validate broker/client support and policy |
| `GSSAPI` | Kerberos-based authentication | Common in Kerberos-integrated environments |
| `OAUTHBEARER` | OAuth bearer-token authentication | Requires secure token issuance, validation, and refresh design |

Mechanism availability and configuration depend on Kafka version and deployment distribution. Choose one approved by the platform/security team.

## 4. Authentication configuration examples

### SASL/SCRAM over TLS — illustrative client properties

```properties
security.protocol=SASL_SSL
sasl.mechanism=SCRAM-SHA-512
sasl.jaas.config=org.apache.kafka.common.security.scram.ScramLoginModule required username="payment-service" password="${KAFKA_PASSWORD}";
ssl.truststore.location=/etc/kafka/secrets/client.truststore.p12
ssl.truststore.password=${TRUSTSTORE_PASSWORD}
ssl.truststore.type=PKCS12
```

Do not hardcode actual credentials in application properties or source control. Inject secrets at runtime using an approved secret manager or platform secret mechanism. Avoid exposing expanded JAAS strings in logs.

### mTLS — illustrative client properties

```properties
security.protocol=SSL
ssl.keystore.location=/etc/kafka/secrets/client.keystore.p12
ssl.keystore.password=${KEYSTORE_PASSWORD}
ssl.key.password=${PRIVATE_KEY_PASSWORD}
ssl.truststore.location=/etc/kafka/secrets/client.truststore.p12
ssl.truststore.password=${TRUSTSTORE_PASSWORD}
ssl.keystore.type=PKCS12
ssl.truststore.type=PKCS12
```

mTLS requires broker-side listener configuration to request and validate client certificates. Certificate-to-principal mapping and authorization must also be configured. This client snippet alone does not enable mTLS end to end.

## 5. Authorization with ACLs

Kafka ACLs authorize principals to perform operations on resources such as topics, consumer groups, and clusters.

Common operations include:

- `READ`
- `WRITE`
- `CREATE`
- `DELETE`
- `ALTER`
- `DESCRIBE`
- `CLUSTER_ACTION`
- `IDEMPOTENT_WRITE`

Prefer least privilege:
- Payment producer: write to its required topic; describe only where required.
- Fraud consumer: read its topic and use its dedicated consumer group.
- Notification consumer: read the event topic using a separate group.
- Platform operator: administrative rights only for approved operational identities.

Example commands (syntax can vary by Kafka version and authorizer configuration):

```bash
# Add a producer ACL for a topic
kafka-acls.sh --bootstrap-server broker1:9093 \
  --command-config admin-client.properties \
  --add --allow-principal User:payment-service \
  --operation Write --operation Describe \
  --topic payment-events

# Add a consumer ACL for a topic and group
kafka-acls.sh --bootstrap-server broker1:9093 \
  --command-config admin-client.properties \
  --add --allow-principal User:fraud-service \
  --operation Read --operation Describe \
  --topic payment-events

kafka-acls.sh --bootstrap-server broker1:9093 \
  --command-config admin-client.properties \
  --add --allow-principal User:fraud-service \
  --operation Read \
  --group fraud-service
```

Validate resource patterns, group permissions, cluster defaults, and authorizer behavior before applying commands. A producer/consumer may need additional permissions depending on topic auto-creation, idempotence, transactions, and metadata operations.

## 6. Spring Boot configuration example

```yaml
spring:
  kafka:
    bootstrap-servers: ${KAFKA_BOOTSTRAP_SERVERS}
    properties:
      security.protocol: SASL_SSL
      sasl.mechanism: SCRAM-SHA-512
      sasl.jaas.config: ${KAFKA_SASL_JAAS_CONFIG}
      ssl.truststore.location: ${KAFKA_TRUSTSTORE_LOCATION}
      ssl.truststore.password: ${KAFKA_TRUSTSTORE_PASSWORD}
      ssl.truststore.type: PKCS12
```

Use a secret manager or orchestrator secret injection for sensitive values. Do not put credentials in ConfigMaps or plain-text Git configuration. Validate Spring Kafka property binding for the application version.

## 7. Banking security architecture

```mermaid
flowchart TB
  subgraph Workloads
    P["Payment Service"]
    F["Fraud Service"]
    N["Notification Service"]
  end
  subgraph SecureKafka["Kafka security boundary"]
    TLS["TLS listener / broker identity"]
    AUTH["SASL or mTLS authentication"]
    ACL["Principal authorization via ACLs"]
    TOPIC["payment-events topic"]
  end
  P --> TLS
  F --> TLS
  N --> TLS
  TLS --> AUTH --> ACL --> TOPIC
```

Security design points:

- Separate service identities; do not share one application credential across services.
- Use TLS for client-to-broker and broker-to-broker traffic.
- Use approved SASL or mTLS authentication.
- Apply topic and group ACLs with least privilege.
- Rotate credentials and certificates with overlap and rollback plans.
- Restrict broker listener exposure through network policy/firewalls.
- Audit ACL changes and privileged operations.
- Minimize sensitive data in event payloads and logs.

## 8. Secrets and certificate rotation

A safe rotation process generally includes:

1. Issue new credential/certificate.
2. Distribute it securely while the old credential remains valid.
3. Update clients or brokers in a controlled rollout.
4. Verify authentication and authorization.
5. Revoke the old credential after all dependencies have migrated.
6. Monitor failures and retain a rollback path.

Exact sequence depends on SASL mechanism, CA trust, certificate mapping, broker configuration, and platform capabilities. Coordinate with the security and Kafka operations teams.

## 9. Common interview questions

1. What is the difference between TLS, SASL, and ACLs?
2. What is the difference between a truststore and a keystore?
3. What is mTLS?
4. Why should SASL/PLAIN be protected with TLS?
5. What is SCRAM?
6. How do Kafka ACLs work?
7. How would you give a payment producer write-only access?
8. How would you give a fraud consumer access to a topic and consumer group?
9. How do you rotate Kafka credentials without downtime?
10. What are the risks of storing JAAS credentials in Git?

## 10. Hands-on exercises

- Draw a Kafka security boundary with TLS, SASL, and ACL layers.
- Create separate identities for payment producer and fraud consumer.
- Draft least-privilege ACLs for topic and consumer group access.
- Compare SASL/SCRAM and mTLS for a regulated banking platform.
- Write a certificate rotation runbook.
- Identify secrets that must never be committed to Git.
- Explain the difference between broker authentication and topic authorization.

## Solution Architect checklist

- Define trusted network boundaries and listener exposure.
- Encrypt client-broker and broker-broker communication.
- Select an approved authentication mechanism.
- Map identities to principals consistently.
- Apply least-privilege topic/group/cluster ACLs.
- Protect private keys, passwords, tokens, and trust material.
- Automate certificate/credential expiry monitoring and rotation.
- Audit administrative access and ACL changes.
- Test authorization failures and credential rotation before production.

## Further reading

- [Kafka security documentation](https://kafka.apache.org/documentation/#security)
- [Kafka ACL command reference](https://kafka.apache.org/documentation/#security_authz_cli)

## Next section

**10 — Schema Registry, Avro and Schema Evolution**
