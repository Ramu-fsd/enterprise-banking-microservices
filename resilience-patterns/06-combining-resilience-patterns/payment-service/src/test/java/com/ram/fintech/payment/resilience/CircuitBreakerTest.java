package com.ram.fintech.payment.resilience;

import org.junit.jupiter.api.Test;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

class CircuitBreakerTest {
    @Test void opensAfterFailureThresholdAndRejectsFurtherCalls() {
        var breaker = new CircuitBreaker(2, 2, 50, Duration.ofSeconds(30), 1);
        assertThrows(IllegalStateException.class, () -> breaker.execute(() -> { throw new IllegalStateException(); }));
        assertThrows(IllegalStateException.class, () -> breaker.execute(() -> { throw new IllegalStateException(); }));
        assertEquals(CircuitBreaker.State.OPEN, breaker.snapshot().state());
        assertThrows(CircuitBreaker.CircuitOpenException.class, () -> breaker.execute(() -> "no"));
    }
}
