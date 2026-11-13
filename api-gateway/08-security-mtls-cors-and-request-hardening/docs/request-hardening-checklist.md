# API request-hardening checklist

- [ ] Enforce HTTPS at every externally reachable hop.
- [ ] Define TLS termination points and internal encryption requirements.
- [ ] Validate JWT issuer, signature, expiry, audience and scopes (see Section 04).
- [ ] Enforce authorization again in domain services.
- [ ] Allowlist browser origins, methods and headers; do not use wildcard origins with credentials.
- [ ] Treat CORS as browser access policy, not authentication or authorization.
- [ ] Remove spoofable identity and proxy headers at the trust boundary.
- [ ] Set request-header and body-size limits at edge and service layers.
- [ ] Restrict HTTP methods and route paths.
- [ ] Apply rate limits and timeouts (Sections 05 and 06).
- [ ] Add security response headers appropriate to API and UI behavior.
- [ ] Do not log credentials, tokens, private keys or sensitive payment/customer data.
- [ ] Protect actuator and management endpoints.
- [ ] Rotate certificates and secrets; alert on expiry and failed renewals.
- [ ] Test TLS downgrade, invalid certificate, expired certificate and untrusted CA scenarios.
