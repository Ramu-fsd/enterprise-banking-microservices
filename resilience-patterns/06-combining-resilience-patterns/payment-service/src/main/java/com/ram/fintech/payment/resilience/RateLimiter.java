package com.ram.fintech.payment.resilience;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.time.Duration;

@Component
public class RateLimiter {
    private final long capacity, refillTokens, periodNanos;
    private long tokens, lastRefill;
    public RateLimiter(@Value("${resilience.rate-limiter.capacity:10}") long capacity,
                       @Value("${resilience.rate-limiter.refill-tokens:10}") long refillTokens,
                       @Value("${resilience.rate-limiter.refill-period:10s}") Duration period) {
        if (capacity < 1 || refillTokens < 1 || period.isZero() || period.isNegative())
            throw new IllegalArgumentException("Invalid rate limiter configuration");
        this.capacity = capacity; this.refillTokens = refillTokens;
        this.periodNanos = period.toNanos(); this.tokens = capacity; this.lastRefill = System.nanoTime();
    }
    public synchronized void acquire() {
        refill();
        if (tokens == 0) throw new RateLimitException("Payment API rate limit exceeded");
        tokens--;
    }
    private void refill() {
        long now = System.nanoTime(), elapsed = now - lastRefill;
        if (elapsed >= periodNanos) {
            long periods = elapsed / periodNanos;
            long add;
            try { add = Math.multiplyExact(periods, refillTokens); }
            catch (ArithmeticException ex) { add = capacity; }
            tokens = Math.min(capacity, tokens + Math.min(add, capacity));
            lastRefill += periods * periodNanos;
        }
    }
    public synchronized Snapshot snapshot() { refill(); return new Snapshot(tokens, capacity); }
    public record Snapshot(long availableTokens, long capacity) {}
    public static class RateLimitException extends RuntimeException {
        public RateLimitException(String message) { super(message); }
    }
}
