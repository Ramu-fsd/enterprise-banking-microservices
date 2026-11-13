package com.ram.fintech.payment.resilience;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Component
public class SemaphoreBulkhead {
    private final Semaphore semaphore;
    public SemaphoreBulkhead(@Value("${resilience.bulkhead.max-concurrent-calls:3}") int permits) {
        if (permits < 1) throw new IllegalArgumentException("Bulkhead permits must be positive");
        this.semaphore = new Semaphore(permits);
    }
    public <T> T execute(Supplier<T> action) {
        boolean acquired = false;
        try {
            acquired = semaphore.tryAcquire(50, TimeUnit.MILLISECONDS);
            if (!acquired) throw new BulkheadFullException("Risk dependency concurrency limit reached");
            return action.get();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new BulkheadFullException("Interrupted while acquiring bulkhead permit");
        } finally {
            if (acquired) semaphore.release();
        }
    }
    public int availablePermits() { return semaphore.availablePermits(); }
    public static class BulkheadFullException extends RuntimeException {
        public BulkheadFullException(String message) { super(message); }
    }
}
