package com.ram.fintech.payment.ratelimit;

import org.junit.jupiter.api.Test;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

class TokenBucketRateLimiterTest {
    @Test
    void allowsRequestsUpToInitialCapacity() {
        var limiter = new TokenBucketRateLimiter(3, 3, Duration.ofSeconds(10));
        limiter.acquire();
        limiter.acquire();
        limiter.acquire();
        assertEquals(0, limiter.snapshot().availableTokens());
        assertThrows(RateLimitExceededException.class, limiter::acquire);
    }

    @Test
    void refillsTokensAfterConfiguredPeriod() throws InterruptedException {
        var limiter = new TokenBucketRateLimiter(2, 2, Duration.ofMillis(30));
        limiter.acquire();
        limiter.acquire();
        assertThrows(RateLimitExceededException.class, limiter::acquire);
        Thread.sleep(40);
        limiter.acquire();
        assertEquals(1, limiter.snapshot().availableTokens());
    }

    @Test
    void rejectsInvalidConfiguration() {
        assertThrows(IllegalArgumentException.class,
                () -> new TokenBucketRateLimiter(0, 1, Duration.ofSeconds(1)));
    }
}
