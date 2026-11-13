# Microservices Security Architecture Checklist

Use this checklist during design reviews, threat modeling, implementation reviews, and production readiness assessments.

## Identity and access
- [ ] Every human and workload has a traceable identity.
- [ ] OAuth/OIDC flows match the client type; Authorization Code + PKCE is used for interactive public clients.
- [ ] JWT signature, issuer, audience, time claims, and required scopes are validated.
- [ ] Signing-key rotation and JWKS refresh are tested.
- [ ] Authorization is enforced in the resource-owning service.
- [ ] Resource ownership and tenant boundaries are checked to prevent BOLA.
- [ ] RBAC/ABAC policies and separation-of-duties rules are documented.
- [ ] Service identities have narrowly scoped permissions.

## Network and certificates
- [ ] External and internal sensitive traffic is encrypted.
- [ ] mTLS is applied to the paths that require mutual workload authentication.
- [ ] Certificate SANs, trust chains, expiry, and hostname verification are checked.
- [ ] Certificate issuance, renewal, rotation, and revocation are automated or operationally controlled.
- [ ] Trust-bundle and CA rotation procedures are tested.
- [ ] Network policy limits service reachability.

## Secrets and cryptographic material
- [ ] No secrets are committed to source control or embedded in images.
- [ ] Workloads authenticate to the secrets platform using approved identity.
- [ ] Secret policies follow least privilege.
- [ ] Dynamic credentials and lease renewal/revocation are understood.
- [ ] Applications safely consume rotated credentials.
- [ ] Signing keys and encryption keys have owners and lifecycle procedures.
- [ ] Secret values and tokens are redacted from logs, traces, and error responses.

## API and application security
- [ ] API inventory and ownership are maintained.
- [ ] Input validation and output/property filtering are implemented.
- [ ] Authentication and function-level authorization are tested.
- [ ] Object-level authorization is tested for every resource endpoint.
- [ ] Rate limits, quotas, payload limits, and bounded execution are defined.
- [ ] Sensitive business flows have abuse controls.
- [ ] CORS, CSRF, redirect URI, and session controls match the client architecture.
- [ ] Dependencies and container images are scanned and patched.

## Data, messaging, and audit
- [ ] Data is classified and minimized.
- [ ] PII is not unnecessarily copied into events, logs, or traces.
- [ ] Database, cache, and broker identities are separate and least-privileged.
- [ ] Encryption at rest and key access policies are defined.
- [ ] Financial and privileged actions generate attributable audit events.
- [ ] Audit records include actor, action, resource, outcome, and correlation context.
- [ ] Audit retention and access are controlled.

## Operations and resilience
- [ ] IdP, Vault, PKI, and key-service failure modes are documented.
- [ ] Fail-open/fail-closed decisions are explicit and risk-approved.
- [ ] Alerts cover authentication anomalies, authorization denials, secret access, and privilege changes.
- [ ] Incident runbooks cover key compromise, credential leakage, and suspected data exposure.
- [ ] Revocation and containment procedures are tested.
- [ ] Security checks are part of CI/CD and release readiness.
- [ ] Threat models and residual risks are reviewed after material changes.

## Architecture review outcome
- [ ] Trust boundaries and data flows are diagrammed.
- [ ] Threats and mitigations are documented.
- [ ] Security NFRs have measurable targets and owners.
- [ ] Exceptions have an owner, expiry/review date, and compensating controls.
