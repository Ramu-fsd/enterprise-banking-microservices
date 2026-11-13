# 04 — Distributed Transactions and Saga Pattern

**Author:** Ramu Boya  
**Java:** 21  
**Spring Boot:** 3.5.7

## Objective

Learn how a business workflow spanning independently owned services can coordinate local transactions without assuming one ACID database transaction covers every service.

## Concepts covered

- Distributed transaction problem
- Two-Phase Commit (2PC): prepare and commit coordination, blocking and availability trade-offs
- Saga pattern: sequence of local transactions
- Saga orchestration: a coordinator directs the workflow
- Saga choreography: services react to domain events
- Compensating transactions: business actions that semantically counteract earlier completed steps
- Forward recovery vs compensation
- Idempotent command handling and failure recovery concerns

## Banking scenario

A payment workflow coordinates three logical business actions:

1. Payment Service places a payment on hold.
2. Account Service debits the payer.
3. Ledger Service posts the accounting entry.

If a later step fails, the orchestrator invokes compensating actions in reverse order. This sample uses an **orchestration-style Saga**.

The project includes a single Spring Boot application with separate components representing the services. This keeps the first implementation approachable while demonstrating the workflow state machine. It is not a true multi-process deployment or durable production saga.

## Run

```powershell
mvn spring-boot:run
```

Port: `8085`

## APIs

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/payments` | Start a payment saga |
| GET | `/api/payments/{paymentId}` | Inspect saga state and step history |
| POST | `/api/simulation/failure` | Configure a simulated failure step |
| DELETE | `/api/simulation/failure` | Clear simulated failure |

Failure steps: `NONE`, `ACCOUNT_DEBIT`, `LEDGER_POST`.

## Try a successful payment

```powershell
$body = @{
  paymentId = "PAY-1001"
  fromAccount = "ACCT-1001"
  toAccount = "ACCT-2001"
  amount = 250.00
} | ConvertTo-Json

Invoke-RestMethod -Method Post -Uri http://localhost:8085/api/payments `
  -ContentType "application/json" -Body $body
```

Inspect it:

```powershell
Invoke-RestMethod http://localhost:8085/api/payments/PAY-1001
```

## Simulate a failure and observe compensation

Configure Ledger failure:

```powershell
Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8085/api/simulation/failure?step=LEDGER_POST"
```

Submit a new payment:

```powershell
$body = @{
  paymentId = "PAY-1002"
  fromAccount = "ACCT-1001"
  toAccount = "ACCT-2001"
  amount = 125.00
} | ConvertTo-Json

Invoke-RestMethod -Method Post -Uri http://localhost:8085/api/payments `
  -ContentType "application/json" -Body $body
```

Inspect the result. The account debit and payment hold should be compensated, and the saga should finish as `COMPENSATED`.

Clear failure simulation:

```powershell
Invoke-RestMethod -Method Delete http://localhost:8085/api/simulation/failure
```

## Orchestration flow

```mermaid
sequenceDiagram
    participant Client
    participant Saga as Payment Saga Orchestrator
    participant Pay as Payment component
    participant Account as Account component
    participant Ledger as Ledger component

    Client->>Saga: Start payment
    Saga->>Pay: Place hold
    Pay-->>Saga: Hold placed
    Saga->>Account: Debit account
    Account-->>Saga: Debit completed
    Saga->>Ledger: Post ledger entry
    alt Ledger succeeds
        Ledger-->>Saga: Posted
        Saga-->>Client: COMPLETED
    else Ledger fails
        Ledger-->>Saga: Failure
        Saga->>Account: Compensate debit
        Account-->>Saga: Debit reversed
        Saga->>Pay: Release hold
        Pay-->>Saga: Hold released
        Saga-->>Client: COMPENSATED
    end
```

## Why compensation is not database rollback

A compensation is a new business action. If a debit has already been committed, the system usually records a reversal entry rather than erasing history. Compensation may fail and require retries, operational intervention and reconciliation.

## Architect-level questions

- Why is a distributed workflow not one ordinary `@Transactional` method?
- When might 2PC be appropriate, and what are its operational trade-offs?
- Saga orchestration vs choreography?
- Why are compensating actions not always exact inverses?
- How do you make saga steps and compensations idempotent?
- What happens if the orchestrator crashes after a service commits but before recording the result?
- How do you monitor and repair long-running sagas?

## Limitations

This teaching implementation keeps saga state and account balances in memory. It does not persist the state machine, use a message broker, implement durable command deduplication, or provide a transactional outbox. Those are important production extensions covered in later sections. The demo is not suitable for real financial transactions.
