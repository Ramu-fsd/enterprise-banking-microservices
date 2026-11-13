# Consumer-Driven Contract Example

This is a language-neutral example of the assertions a consumer should publish for an account inquiry.

## Consumer expectation

- Request: `GET /api/v1/accounts/{accountId}`
- Required authorization: OAuth2 scope `accounts.read`
- Expected status: `200`
- Required response fields: `accountId`, `currency`, `availableBalance`, `status`
- `availableBalance` is a decimal string, not a floating-point JSON number.
- Unknown optional response fields must be ignored.
- For a caller without permission, response is `403` with the standard error envelope.

## Example fixture

```json
{
  "accountId": "ACC-10001",
  "currency": "USD",
  "availableBalance": "1250.50",
  "status": "ACTIVE"
}
```

## Contract test pseudocode

```text
given valid token with accounts.read
when GET /api/v1/accounts/ACC-10001
then status is 200
and response contains accountId, currency, availableBalance, status
and availableBalance is a decimal string

given token without accounts.read
when GET /api/v1/accounts/ACC-10001
then status is 403
```

Use Pact or an equivalent contract-testing framework if it fits the organization's language stack. The contract is the shared artifact; the framework is an implementation choice.
