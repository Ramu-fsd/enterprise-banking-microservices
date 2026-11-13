package com.ram.fintech.payment.ratelimit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class TokenBucketRateLimiter {
    private final long capacity;
    private final long refillTokens;
    private final long refillPeriodNanos;
    private long availableTokens;
    private long lastRefillNanos;

    public TokenBucketRateLimiter(
            @Value("${resilience.rate-limiter.capacity:5}") long capacity,
            @Value("${resilience.rate-limiter.refill-tokens:5}") long refillTokens,
            @Value("${resilience.rate-limiter.refill-period:10s}") Duration refillPeriod) {
        if (capacity < 1 || refillTokens < 1 || refillPeriod.isZero() || refillPeriod.isNegative()) {
            throw new IllegalArgumentException("Rate limiter values must be positive");
        }
        this.capacity = capacity;
        this.refillTokens = refillTokens;
        this.refillPeriodNanos = refillPeriod.toNanos();
        this.availableTokens = capacity;
        this.lastRefillNanos = System.nanoTime();
    }

    public synchronized void acquire() {
        refill();
        if (availableTokens > 0) {
            availableTokens--;
            return;
        }
        long elapsed = System.nanoTime() - lastRefillNanos;
        long remaining = Math.max(1, refillPeriodNanos - elapsed);
        long retryAfterSeconds = Math.max(1, (long) Math.ceil(remaining / 1_000_000_000.0));
        throw new RateLimitExceededException(retryAfterSeconds);
    }

    private void refill() {
        long now = System.nanoTime();
        long elapsed = now - lastRefillNanos;
        if (elapsed < refillPeriodNanos) return;

        long completedPeriods = elapsed / refillPeriodNanos;
        long tokensToAdd;
        try {
            tokensToAdd = Math.multiplyExact(completedPeriods, refillTokens);
        } catch (ArithmeticException ex) {
            tokensToAdd = capacity;
        }
        availableTokens = Math.min(capacity, availableTokens + Math.min(tokensToAdd, capacity));
        lastRefillNanos += completedPeriods * refillPeriodNanos;
    }

    public synchronized Snapshot snapshot() {
        refill();
        return new Snapshot(availableTokens, capacity, refillTokens,
                Duration.ofNanos(refillPeriodNanos).toMillis());
    }

    public record Snapshot(long availableTokens, long capacity, long refillTokens, long refillPeriodMillis) {}
}
