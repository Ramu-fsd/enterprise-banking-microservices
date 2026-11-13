# API Consumer / Partner Onboarding Checklist

## Before credentials are issued

- [ ] Confirm legal entity, business purpose, and approved use case.
- [ ] Identify technical owner and operational escalation contact.
- [ ] Classify data requested and confirm least-privilege access.
- [ ] Select sandbox and production environments.
- [ ] Agree OAuth2 client type, scopes, audience, token lifetime, and credential rotation.
- [ ] Agree mTLS requirement, certificate enrollment, trust chain, and rotation process if applicable.
- [ ] Agree rate limits, burst limits, payload limits, and fair-use policy.
- [ ] Share OpenAPI contract, examples, error codes, and status semantics.
- [ ] Share idempotency requirements and payment status lookup behavior.
- [ ] Agree support hours, incident communication, and version deprecation policy.

## Before production enablement

- [ ] Consumer passes conformance and security tests.
- [ ] Consumer demonstrates safe retry and idempotency behavior.
- [ ] Consumer has tested timeout and 429 handling.
- [ ] Production credentials/certificates are stored securely.
- [ ] Monitoring and contact details are validated.
- [ ] Change and rollback plan is approved.
