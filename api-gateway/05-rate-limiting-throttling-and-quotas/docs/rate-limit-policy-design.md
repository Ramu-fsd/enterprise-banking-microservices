# Rate-limit policy design

## Policy dimensions

| Dimension | Example | Typical key |
|---|---|---|
| Client application | Mobile banking app | authenticated client ID |
| End user | Retail customer | verified subject/customer ID |
| Tenant | Corporate banking tenant | tenant ID |
| Operation | Payment initiation | route + client/user |
| Network source | Anonymous edge abuse | normalized client IP |

Avoid blindly combining every dimension into one key. Define the abuse and fairness objective first, then choose the smallest stable identity that enforces it.

## Token bucket

A bucket has a capacity `B`. Tokens refill at rate `R` per second, up to `B`. Each request consumes `C` tokens. A request is admitted when enough tokens are available.

Approximate steady-state allowance is `R` requests/second when `C=1`; `B` controls the short burst. This does not mean every rolling one-second interval is capped at exactly R.

## 429 response

HTTP 429 means the caller exceeded a rate policy. Clients should:
- respect a server-provided `Retry-After` when present;
- use exponential backoff with jitter for retryable operations;
- avoid retrying non-idempotent payment operations without an idempotency key;
- distinguish 429 from 5xx and network failures.

## Rate limit versus quota

Rate limit: short-window request pace protection.

Quota: longer-period entitlement or consumption, such as 50,000 API calls per billing month. A durable quota service generally needs atomic usage accounting, reset windows, plan configuration, reporting and reconciliation. Redis token-bucket state alone is not a complete billing ledger.

## Production controls

- Resolve identity only after authentication and overwrite spoofable inbound headers.
- Use route-specific policies and documented exceptions.
- Bound key length and cardinality.
- Decide Redis timeout, outage and fallback behavior.
- Monitor 429 rate, Redis latency/errors, key cardinality and downstream saturation.
- Coordinate limits across gateway replicas; local in-memory counters do not provide a shared global limit.
- Do not use a gateway request-rate limit as a substitute for per-account transaction limits or fraud detection.
