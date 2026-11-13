package com.ram.fintech.payment.bulkhead;

import org.junit.jupiter.api.Test;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;

class BulkheadExecutorTest {
    @Test
    void reportsConfiguredCapacity() {
        BulkheadExecutor executor = new BulkheadExecutor(2, 2, 1, java.time.Duration.ofMillis(100));
        var snapshot = executor.snapshot();
        assertEquals(2, snapshot.coreThreads());
        assertEquals(2, snapshot.maxThreads());
        assertEquals(1, snapshot.remainingQueueCapacity());
    }

    @Test
    void rejectsWorkWhenWorkersAndQueueAreSaturated() throws Exception {
        BulkheadExecutor executor = new BulkheadExecutor(1, 1, 1, java.time.Duration.ofMillis(100));
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);

        Thread first = new Thread(() -> {
            try { executor.execute(() -> { started.countDown(); release.await(); return "first"; }); }
            catch (Exception ignored) { }
        });
        first.start();
        assertTrue(started.await(1, TimeUnit.SECONDS));

        Thread second = new Thread(() -> {
            try { executor.execute(() -> { release.await(); return "second"; }); }
            catch (Exception ignored) { }
        });
        second.start();

        long deadline = System.currentTimeMillis() + 1000;
        while (executor.snapshot().queuedTasks() == 0 && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }
        assertEquals(1, executor.snapshot().queuedTasks());
        assertThrows(BulkheadFullException.class, () -> executor.execute(() -> "third"));

        release.countDown();
        first.join(1000);
        second.join(1000);
    }
}
