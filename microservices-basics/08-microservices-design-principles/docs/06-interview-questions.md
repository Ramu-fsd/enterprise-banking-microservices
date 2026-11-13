# Interview questions — microservices design principles

## 1. What is high cohesion?
Keeping closely related business behavior and data together so that a capability has a focused responsibility.

## 2. What is loose coupling?
Services collaborate through explicit stable contracts rather than depending on internal implementation or shared database structures.

## 3. How do you identify service boundaries?
Start from business capabilities, domain language, bounded contexts, data ownership, change patterns and team ownership. Validate with domain experts and operational requirements.

## 4. Is one microservice per entity a good design?
Usually not. It can fragment business behavior and create chatty service dependencies. Group behavior around cohesive business capabilities.

## 5. What is a distributed monolith?
A set of separately deployed services that remain tightly coupled through shared databases, synchronized releases or fragile synchronous call chains.

## 6. How do you evolve an API without breaking consumers?
Use compatible additive changes, contract tests, clear versioning/deprecation policies and consumer communication. Avoid changing existing field semantics unexpectedly.

## 7. What is the difference between a command and an event?
A command requests an action; an event records a fact that has happened.

## 8. Why begin with a modular monolith?
It allows teams to discover and validate domain boundaries without immediately paying the operational cost of distributed deployment.
