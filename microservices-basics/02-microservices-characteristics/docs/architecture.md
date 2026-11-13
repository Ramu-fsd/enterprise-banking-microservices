# Architecture

```mermaid
flowchart TB
    Client[API Client] --> Payment[Payment Service :8082]
    Payment -->|HTTP REST contract| Customer[Customer Service :8081]
    Payment --> PData[(Payment capability data)]
    Customer --> CData[(Customer capability data)]
    Payment -. independent build and release .-> PDeploy[Payment deployment]
    Customer -. independent build and release .-> CDeploy[Customer deployment]
```

## Request sequence

```mermaid
sequenceDiagram
    participant Client
    participant Payment as Payment Service
    participant Customer as Customer Service
    Client->>Payment: GET /api/payments/PAY-3001
    Payment->>Customer: GET /api/customers/CUST-3001
    Customer-->>Payment: CustomerView JSON
    Payment-->>Client: PaymentView JSON
```

## Contract boundary

Payment Service declares its own `CustomerView` response type. It does not depend on Customer Service's Java classes. The JSON field names and meanings form the integration contract.

## Configuration

`CUSTOMER_SERVICE_URL` controls the downstream address. This allows the same Payment Service artifact to target a different Customer Service endpoint in another environment.
