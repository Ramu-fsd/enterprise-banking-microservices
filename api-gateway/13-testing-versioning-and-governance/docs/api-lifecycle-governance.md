# API Lifecycle Governance

## Lifecycle

```mermaid
flowchart LR
  D["Discover business capability"] --> C["Design contract"]
  C --> S["Security and domain review"]
  S --> T["Test and compatibility gates"]
  T --> P["Publish to API catalog"]
  P --> O["Operate and measure adoption"]
  O --> Dep["Deprecate with migration plan"]
  Dep --> Ret["Retire after consumer exit"]
```

## Required ownership

Every API has:
- Business capability owner.
- Technical product owner.
- Provider/service owner.
- Security and data-classification owner.
- Consumer support contact.
- Published support and deprecation policy.

## Review checklist

- Is the resource model domain-aligned?
- Are operations idempotent where needed?
- Are pagination, filtering, sorting, and limits bounded?
- Are authorization scopes and object-level rules explicit?
- Are PII and sensitive financial fields minimized?
- Are error codes stable and actionable?
- Are latency, availability, and quota expectations documented?
- Is the contract published and discoverable?
- Is consumer migration and deprecation support defined?
