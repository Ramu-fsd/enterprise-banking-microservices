# SOLID at service boundaries

SOLID was originally framed for object-oriented design, but its ideas also help service and module boundaries.

- Single Responsibility: a service owns a cohesive business capability, not an arbitrary technical layer.
- Open/Closed: extend behavior through stable contracts and strategies rather than repeatedly changing unrelated consumers.
- Liskov Substitution: implementations of an interface should honor its behavioral contract.
- Interface Segregation: expose focused contracts instead of one oversized client interface.
- Dependency Inversion: business policy depends on abstractions; infrastructure adapters implement those abstractions.

Do not mechanically create one microservice per class or interface. Service boundaries should reflect business ownership, data ownership and deployment needs.
