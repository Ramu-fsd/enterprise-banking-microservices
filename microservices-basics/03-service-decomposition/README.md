# 03 — Service Decomposition

Learn how to identify service boundaries using business capabilities, Domain-Driven Design (DDD), bounded contexts, domain models, and change ownership.

**Author:** Ramu Boya  
[GitHub](https://github.com/ramu-fsd) · [LinkedIn](https://www.linkedin.com/in/ramuboya)

## Contents

- `docs/01-business-capabilities.md` — decompose by business capability, not technical layer.
- `docs/02-ddd-and-bounded-contexts.md` — domains, subdomains, ubiquitous language and bounded contexts.
- `docs/03-banking-context-map.md` — illustrative banking context map and ownership.
- `docs/04-decomposition-workshop.md` — step-by-step service-boundary exercise.
- `docs/05-interview-questions.md` — senior engineer and architect interview preparation.
- `service-boundary-workshop/` — small executable Spring Boot example showing domain-aligned package boundaries inside one deployable application.

## Prerequisites

- JDK 21
- Maven 3.9+
- PowerShell or Windows Terminal

## Build and run the workshop application

```powershell
cd service-boundary-workshop
mvn clean verify
mvn spring-boot:run
```

Test the sample endpoints:

```powershell
curl.exe http://localhost:8083/api/accounts/ACC-4001
curl.exe http://localhost:8083/api/payments/PAY-4001
```

## Important interpretation

The executable sample is intentionally a **modular monolith**, not a microservices deployment. It demonstrates domain-aligned boundaries and separate application-layer responsibilities before deciding whether a capability should become an independently deployed service. Splitting packages into services without a business or operational reason is not good decomposition.

## Suggested learning sequence

1. Read business capabilities and DDD concepts.
2. Review the banking context map.
3. Complete the decomposition workshop using a banking payment journey.
4. Run the sample and inspect its package boundaries.
5. Answer the architecture questions without looking at the answers.

## License

MIT. See `LICENSE`.
