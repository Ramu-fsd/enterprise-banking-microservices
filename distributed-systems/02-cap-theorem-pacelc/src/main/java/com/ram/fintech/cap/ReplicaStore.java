package com.ram.fintech.cap;

import java.math.BigDecimal;
import java.time.Instant;

import static com.ram.fintech.cap.CapController.ReadPolicy;

final class ReplicaStore {
    private BalanceSnapshot primary =
            new BalanceSnapshot("ACCT-1001", new BigDecimal("10000.00"), 1, Instant.now(), false);
    private BalanceSnapshot replica = primary;
    private boolean partitioned;

    synchronized BalanceSnapshot write(String accountId, BigDecimal balance) {
        primary = new BalanceSnapshot(accountId, balance, primary.version() + 1, Instant.now(), false);
        if (!partitioned) {
            replica = primary;
        }
        return primary;
    }

    synchronized BalanceSnapshot read(String node, ReadPolicy policy) {
        if ("A".equalsIgnoreCase(node)) {
            return primary;
        }
        if (!"B".equalsIgnoreCase(node)) {
            throw new IllegalArgumentException("node must be A or B");
        }
        boolean stale = replica.version() < primary.version();
        if (stale && policy == ReadPolicy.STRICT) {
            throw new StaleReplicaException(
                    "Replica B is behind primary A; strict read rejected during simulated partition");
        }
        return new BalanceSnapshot(replica.accountId(), replica.balance(),
                replica.version(), replica.updatedAt(), stale);
    }

    synchronized Status setPartition(boolean enabled) {
        partitioned = enabled;
        if (!enabled) {
            replica = primary;
        }
        return status();
    }

    synchronized Status heal() {
        partitioned = false;
        replica = primary;
        return status();
    }

    synchronized Status status() {
        return new Status(partitioned, primary.version(), replica.version(),
                primary.balance(), replica.balance(), replica.version() < primary.version());
    }

    record BalanceSnapshot(String accountId, BigDecimal balance, long version,
                           Instant updatedAt, boolean stale) {}
    record Status(boolean partitioned, long primaryVersion, long replicaVersion,
                  BigDecimal primaryBalance, BigDecimal replicaBalance, boolean replicaStale) {}

    static class StaleReplicaException extends RuntimeException {
        StaleReplicaException(String message) { super(message); }
    }
}
