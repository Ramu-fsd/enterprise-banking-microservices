# API Request Flows

## 1. Browser account inquiry

```mermaid
sequenceDiagram
    participant B as Browser
    participant D as DNS
    participant W as WAF / ALB
    participant G as Gateway
    participant I as PingFederate / JWKS
    participant A as Account Service
    participant DB as Account DB

    B->>D: Resolve api.bank.example
    D-->>B: Edge address
    B->>W: HTTPS GET /api/v1/accounts/123 + Bearer token
    W->>G: Forward protected request
    G->>I: Retrieve/cache signing keys as required
    G->>G: Validate JWT, audience, expiry, scope
    G->>A: mTLS GET /accounts/123 + trusted identity context
    A->>A: Check caller may access account 123
    A->>DB: Read account view
    DB-->>A: Account data
    A-->>G: Minimal response
    G-->>B: HTTPS response + correlation ID
```

## 2. Payment initiation

```mermaid
sequenceDiagram
    participant C as Client
    participant G as Gateway
    participant P as Payment Service
    participant DB as Payment DB
    participant O as Outbox Relay
    participant K as Kafka

    C->>G: POST /api/v1/payments + token + Idempotency-Key
    G->>G: Validate token, scope, request size and quota
    G->>P: Forward once; bounded deadline
    P->>P: Validate business authorization and payment rules
    P->>DB: Begin transaction
    P->>DB: Check idempotency key and create payment
    P->>DB: Write outbox event in same transaction
    P->>DB: Commit
    P-->>G: 202 Accepted + payment reference
    G-->>C: 202 Accepted
    O->>DB: Claim committed outbox record
    O->>K: Publish payment event
    K-->>O: Broker acknowledgement
    O->>DB: Mark event published
```

The gateway must not interpret `202 Accepted` as settlement completion. Payment status is determined by the payment domain workflow.

## 3. Trust boundary for mTLS

- Client-to-edge: TLS server authentication; OAuth/OIDC bearer token for user/application identity.
- Gateway-to-domain service: mTLS using workload identity/certificate issued by internal PKI.
- Domain service-to-database/Kafka: private network plus workload identity and least-privilege credentials.
- Do not distribute internal client certificates to browsers or mobile applications as a general substitute for OAuth/OIDC.
