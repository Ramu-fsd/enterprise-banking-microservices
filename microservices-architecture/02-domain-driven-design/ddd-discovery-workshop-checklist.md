# DDD Discovery Workshop Checklist

Use this during domain discovery and HLD design sessions.

## Domain understanding
- [ ] Domain scope and business goals are documented.
- [ ] Domain experts and decision-makers are identified.
- [ ] Business workflows and key policies are captured.
- [ ] Core, supporting, and generic subdomains are classified.
- [ ] Ambiguous business terms are recorded and resolved.

## Bounded contexts
- [ ] Each context has a clear purpose and model boundary.
- [ ] Context language is documented.
- [ ] Context ownership and accountable team are identified.
- [ ] Similar terms with different meanings are modeled separately.
- [ ] Context relationships are captured in a context map.

## Domain model
- [ ] Entities have stable identity and lifecycle.
- [ ] Value objects are modeled by value and are immutable where practical.
- [ ] Aggregate roots protect explicit invariants.
- [ ] Aggregate boundaries avoid unnecessary cross-aggregate transactions.
- [ ] Domain services contain logic that does not naturally belong to an entity/value object.
- [ ] Repositories operate on aggregate roots.

## Events and integration
- [ ] Domain events represent meaningful business facts.
- [ ] Integration events are intentionally selected and versioned.
- [ ] Event payloads do not expose internal persistence models.
- [ ] Consumers can handle duplicate and delayed delivery.
- [ ] External models are translated through an ACL where appropriate.

## Service boundary decision
- [ ] A bounded context is not automatically treated as a microservice.
- [ ] Deployment independence and team ownership are evaluated.
- [ ] Data ownership and consistency are explicit.
- [ ] Operational cost and failure modes are understood.
- [ ] The decision and alternatives are recorded in an ADR.
