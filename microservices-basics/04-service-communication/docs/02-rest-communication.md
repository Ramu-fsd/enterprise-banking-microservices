# REST communication with Spring RestClient

The sample Payment Service uses Spring's synchronous `RestClient`.

## Request flow

```mermaid
sequenceDiagram
    participant Caller
    participant Payment as Payment Service
    participant Customer as Customer Service
    Caller->>Payment: GET /api/payments/PAY-5001
    Payment->>Customer: GET /api/customers/CUST-5001
    Customer-->>Payment: Customer JSON
    Payment-->>Caller: Payment JSON with customer details
```

## Key implementation choices

- The downstream URL is externalized as `CUSTOMER_SERVICE_URL`.
- Payment Service declares its own `CustomerView` contract type. It does not import Customer Service implementation classes.
- `retrieve().body(CustomerView.class)` maps the JSON response to the consumer's contract.
- The sample does not add resilience policies. In production, configure connection and response timeouts, bounded concurrency, retries only where safe, circuit breaking, metrics and tracing.
- A retry of a non-idempotent operation can duplicate a business action. Use idempotency keys and well-defined semantics before retrying payment commands.
