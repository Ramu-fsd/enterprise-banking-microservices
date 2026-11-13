# Security and CI Quality Gates

## Pull request gates

- OpenAPI syntax and style lint.
- Breaking-change comparison against the released baseline.
- Schema and example validation.
- Unit and component tests.
- JWT and route-policy tests.
- Secret scanning and dependency vulnerability scan.
- SAST and container image scan where code/images are built.
- SBOM generation and artifact provenance.
- Approval from API owner and security reviewer for sensitive routes.

## Release gates

- Contract tests pass against provider candidate.
- Smoke tests pass in the target environment.
- Canary health meets route-specific SLO thresholds.
- No unresolved critical/high security findings unless formally risk-accepted.
- Rollback artifact and deployment procedure are available.
- API catalog metadata and release notes are updated.

## Policy cautions

- Do not make CI tests depend on live production identity services.
- Keep test credentials in secret stores and use short-lived credentials where possible.
- Do not suppress breaking-change findings without documented review.
- A green contract test does not replace penetration testing or domain authorization testing.
