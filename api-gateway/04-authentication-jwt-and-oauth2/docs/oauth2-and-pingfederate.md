# OAuth2 and Enterprise Identity Provider Integration

## OAuth2 roles
- Resource Owner: user, where applicable.
- Client: web/mobile/partner application.
- Authorization Server: enterprise IdP that authenticates and issues tokens.
- Resource Server: API Gateway and/or downstream APIs that validate access tokens.

## Common flows
- Authorization Code with PKCE: typical user-facing web/mobile applications.
- Client Credentials: service-to-service or machine clients.
- Avoid the Resource Owner Password Credentials grant for new designs.

## PingFederate integration checklist
1. Register the API/resource audience with the identity team.
2. Confirm the issuer URI and discovery metadata URL.
3. Configure signing algorithms and JWK rotation expectations.
4. Define scopes such as `accounts.read` and `customers.read`.
5. Confirm access-token format and claim names.
6. Configure the gateway issuer and audience.
7. Test valid, expired, wrong-issuer, wrong-audience and insufficient-scope tokens.
8. Agree on token lifetime, key rotation, clock skew and incident response.

PingFederate is an example identity provider; this project does not connect to a live PingFederate environment. Use values supplied by your enterprise IAM team.
