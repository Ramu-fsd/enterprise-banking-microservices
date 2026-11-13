# 13 — Testing, Versioning and API Governance

A practical governance and testing module for a production banking API platform. This section focuses on contract quality, backward compatibility, consumer/provider verification, security policy checks, and controlled API lifecycle management.

## Scope

Documentation, sample OpenAPI contracts, test examples, and CI quality-gate templates. This is a reference module, not a complete runnable microservice.

## Contents

| Path | Purpose |
|---|---|
| `openapi/banking-api-v1.yaml` | Example account and payment API contract |
| `docs/testing-strategy.md` | Testing pyramid and test ownership |
| `docs/contract-compatibility-policy.md` | Backward compatibility rules |
| `docs/api-lifecycle-governance.md` | Design, publish, deprecate and retire workflow |
| `docs/security-and-quality-gates.md` | Security and CI release gates |
| `docs/consumer-onboarding-checklist.md` | Partner/client onboarding |
| `contract-tests/consumer-contract-example.md` | Consumer-driven contract example |
| `contract-tests/provider-verification-example.md` | Provider verification example |
| `ci/openapi-quality-gates.yml` | Illustrative pipeline stages |
| `ci/openapi-lint-config.yaml` | Example OpenAPI lint rules |

## Suggested workflow

1. Extract this folder into the existing `api-gateway` repository.
2. Review the OpenAPI contract with domain, security, and consumer teams.
3. Replace illustrative schemas, scopes, error codes, and server URLs with enterprise standards.
4. Add linting and breaking-change checks to the existing Jenkins or Bitbucket pipeline.
5. Run provider and consumer contract tests against deployed test environments.
6. Publish approved contracts to the organization's API catalog.

## Important

- The sample contract is illustrative and does not represent an actual bank's API.
- The CI files describe pipeline stages and tool choices; they are not a complete Jenkinsfile or executable pipeline.
- Do not expose internal service URLs in public OpenAPI documents.
- API compatibility does not guarantee business compatibility; semantic changes need domain review.
