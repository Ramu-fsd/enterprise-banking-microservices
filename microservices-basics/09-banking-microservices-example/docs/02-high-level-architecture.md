# High-level architecture

## Logical components

| Component | Responsibility | Data ownership |
|---|---|---|
| Channel / BFF | Web/mobile-specific aggregation | None |
| API Gateway | Routing, edge policies, throttling | None |
| Identity Provider | Authentication and token issuance | Identity records |
| Customer Service | Customer profile and lifecycle | Customer DB |
| Account Service | Account lifecycle and account metadata | Account DB |
| Payment Service | Payment request and workflow state | Payment DB |
| Risk Service | Risk decision and signals | Risk DB / model data |
| Ledger Service | Immutable financial postings and balances/ledger views | Ledger DB |
| Notification Service | Delivery preferences and notification status | Notification DB |
| Kafka | Event distribution and buffering | Retained event log |

## Logical request path

Client -> DNS / WAF -> Load Balancer -> API Gateway -> domain service.

The Gateway validates token-level concerns and routes requests. Domain services still enforce authorization and business rules. Do not make the Gateway the owner of business logic.

## Service communication

- REST: account inquiry, payment command acceptance, synchronous risk decision when business rules require it.
- Kafka: payment accepted, risk decision completed, ledger posted, payment completed, notification requested.
- Service discovery / platform DNS: locate service endpoints.
- Centralized configuration and secret management: externalize environment-specific configuration and credentials.

See `../diagrams/banking-microservices-hld.mmd`.
