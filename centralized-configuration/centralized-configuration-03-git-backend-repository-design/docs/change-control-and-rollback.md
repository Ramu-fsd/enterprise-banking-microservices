# Configuration Change Control and Rollback

## Pull request checklist
- Explain property, owner, business purpose, and affected services.
- Include before/after values and environment scope.
- Assess latency, capacity, downstream limits, and security.
- Validate YAML and policy; run secret scanning.
- Obtain service-owner/platform/security approval as required.
- Include a rollback plan.

## Rollback
1. Identify the last known-good tag or commit.
2. Confirm affected services and configuration label.
3. Revert or select the approved prior revision.
4. Refresh/restart affected services through the rollout process.
5. Verify health, errors, latency, and business metrics.
6. Preserve incident evidence.

Do not force-push or rewrite protected production history as a routine rollback.
