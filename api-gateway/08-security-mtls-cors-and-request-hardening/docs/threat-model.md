# Gateway threat model

| Threat | Example | Primary mitigation |
|---|---|---|
| Token spoofing | Caller injects identity header | Strip inbound header; derive identity after token validation |
| Cross-origin data exposure | Unapproved site calls browser API | Exact CORS allowlist; authorization remains mandatory |
| TLS interception | Internal traffic traverses plaintext | TLS/mTLS on required internal hops |
| Certificate compromise | Private key copied from image/repo | Secret manager, short-lived certs, rotation and revocation |
| Header abuse | Oversized or conflicting headers | Header-size limits and normalization |
| Method abuse | Unexpected HTTP verb reaches backend | Route method allowlists |
| Sensitive-data leakage | Authorization header written to logs | Structured logging with redaction |
| Direct service bypass | Caller reaches pod without gateway policy | NetworkPolicy, private service exposure and service authorization |

This is a starter threat model, not a substitute for a formal security assessment or organization-specific control baseline.
