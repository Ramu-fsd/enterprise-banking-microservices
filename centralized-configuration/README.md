# Enterprise Banking — Centralized Configuration

A structured learning and implementation repository for centralized configuration in Java 21 / Spring Boot microservices, with banking and fintech examples.

## Objectives

- Externalize environment-specific application configuration.
- Use Spring Cloud Config Server and Config Client.
- Manage configuration as version-controlled, reviewed changes.
- Separate non-secret configuration from credentials and private material.
- Integrate configuration delivery with OpenShift on AWS / ROSA.
- Design safe refresh, rollback, observability, and disaster recovery.

## Technology baseline

- Java 21
- Spring Boot 3.x
- Spring Cloud Config
- Maven
- Git-backed configuration repository
- HashiCorp Vault or approved enterprise secret manager
- Docker / Kubernetes / OpenShift

## Learning roadmap

| Section | Topic |
|---|---|
| 01 | Fundamentals and Architecture |
| 02 | Spring Cloud Config Server Setup |
| 03 | Git Backend and Configuration Repository Design |
| 04 | Environment Profiles and Property Precedence |
| 05 | Spring Boot Config Client Integration |
| 06 | Dynamic Refresh and Configuration Bus |
| 07 | Vault and Secrets Management |
| 08 | Security and Access Control |
| 09 | High Availability and Disaster Recovery |
| 10 | Monitoring and Troubleshooting |
| 11 | Kubernetes / OpenShift Deployment |
| 12 | Production Banking Configuration Architecture |

## Repository structure

Each numbered section is self-contained. Runnable sections contain their own Maven project and documentation. Keep this README and `.gitignore` at the repository root; do not duplicate them inside each section.

```text
centralized-configuration/
├── README.md
├── .gitignore
├── 01-fundamentals-architecture/
├── 02-spring-cloud-config-server-setup/
├── 03-git-backend-configuration-repository/
└── ...
```

## How to use

1. Complete sections in sequence.
2. Extract each section ZIP into this repository root.
3. Review its README before running commands.
4. Commit each section independently with a focused commit message.
5. Never commit credentials, private keys, tokens, or production configuration.

## Author

Ramu Boya

## License

MIT. See the repository's `LICENSE` file if one is added at the root.
