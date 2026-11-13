# Monolithic Architecture vs Microservices

## 1. Monolithic architecture

A monolithic application is delivered as one deployable unit. Its business capabilities may be separated into packages or modules, but they share an application runtime and usually share a release lifecycle.

For the payment example, one Spring Boot process contains customer, account and payment capabilities.

Typical request flow:

1. Client calls the payment endpoint.
2. Payment application validates the request.
3. Payment logic obtains customer/account information through in-process components.
4. The application returns the result.

A monolith can be well-structured. A **modular monolith** deliberately enforces module boundaries inside one deployable application.

## 2. Microservices architecture

A microservices system consists of independently deployable services organized around business capabilities. Each service owns its logic and data boundary. Services communicate through explicit contracts, commonly HTTP APIs or asynchronous messaging.

In this example:

- Customer Service owns customer information.
- Payment Service owns payment processing.
- Payment Service calls Customer Service over HTTP.

A production design would normally give each service independent data ownership and would address network failure, security, observability, API compatibility and operational automation.

## 3. Important distinction

Microservices are not simply Java packages, Maven modules, Docker containers, or separate Git repositories. The important properties are business-aligned boundaries, independent deployment, explicit communication contracts and operational autonomy.

## 4. When to choose each

Start with a modular monolith when the domain and team boundaries are still evolving, deployment independence is not yet valuable, or operational maturity is limited.

Consider microservices when there are clear business capabilities, teams need independent delivery, components have materially different scaling or availability needs, and the organization can operate distributed systems reliably.

Do not split a monolith solely to follow a trend.
