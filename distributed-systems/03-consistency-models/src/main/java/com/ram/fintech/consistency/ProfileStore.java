package com.ram.fintech.consistency;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ProfileStore {

    private final Map<String, ProfileSnapshot> primary = new ConcurrentHashMap<>();
    private final Map<String, ProfileSnapshot> replica = new ConcurrentHashMap<>();

    public ProfileStore() {
        ProfileSnapshot initial = new ProfileSnapshot(
                "CUST-1001", "customer@example.com", true, 1, Instant.now());
        primary.put(initial.customerId(), initial);
        replica.put(initial.customerId(), initial);
    }

    public ProfileSnapshot update(String customerId, String email, boolean marketingOptIn) {
        return primary.compute(customerId, (id, current) -> {
            long nextVersion = current == null ? 1 : current.version() + 1;
            return new ProfileSnapshot(id, email, marketingOptIn, nextVersion, Instant.now());
        });
    }

    public ProfileSnapshot readPrimary(String customerId) {
        ProfileSnapshot result = primary.get(customerId);
        if (result == null) throw new ProfileNotFoundException(customerId);
        return result;
    }

    public ProfileSnapshot readReplica(String customerId) {
        ProfileSnapshot result = replica.get(customerId);
        if (result == null) throw new ProfileNotFoundException(customerId);
        return result;
    }

    public synchronized int synchronize() {
        replica.clear();
        replica.putAll(primary);
        return replica.size();
    }

    public ProfileSnapshot readAtLeastVersion(String customerId, long minVersion) {
        ProfileSnapshot result = readReplica(customerId);
        if (result.version() < minVersion) {
            throw new ReplicaBehindException(result.version(), minVersion);
        }
        return result;
    }

    public record ProfileSnapshot(String customerId, String email, boolean marketingOptIn,
                                  long version, Instant updatedAt) {}

    public static class ProfileNotFoundException extends RuntimeException {
        public ProfileNotFoundException(String id) { super("Profile not found: " + id); }
    }

    public static class ReplicaBehindException extends RuntimeException {
        public ReplicaBehindException(long actual, long required) {
            super("Replica version " + actual + " is behind required version " + required);
        }
    }
}
