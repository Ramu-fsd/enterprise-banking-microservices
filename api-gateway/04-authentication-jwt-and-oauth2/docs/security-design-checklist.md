# Security Design Checklist

- [ ] Use HTTPS between client and public edge.
- [ ] Validate JWT signature, issuer, expiry, not-before and audience.
- [ ] Use approved signing algorithms and JWK rotation.
- [ ] Enforce route scopes and roles.
- [ ] Enforce account/customer ownership in domain services.
- [ ] Do not trust caller-supplied identity headers.
- [ ] Avoid logging tokens or sensitive claims.
- [ ] Keep access tokens short-lived and protect them in clients.
- [ ] Define issuer/JWK endpoint outage behavior.
- [ ] Define clock synchronization and acceptable clock skew.
- [ ] Apply rate limits and request-size controls.
- [ ] Test 401 versus 403 behavior.
- [ ] Add mTLS/service identity separately where required.
- [ ] Keep secrets and production identity configuration out of Git.
