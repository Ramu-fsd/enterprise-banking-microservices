# Eviction Policy Decision Matrix

## Start with the data contract

| Question | If yes | Design direction |
|---|---|---|
| Can every value be recomputed from an authoritative store? | Yes | Cache-oriented eviction may be acceptable |
| Must writes fail rather than discard existing keys? | Yes | Evaluate `noeviction` and handle OOM errors |
| Should only TTL-managed keys be eligible? | Yes | Evaluate a `volatile-*` policy |
| Is recency a good predictor of future access? | Yes | Evaluate LRU |
| Is repeated frequency more important than recent access? | Yes | Evaluate LFU |
| Are all keys equally disposable? | Yes | Random policy may be acceptable after testing |

## Policy comparison

| Policy | What it selects | Main risk / caveat |
|---|---|---|
| `noeviction` | Selects no key | New writes can fail under memory pressure |
| `allkeys-lru` | Least-recently-used among all keys | A frequently needed key can still be evicted after inactivity |
| `volatile-lru` | LRU among keys with TTL | No eligible TTL keys means writes can fail |
| `allkeys-lfu` | Least-frequently-used among all keys | Frequency history may not match sudden workload shifts |
| `volatile-lfu` | LFU among keys with TTL | Same eligible-key limitation |
| `allkeys-random` | Random key among all keys | May evict hot keys |
| `volatile-random` | Random key among TTL keys | May evict useful TTL keys |
| `volatile-ttl` | Keys with the shortest remaining TTL | May remove values still useful to callers |

## Practical guidance

- Separate cache data from state that has stronger correctness requirements.
- Do not depend on an eviction policy to enforce business retention.
- Use a dedicated Redis deployment or separately managed capacity for workloads with different data-loss contracts.
- Test under realistic key distributions, expiration patterns, and peak traffic.
- Define application behavior for cache misses and Redis write failures.
- Review the exact Redis version and managed-service configuration before rollout.
