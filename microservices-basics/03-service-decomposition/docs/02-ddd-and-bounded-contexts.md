# Domain-Driven Design and bounded contexts

## 1. Domain and subdomains

The domain is the business problem space. Subdomains divide it into meaningful areas. In a banking domain, payments, account servicing, customer onboarding and ledger management are distinct subdomains.

Common DDD classifications:
- **Core domain:** the differentiating business capability where the organization invests special design effort.
- **Supporting subdomain:** important capabilities that support the core domain but do not provide the primary differentiation.
- **Generic subdomain:** common capabilities that may be purchased or reused.

The classification depends on the bank's strategy; it is not universal.

## 2. Bounded context

A bounded context is an explicit boundary within which a domain model and its terminology have a consistent meaning.

For example, the word `Account` may mean:
- A customer-facing bank account in Account Servicing.
- A posting account in the Ledger.
- A funding source in Payments.

These concepts may share identifiers but should not be forced into one universal object model.

## 3. Ubiquitous language

Use domain terms consistently in conversations, documentation, APIs and code. Clarify ambiguous terms with business stakeholders. Avoid generic names such as `CommonService`, `DataManager` or `UtilityService` for business behavior.

## 4. Context mapping

A context map shows relationships between bounded contexts and the direction of integration. It helps identify upstream/downstream dependencies, translation boundaries and ownership.

## 5. Bounded context is not automatically a microservice

A bounded context is a modeling boundary. It may be implemented as a module in a monolith, one service, or occasionally multiple services. Deployment boundaries should be decided after considering cohesion, data ownership, team autonomy and operational cost.
