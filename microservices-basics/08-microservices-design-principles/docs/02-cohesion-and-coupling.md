# Cohesion and coupling

## High cohesion

Related rules and data that change together should live together. A Payment capability may own payment initiation, payment state transitions and payment references.

## Loose coupling

A consumer should depend on a clear contract, not another service's internal classes, database tables or deployment details.

## Warning signs

- One service reads or writes another service's database.
- A small change requires coordinated releases of many services.
- Services share internal libraries that encode business rules and force synchronized upgrades.
- A single business request makes a long chain of synchronous calls.
- Teams cannot deploy or operate their services independently.

The goal is not zero coupling. It is explicit, intentional coupling through stable contracts.
