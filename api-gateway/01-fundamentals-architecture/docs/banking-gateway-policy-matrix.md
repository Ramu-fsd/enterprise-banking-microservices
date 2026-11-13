# Banking API Gateway Policy Matrix

| API category | Authentication | Authorization | Rate limit | Retry guidance |
|---|---|---|---|---|
| Account inquiry | OAuth2/JWT | Account ownership + read scope | Per client/user | Limited retry for transient safe reads |
| Customer profile | OAuth2/JWT | Customer ownership + profile scope | Per client/user | Limited retry for safe reads |
| Payment initiation | OAuth2/JWT, stronger controls as required | Payment scope + account/transaction policy | Strict client and user quotas | Do not blindly retry; require idempotency |
| Payment status | OAuth2/JWT | Transaction ownership | Per client | Safe bounded retry for read |
| Partner API | Client authentication + token | Partner entitlement and data scope | Per partner contract | Contract-specific; idempotency for writes |

The exact controls depend on risk classification, regulations, identity platform and business policy. Gateway checks do not replace domain-level authorization or transaction validation.
