# Communication flow diagrams

## REST request-response

```mermaid
sequenceDiagram
    participant Client
    participant PaymentAPI
    participant AccountAPI
    Client->>PaymentAPI: POST /payments
    PaymentAPI->>AccountAPI: Validate account
    AccountAPI-->>PaymentAPI: Account status
    PaymentAPI-->>Client: HTTP response
```

## Kafka event-driven flow

```mermaid
sequenceDiagram
    participant PaymentAPI
    participant Kafka
    participant NotificationConsumer
    PaymentAPI->>Kafka: Publish PaymentAccepted
    Kafka-->>PaymentAPI: Broker acknowledgement
    Note over PaymentAPI: API can complete without waiting for notification
    Kafka->>NotificationConsumer: Deliver event
    NotificationConsumer->>NotificationConsumer: Process notification event
```

## Important distinction

A broker acknowledgement confirms broker-side acceptance under the configured acknowledgement and replication settings. It does not prove that every consumer completed its work.
