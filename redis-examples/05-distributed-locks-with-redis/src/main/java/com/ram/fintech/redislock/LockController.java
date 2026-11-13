package com.ram.fintech.redislock;

import java.time.Duration;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/locks")
public class LockController {
    private final RedisLockService lockService;

    public LockController(RedisLockService lockService) {
        this.lockService = lockService;
    }

    @PostMapping("/{resource}")
    public RedisLockService.LockAcquisition acquire(
            @PathVariable String resource,
            @RequestParam(defaultValue = "15000") @Min(1) long leaseMillis) {
        if (leaseMillis < 1) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "leaseMillis must be positive");
        return lockService.acquire(resource, Duration.ofMillis(leaseMillis));
    }

    @PostMapping("/{resource}/renew")
    public LockActionResponse renew(@PathVariable String resource, @RequestBody TokenRequest request) {
        boolean renewed = lockService.renew(resource, request.ownerToken(), Duration.ofMillis(request.leaseMillis()));
        return new LockActionResponse(renewed, renewed ? "Lock lease renewed" : "Lock not owned or lease expired");
    }

    @DeleteMapping("/{resource}")
    public LockActionResponse release(@PathVariable String resource, @RequestBody TokenOnlyRequest request) {
        boolean released = lockService.release(resource, request.ownerToken());
        return new LockActionResponse(released, released ? "Lock released" : "Lock not owned or lease expired");
    }

    public record TokenOnlyRequest(@NotBlank String ownerToken) {}
    public record TokenRequest(@NotBlank String ownerToken, @Min(1) long leaseMillis) {}
    public record LockActionResponse(boolean successful, String message) {}
}
