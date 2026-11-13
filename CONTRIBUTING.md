# Contributing

Thank you for exploring or contributing to **Enterprise Banking Microservices**.

## Repository principles

- Prefer realistic banking and fintech use cases over unrelated toy examples.
- Keep each learning module focused on a clear concept or business capability.
- Include a module-level `README.md` explaining its purpose, prerequisites, configuration, ports, startup order, API examples, and test scenarios.
- Use Java 21 and the Spring Boot/Spring Cloud versions documented by the individual module.
- Keep examples runnable and document any infrastructure dependencies.
- Never commit real credentials, private keys, certificates, customer data, or production configuration.

## Suggested module structure

Adapt this structure to the needs of each module:

```text
module-name/
├── README.md
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   └── test/
│       └── java/
└── docs/
```

Some modules may contain multiple independent Spring Boot applications. Document each application's startup order and port assignments.

## Before submitting changes

1. Read the root and module-level documentation.
2. Build and test the affected application.
3. Update documentation when behavior, configuration, ports, or APIs change.
4. Check that no secrets or generated build output are staged.
5. Keep changes focused and use descriptive commit messages.

Typical Maven verification command:

```powershell
mvn clean verify
```

Run it from the relevant application directory.

## Commit message convention

Use a short type prefix and a clear description:

- `feat:` add a capability or learning example
- `fix:` correct a defect
- `docs:` add or update documentation
- `test:` add or improve tests
- `refactor:` restructure code without changing behavior
- `build:` change build or dependency configuration
- `chore:` perform maintenance

Examples:

```text
feat: add Kafka payment event consumer
docs: explain circuit breaker configuration
test: cover duplicate payment event handling
```
