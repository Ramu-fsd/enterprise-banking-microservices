# Config Server HTTP API

With the server running on `localhost:8888`, use the standard Config Server URL pattern:

`/{application}/{profile}[/{label}]`

Examples:
- `/demo-client/default`
- `/demo-client/dev`
- `/demo-client/dev/main` (label is backend-dependent; native backend does not provide Git branch semantics)

The response includes metadata and one or more property sources. The Config Client consumes this API; applications should not normally hard-code calls to the endpoint themselves.

## Troubleshooting
- `404`: check application name, profile, and file naming.
- Empty property sources: verify `search-locations` and the server working directory.
- Connection refused: confirm the server is listening on port 8888.
- YAML parse error: validate indentation and scalar types.
