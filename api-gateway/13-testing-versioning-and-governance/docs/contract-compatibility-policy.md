# Contract Compatibility Policy

## Generally backward-compatible changes

- Add an optional request field with a safe default.
- Add an optional response field.
- Add a new endpoint without changing existing behavior.
- Add a new enum value only when consumers are designed to tolerate unknown values.
- Relax a constraint only after security and domain review.

## Potentially breaking changes

- Remove or rename a field or endpoint.
- Change a field type, format, meaning, or nullability.
- Add a required request field.
- Tighten validation or reduce accepted input range.
- Change authentication scopes or token audience requirements.
- Change status-code semantics or error schema.
- Change ordering, pagination, idempotency, or consistency behavior.
- Add an enum value where consumers use exhaustive switches.

## Compatibility review

1. Compare candidate OpenAPI against the released contract.
2. Classify structural changes as compatible, conditionally compatible, or breaking.
3. Review semantic behavior with domain owners and consumers.
4. Run provider verification and consumer contract suites.
5. Document migration, rollout order, and rollback.
6. Obtain API governance approval for breaking changes.

A structurally compatible OpenAPI diff can still hide a semantic break. Treat business meaning and operational behavior as part of the contract.
