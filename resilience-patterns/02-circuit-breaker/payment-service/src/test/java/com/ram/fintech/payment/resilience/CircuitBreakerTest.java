package com.ram.fintech.payment.resilience;

import org.junit.jupiter.api.Test;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;

class CircuitBreakerTest {
    private CircuitBreaker newBreaker(Duration openDuration) {
        return new CircuitBreaker(4, 4, 50, openDuration, 2);
    }

    @Test
    void opensWhenFailureThresholdIsReachedAndRejectsCalls() {
        CircuitBreaker breaker = newBreaker(Duration.ofSeconds(30));
        for (int i = 0; i < 4; i++) {
            assertThrows(IllegalStateException.class,
                    () -> breaker.execute(() -> { throw new IllegalStateException("down"); }));
        }
        assertEquals(CircuitBreaker.State.OPEN, breaker.snapshot().state());
        assertThrows(CircuitBreakerOpenException.class,
                () -> breaker.execute(() -> "should not execute"));
    }

    @Test
    void transitionsToHalfOpenAndClosesAfterSuccessfulTrialCalls() throws Exception {
        CircuitBreaker breaker = newBreaker(Duration.ofMillis(1));
        for (int i = 0; i < 4; i++) {
            assertThrows(IllegalStateException.class,
                    () -> breaker.execute(() -> { throw new IllegalStateException("down"); }));
        }
        Thread.sleep(5);
        assertEquals("ok", breaker.execute(() -> "ok"));
        assertEquals("ok", breaker.execute(() -> "ok"));
        assertEquals(CircuitBreaker.State.CLOSED, breaker.snapshot().state());
    }

    @Test
    void doesNotExecuteActionWhileOpen() {
        CircuitBreaker breaker = newBreaker(Duration.ofSeconds(30));
        for (int i = 0; i < 4; i++) {
            assertThrows(IllegalArgumentException.class,
                    () -> breaker.execute(() -> { throw new IllegalArgumentException(); }));
        }
        AtomicInteger calls = new AtomicInteger();
        assertThrows(CircuitBreakerOpenException.class,
                () -> breaker.execute(() -> { calls.incrementAndGet(); return "x"; }));
        assertEquals(0, calls.get());
    }
}
