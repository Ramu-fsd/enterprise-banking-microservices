# Bounded contexts and ownership

A bounded context defines the boundary within which a domain model and its language have a specific meaning.

In a banking domain:
- Customer context owns customer profile and identity concepts.
- Account context owns account lifecycle and account status.
- Payment context owns payment initiation and payment state.
- Ledger context owns authoritative financial postings.

Avoid assuming that similarly named fields have identical meaning across contexts. Define translation and contract ownership explicitly.

A service team should own its code, data model, API/event contracts, deployment pipeline, operational dashboards and runbooks. Independent ownership requires organizational and operational support, not only separate repositories.
