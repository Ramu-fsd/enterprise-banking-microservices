# API Governance, Versioning and Lifecycle

## Contract-first workflow

1. Define the resource, operation, schema, error model, pagination, and idempotency contract in OpenAPI.
2. Review security classification, scopes, object-level authorization, data minimization, and rate tier.
3. Run schema compatibility and contract tests in CI.
4. Publish the contract to the approved API catalog.
5. Deploy backward-compatible provider changes before consumer adoption.
6. Measure usage and errors by API version and consumer.
7. Announce deprecation with an owner, migration guide, and retirement date.
8. Remove a version only after consumer migration evidence and governance approval.

## Versioning policy

- Prefer URI major versions such as `/api/v1/...` when that is the enterprise standard.
- Add optional response fields compatibly; avoid changing meaning or type of existing fields.
- Do not make a formerly optional request field mandatory in a minor-compatible change.
- Use explicit media types or headers only when the organization has a consistent policy and tooling.
- Keep internal service versioning independent from public API versions where possible.

## Error contract

Return stable machine-readable error codes, safe human-readable messages, correlation ID, and appropriate HTTP status. Never expose stack traces, database details, internal hostnames, or secrets.

## Governance gates

- OpenAPI linting and breaking-change detection.
- Authentication and authorization policy review.
- PII/data-classification review.
- Performance and rate-limit budget.
- Threat model for new routes.
- Consumer contract tests.
- Deprecation and support ownership.
