# Provider Contract Verification Example

Provider verification proves that the service implementation still satisfies consumer expectations.

## Verification setup

1. Retrieve approved consumer contract versions from the contract broker or repository.
2. Start provider in an isolated test environment.
3. Seed synthetic account fixture data.
4. Configure a test JWT issuer or a controlled security test seam.
5. Replay consumer interactions.
6. Verify status, headers, schema, and documented error behavior.
7. Publish verification result against the provider build version.

## Provider assertions

- Required response fields remain present and correctly typed.
- Optional fields do not become unexpectedly mandatory.
- Error envelope and HTTP status remain stable.
- Authentication and scope failures remain enforced.
- Provider does not leak internal hostnames or exception messages.
- Data authorization is tested separately with multiple synthetic principals.

A provider passing one consumer contract does not prove correctness for all consumers. Maintain a representative contract suite and an API-level regression suite.
