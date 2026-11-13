package com.ram.fintech.payment.resilience;

import org.junit.jupiter.api.Test;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

class RateLimiterTest {
    @Test void rejectsAfterCapacityIsConsumed() {
        var limiter = new RateLimiter(2, 2, Duration.ofSeconds(10));
        limiter.acquire(); limiter.acquire();
        assertThrows(RateLimiter.RateLimitException.class, limiter::acquire);
    }
}
