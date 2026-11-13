# 12 — Production Hardening

Production-hardening extension for the Section 11 Redis + Spring Boot + Kafka fintech platform.

## Included
- JWT resource-server security with issuer, signature, expiry and audience validation.
- Flyway migration examples and Hibernate schema-validation guidance.
- PostgreSQL Testcontainers integration-test pattern.
- Idempotency concurrency design.
- Multi-worker outbox claiming with PostgreSQL `FOR UPDATE SKIP LOCKED`.
- Prometheus and Grafana starter configuration.
- Security, operational and release checklists.

> Learning material only. Adapt identity-provider configuration, secrets, network policy, operational controls and compliance requirements before production use.

## Extract beside Section 11

```text
redis/
├── 11-end-to-end-fintech-application/
└── 12-production-hardening/
```

Merge files selectively into Section 11. This ZIP contains only the new `12-production-hardening` folder; it does not contain earlier sections or repository-level files.

## Recommended order
1. Merge dependencies from `patches/pom-production-hardening.xml` into Section 11's `pom.xml`.
2. Reconcile the example SQL with the existing JPA entities, then configure Flyway and Hibernate `ddl-auto: validate`.
3. Add the JWT configuration and set issuer/audience environment variables.
4. Apply outbox claiming and idempotency patterns.
5. Add Testcontainers integration tests.
6. Merge the monitoring Compose overlay and dashboard.

## Commands
From the Section 11 Spring Boot project after merging:

```powershell
docker compose up -d
mvn clean verify
mvn spring-boot:run
```

Monitoring stack (run from this section folder):

```powershell
docker compose -f observability/docker-compose.monitoring.yml up -d
```

Prometheus: `http://localhost:9090`  
Grafana: `http://localhost:3000` (local demo credentials are in the Compose file; change them before shared use).

## Important decisions
- PostgreSQL remains the system of record. Redis is not the financial ledger.
- A valid JWT does not itself authorize access to every account; enforce scopes and account ownership.
- Idempotency needs a database unique constraint and persisted request hash/result.
- Outbox delivery is at-least-once; consumers must deduplicate by stable event ID.
- `SKIP LOCKED` enables concurrent claiming but does not provide exactly-once delivery.
- Replace demo credentials, use TLS, private networking and a managed secrets store in real environments.

## Contents
- `docs/production-readiness-checklist.md`
- `docs/security-and-threat-model.md`
- `docs/outbox-and-idempotency.md`
- `patches/` — Java examples and Maven dependency reference
- `database/` — illustrative Flyway migrations
- `observability/` — Prometheus and Grafana provisioning
- `tests/` — Testcontainers pattern and test plan

Maven compilation has not been run in your Windows environment. The archive has been checked for ZIP integrity.
