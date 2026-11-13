# Interview questions — service decomposition

## 1. How do you identify microservice boundaries?

Start with business capabilities and domain modeling. Identify bounded contexts, business rules, data ownership, change coupling, scaling and team ownership. Validate with domain experts and operational constraints. Do not split by technical layers.

## 2. What is a bounded context?

An explicit boundary within which a domain model and its language have a consistent meaning. The same business term can have different models in different contexts.

## 3. Is every bounded context a microservice?

No. A bounded context is a domain-model boundary. It can be implemented as a module in a modular monolith or as one or more services depending on deployment and operational needs.

## 4. Why should each service own its data?

It preserves a clear source of truth and prevents consumers from coupling to private schemas. Other services use APIs or events. This improves autonomy but introduces data replication and consistency considerations.

## 5. What is the danger of a shared domain model?

It can force different contexts to share one model even when terms and rules differ. Changes then ripple across teams and services. Share stable contracts where needed, not one universal internal entity model.

## 6. What is a context map?

A representation of relationships and integration between bounded contexts. It helps expose upstream/downstream dependencies and where translation or contract ownership is needed.

## 7. When would you keep a modular monolith?

When domain boundaries are uncertain, the team is small, independent scaling/deployment is not needed, or distributed operations would add more cost than value. Enforce module boundaries so extraction remains possible.

## 8. How do you prevent a service from becoming a distributed monolith?

Ensure services have cohesive business ownership, independent data boundaries, backward-compatible contracts and independently deployable pipelines. Reduce chatty synchronous calls and avoid coordinated releases as the default.
