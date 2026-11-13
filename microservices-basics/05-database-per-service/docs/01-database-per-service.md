# Database per service

## Principle

Each microservice owns its data. Other services must not bypass the owning service by querying or modifying its private tables. They use APIs or published events to obtain information.

## Why ownership matters

- Prevents schema-level coupling between independently deployed services.
- Allows each team to evolve its persistence model.
- Makes data authority explicit.
- Allows independent scaling, backup and lifecycle decisions.

## Important nuance

Database-per-service does not require a separate database server or a different database technology for every service. A shared database server may host separate databases or schemas, provided access controls and ownership prevent cross-service table coupling. Separate infrastructure can provide stronger isolation but adds operational cost.

## Consequences

- Cross-service joins are not available as ordinary SQL joins.
- Data may need to be replicated through events or queried through APIs.
- Cross-service workflows require explicit consistency design.
- Reporting may need a read model or analytical platform.
