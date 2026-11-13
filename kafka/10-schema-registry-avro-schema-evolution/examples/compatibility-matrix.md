# Avro compatibility quick matrix

Compatibility is directional. “New” and “old” refer to schema versions, not deployment timestamps alone.

| Mode | New schema reads old data? | Old schema reads new data? | Transitive? |
|---|---:|---:|---:|
| BACKWARD | Yes | Not guaranteed | No |
| FORWARD | Not guaranteed | Yes | No |
| FULL | Yes | Yes | No |
| BACKWARD_TRANSITIVE | Yes, against all prior versions | Not guaranteed | Yes |
| FORWARD_TRANSITIVE | Not guaranteed | Yes, against all prior versions | Yes |
| FULL_TRANSITIVE | Yes, against all prior versions | Yes, against all prior versions | Yes |

## How to reason about the direction

- **Backward**: a consumer using the new reader schema can read records written with the old writer schema.
- **Forward**: a consumer using the old reader schema can read records written with the new writer schema.
- **Full**: both directions are supported.
- **Transitive**: compatibility is checked against every prior schema version, not just the latest one.

## Example

V1 has `eventId` and `paymentId`. V2 adds `channel` as `["null", "string"]` with `default: null`.

A V2 reader can resolve a V1 record because it can supply the default for the missing `channel`. Whether the reverse direction is safe depends on the new writer's data and the exact compatibility rules. Validate using the registry's compatibility endpoint/tool rather than relying on intuition.

## Important caveats

- Compatibility rules are format- and registry-implementation-aware.
- Defaults participate in schema resolution; they do not automatically mean the producer writes that value.
- A schema can pass structural compatibility and still change business meaning.
- Always test using the exact registry version, subject strategy and policy used in production.
