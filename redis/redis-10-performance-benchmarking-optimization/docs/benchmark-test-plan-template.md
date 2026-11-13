# Redis Benchmark Test Plan Template

## Objective
Describe the performance question and the service SLO being validated.

## Environment
- Redis version / managed service:
- Topology (standalone, Sentinel, Cluster):
- Instance/node sizing:
- Client library and version:
- Application replica count:
- Network location:
- Test date:

## Workload model
- Read/write ratio:
- Commands:
- Key cardinality:
- Payload size distribution:
- Hot-key percentage:
- TTL distribution:
- Concurrency:
- Expected peak operations/second:

## Scenarios
- [ ] Warm cache baseline
- [ ] Cold cache
- [ ] Normal traffic
- [ ] Peak traffic
- [ ] Burst traffic
- [ ] Hot key
- [ ] Large payload
- [ ] Pipeline batch-size comparison
- [ ] Connection-pool comparison
- [ ] Expiration/eviction pressure
- [ ] Failover or node interruption
- [ ] Redis unavailable / database fallback

## Results
| Scenario | Throughput | p50 | p95 | p99 | Errors | CPU | Memory |
|---|---:|---:|---:|---:|---:|---:|---:|
| Baseline | | | | | | | |
| Tuned | | | | | | | |

## Conclusions
- Bottleneck:
- Change made:
- Measured improvement:
- Regression / trade-off:
- Follow-up:
