# JWT Validation Flow

## Roles
- Authorization Server / Identity Provider: authenticates the user or client and issues an access token.
- Client: sends the access token as `Authorization: Bearer <token>`.
- API Gateway resource server: validates the JWT and enforces route scopes.
- Backend service: performs domain authorization and business rules.

## Validation steps
1. Read the bearer token from the Authorization header.
2. Resolve trusted issuer metadata/JWK set.
3. Verify the JWT signature.
4. Validate issuer and time claims.
5. Validate the audience expected by this API.
6. Convert scopes to authorities.
7. Apply route authorization rules.

## HTTP outcomes
- 401 Unauthorized: missing, malformed, expired, wrong-issuer, invalid-signature or wrong-audience token.
- 403 Forbidden: authenticated token lacks the required scope/authority.

## Important
A JWT is usually signed, not encrypted. Do not put secrets or sensitive personal information in claims. Use short-lived access tokens and follow the organization's token lifecycle and revocation strategy.
