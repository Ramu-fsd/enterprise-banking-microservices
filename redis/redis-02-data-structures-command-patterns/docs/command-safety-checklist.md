# Redis Command Safety Checklist

Before using a command in production, verify:

- [ ] Time complexity for the expected collection size.
- [ ] Maximum number of returned elements.
- [ ] Whether the command can block or monopolize Redis execution.
- [ ] Whether the key/collection can grow without a bound.
- [ ] Whether incremental scanning or pagination is available.
- [ ] Whether the operation is atomic enough for the business requirement.
- [ ] Whether retries can duplicate side effects.
- [ ] Whether the command is compatible with Redis Cluster key-slot constraints.
- [ ] Whether latency and memory impact are observable.

Avoid `KEYS *` on production keyspaces. Prefer `SCAN`-family iteration and bound collection reads.
