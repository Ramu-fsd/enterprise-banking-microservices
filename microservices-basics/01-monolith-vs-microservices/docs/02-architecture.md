# Architecture comparison

## Modular monolith

```mermaid
flowchart TB
    C[Client] --> APP[Single Spring Boot application]
    subgraph APP[One deployable application]
      P[Payment module] --> A[Account module]
      P --> CU[Customer module]
      P --> R[Repository layer]
    end
    R --> DB[(Shared database)]
```

All modules run in one process and are released together. Internal calls do not cross a network boundary.

## Two-service microservices example

```mermaid
flowchart TB
    C[Client] --> PS[Payment Service :8082]
    PS -->|HTTP REST| CS[Customer Service :8081]
    PS --> PDB[(Payment data - in memory)]
    CS --> CDB[(Customer data - in memory)]
```

The services run as separate processes. The HTTP call introduces network latency and failure modes that do not exist in an ordinary in-process method call.

## Request sequence

```mermaid
sequenceDiagram
    participant Client
    participant Payment as Payment Service
    participant Customer as Customer Service
    Client->>Payment: GET /api/payments/PAY-2001
    Payment->>Customer: GET /api/customers/CUST-2001
    Customer-->>Payment: Customer details
    Payment-->>Client: Payment response with customer
```

## Boundary checklist

Before extracting a service, identify:
- Business capability and ownership.
- Data ownership and consistency needs.
- API/event contract.
- Failure and timeout behavior.
- Security identity and authorization.
- Observability and operational ownership.
- Deployment and rollback strategy.
