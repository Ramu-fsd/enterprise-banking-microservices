# Service decomposition workshop

Use this exercise before creating a new service.

## Step 1 — Identify business outcomes

For a domestic payment journey, list outcomes rather than technical components:
- Accept a payment instruction.
- Verify customer and account eligibility.
- Evaluate fraud risk.
- Post financial entries.
- Track payment status.
- Notify the customer.

## Step 2 — Identify domain nouns and verbs

Nouns: Customer, Account, Payment Instruction, Risk Decision, Ledger Entry, Notification Preference.

Verbs: onboard, validate, authorize, initiate, post, reverse, reconcile, notify.

Ask business stakeholders what each term means. The same noun may represent different models in different contexts.

## Step 3 — Assign ownership

For every important data concept, identify exactly one authoritative owner. Other contexts obtain information through APIs or events rather than direct table access.

## Step 4 — Identify change coupling

Ask which rules change together and which teams need to release together. If two proposed services always change and deploy together, reconsider the split.

## Step 5 — Evaluate operational boundaries

For each candidate service, define:
- API/event contracts.
- Availability and latency expectations.
- Data ownership and consistency.
- Authentication and authorization.
- Observability and on-call ownership.
- Deployment, rollback and capacity plan.

## Step 6 — Start modular, extract deliberately

Implement the boundaries as modules first if uncertainty is high. Enforce dependency direction and prohibit direct access to another module's internals. Extract only when independent deployment, scaling, security or team ownership has measurable value.

## Exercise template

| Question | Your answer |
|---|---|
| Business capability | |
| Primary users / actors | |
| Core business rules | |
| Data owned | |
| External dependencies | |
| API or event contracts | |
| Change frequency | |
| Availability / latency needs | |
| Team owner | |
| Reason to deploy independently | |
