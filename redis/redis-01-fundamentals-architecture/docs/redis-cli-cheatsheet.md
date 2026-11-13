# Redis CLI Cheat Sheet — Fundamentals

## Connection and server

```redis
PING
INFO
INFO memory
INFO replication
DBSIZE
```

## Strings

```redis
SET key value
GET key
MSET key1 value1 key2 value2
MGET key1 key2
INCR counter
INCRBY counter 10
SET key value EX 60
```

## Hashes

```redis
HSET customer:1 name "Asha" tier "GOLD"
HGET customer:1 name
HGETALL customer:1
HDEL customer:1 tier
```

## Lists

```redis
LPUSH jobs job-1 job-2
RPUSH jobs job-3
LRANGE jobs 0 -1
LPOP jobs
RPOP jobs
```

## Sets

```redis
SADD roles:admin user-1 user-2
SMEMBERS roles:admin
SISMEMBER roles:admin user-1
SREM roles:admin user-2
```

## Sorted sets

```redis
ZADD leaderboard 100 user-1 150 user-2
ZRANGE leaderboard 0 -1 WITHSCORES
ZREVRANGE leaderboard 0 2 WITHSCORES
```

## Key management and TTL

```redis
TYPE key
EXISTS key
TTL key
PTTL key
EXPIRE key 120
PERSIST key
DEL key
UNLINK key
SCAN 0 MATCH customer:* COUNT 100
```

Prefer `SCAN` over `KEYS *` for incremental keyspace inspection on production-sized datasets.
