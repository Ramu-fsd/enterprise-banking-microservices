package com.ram.fintech.cap;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;

@RestController
@RequestMapping("/api/cap")
public class CapController {

    private final ReplicaStore store = new ReplicaStore();

    @GetMapping("/status")
    public ReplicaStore.Status status() {
        return store.status();
    }

    @PostMapping("/write")
    public ReplicaStore.BalanceSnapshot write(@Valid @RequestBody WriteRequest request) {
        return store.write(request.accountId(), request.balance());
    }

    @GetMapping("/read")
    public ReadResponse read(@RequestParam(defaultValue = "B") String node,
                             @RequestParam(defaultValue = "STRICT") ReadPolicy policy) {
        try {
            ReplicaStore.BalanceSnapshot snapshot = store.read(node, policy);
            return new ReadResponse(snapshot.accountId(), snapshot.balance(),
                    snapshot.version(), snapshot.updatedAt(), snapshot.stale(), policy.name());
        } catch (ReplicaStore.StaleReplicaException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    @PostMapping("/partition")
    public ReplicaStore.Status partition(@RequestParam boolean enabled) {
        store.setPartition(enabled);
        return store.status();
    }

    @PostMapping("/heal")
    public ReplicaStore.Status heal() {
        store.heal();
        return store.status();
    }

    public enum ReadPolicy { STRICT, AVAILABLE }

    public record WriteRequest(@NotBlank String accountId,
                               @PositiveOrZero BigDecimal balance) {}

    public record ReadResponse(String accountId, BigDecimal balance, long version,
                               Instant updatedAt, boolean stale, String policy) {}
}
