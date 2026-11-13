# Hash Slot and Key Design

## Slot calculation

Redis Cluster maps each key to one of 16,384 slots. The slot is computed from CRC16, with a hash-tag rule for keys containing a non-empty `{...}` substring.

```text
account:{123}:balance
account:{123}:holds
account:{123}:metadata
```

The tag `123` determines the slot for each key above.

## Design checklist

- [ ] Use stable, high-cardinality identifiers in tags.
- [ ] Group only keys that genuinely need same-slot operations.
- [ ] Avoid global tags that force unrelated data onto one slot.
- [ ] Check representative slots using `CLUSTER KEYSLOT`.
- [ ] Test multi-key commands and scripts against a real cluster.
- [ ] Review hot-key and hot-slot metrics, not only key counts.

## Example patterns

| Pattern | Intent | Notes |
|---|---|---|
| `customer:{id}:profile` | Customer cache | Customer-scoped |
| `account:{id}:balance-view` | Account view | Account-scoped |
| `account:{id}:holds` | Related holds | Same tag enables slot locality |
| `session:{sessionId}` | Session | High cardinality |
| `rate:{clientId}:minute` | Rate counter | Distribution by client |

Avoid `global:{bank}:...` for every customer unless intentionally accepting a single-slot concentration.
