# Configuration Change and Refresh Sequence

```mermaid
sequenceDiagram
  participant Dev as Engineer
  participant Git as Protected Git
  participant CI as CI Validation
  participant CS as Config Server
  participant Bus as RabbitMQ / Bus
  participant App as Service Pods
  participant Vault as Vault

  Dev->>Git: Submit pull request
  Git->>CI: Trigger validation
  CI-->>Git: YAML/schema/policy checks pass
  Dev->>Git: Merge approved change
  App->>CS: Fetch config at startup (app/profile/label)
  CS->>Git: Resolve committed config
  Git-->>CS: Approved property sources
  CS-->>App: Configuration response
  App->>Vault: Authenticate with workload identity
  Vault-->>App: Authorized secret values / lease metadata
  Note over Git,CS: Configuration change is committed separately from refresh
  CS->>Bus: Publish controlled refresh event
  Bus-->>App: Deliver refresh event
  App->>CS: Re-fetch configuration
  CS-->>App: Updated property sources
  App-->>App: Refresh-scoped beans re-created
```

## Operational notes
- A Git merge does not automatically guarantee every running pod has reloaded the new values.
- Define whether CI/CD, an approved operator, or a webhook triggers refresh.
- Prefer scoped refresh where supported over refreshing every service for every change.
- Validate application behavior after refresh and retain the previous known-good commit for rollback.
- Never include secret values in refresh event payloads or logs.
