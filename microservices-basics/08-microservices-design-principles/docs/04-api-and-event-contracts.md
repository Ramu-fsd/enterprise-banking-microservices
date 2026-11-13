# API and event contracts

## API contract principles

- Model business operations, not internal database tables.
- Validate inputs and return consistent error structures.
- Define authentication, authorization and data classification.
- Document pagination, filtering, idempotency and concurrency behavior.
- Use compatible evolution strategies and deprecation windows.
- Avoid leaking internal implementation types.

## Event contract principles

- Name events as facts that happened, for example `PaymentAccepted`.
- Include a stable event ID, event type, schema version and occurrence timestamp.
- Include only data needed by consumers; avoid sensitive data leakage.
- Define keying and ordering expectations.
- Plan schema compatibility, replay and retention.
- Consumers should tolerate duplicate delivery and unknown optional fields.

An API command such as `SubmitPayment` is not the same thing as an event such as `PaymentAccepted`.
