# Redis Structure Selection Matrix

| Requirement | Candidate | Questions to ask |
|---|---|---|
| Cache one serialized object | String | Is whole-object replacement acceptable? |
| Update individual attributes | Hash | Is the field set bounded and well understood? |
| Unique membership | Set | Can membership grow without bound? |
| Ranking / priority | Sorted Set | What is the score and tie-break rule? |
| Retained event processing | Stream | How will pending entries, retries, and retention work? |
| Transient broadcast | Pub/Sub | Can disconnected subscribers miss the notification? |
| Approximate distinct count | HyperLogLog | Is approximation acceptable? |
| Compact boolean flags | Bitmap | Is identifier-to-offset mapping stable? |
| Location radius query | Geospatial | Is location processing justified and privacy-safe? |

For each design, record expected key count, value size, cardinality, read/write rate, TTL/retention, command complexity, and recovery behavior.
