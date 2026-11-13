# Illustrative banking context map

```mermaid
flowchart LR
    ONB[Customer Onboarding] -->|verified customer identity| CUS[Customer Profile]
    PAY[Payment Initiation] -->|customer and account references| ACC[Account Servicing]
    PAY -->|payment instruction| LED[Ledger Posting]
    PAY -->|payment status event| NOT[Notifications]
    FRA[Fraud and Risk] -->|risk decision| PAY
    LED -->|posting result| PAY
```

## Candidate ownership

| Candidate context | Owns | Does not own |
|---|---|---|
| Customer Profile | Customer profile and lifecycle data | Payment execution or ledger posting |
| Account Servicing | Account status, account product rules and servicing operations | Payment lifecycle or ledger journal |
| Payment Initiation | Payment instruction lifecycle, validation and orchestration | Authoritative customer profile or ledger journal |
| Ledger Posting | Financial journal entries and posting rules | Customer-facing payment experience |
| Fraud and Risk | Risk signals, decisions and case workflows | Payment execution and ledger ownership |
| Notifications | Delivery preferences and notification dispatch | Payment state or account balance |

This is a candidate model for learning, not a universal banking reference architecture. Real boundaries depend on business processes, regulatory controls, product lines, existing platforms and organizational ownership.

## Example: payment journey

1. A payment request arrives.
2. Payment Initiation validates the instruction and coordinates required checks.
3. Customer and Account contexts provide authoritative information through contracts.
4. Fraud and Risk returns a decision.
5. Ledger Posting records the financial movement according to its own rules.
6. Payment Initiation updates the payment lifecycle.
7. A status event can be consumed by Notifications.

A production design must define transaction semantics, idempotency, compensation, ordering, reconciliation and failure handling. Those are addressed in later modules.
