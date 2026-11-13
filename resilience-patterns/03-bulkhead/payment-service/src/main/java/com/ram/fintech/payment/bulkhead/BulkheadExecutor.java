package com.ram.fintech.payment.bulkhead;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.*;

@Component
public class BulkheadExecutor {
    private final ThreadPoolExecutor executor;
    private final long acquireTimeoutMillis;

    public BulkheadExecutor(
            @Value("${resilience.bulkhead.core-threads:2}") int coreThreads,
            @Value("${resilience.bulkhead.max-threads:2}") int maxThreads,
            @Value("${resilience.bulkhead.queue-capacity:1}") int queueCapacity,
            @Value("${resilience.bulkhead.acquire-timeout:100ms}") java.time.Duration acquireTimeout) {
        if (coreThreads < 1 || maxThreads < coreThreads || queueCapacity < 1) {
            throw new IllegalArgumentException("Invalid bulkhead executor configuration");
        }
        this.acquireTimeoutMillis = acquireTimeout.toMillis();
        this.executor = new ThreadPoolExecutor(
                coreThreads, maxThreads, 0L, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(queueCapacity),
                r -> {
                    Thread t = new Thread(r);
                    t.setName("risk-bulkhead-" + t.threadId());
                    t.setDaemon(true);
                    return t;
                },
                new ThreadPoolExecutor.AbortPolicy());
    }

    public <T> T execute(Callable<T> task) {
        Future<T> future;
        try {
            future = executor.submit(task);
        } catch (RejectedExecutionException ex) {
            throw new BulkheadFullException("Risk bulkhead is at capacity", ex);
        }
        try {
            return future.get(acquireTimeoutMillis + 10_000, TimeUnit.MILLISECONDS);
        } catch (TimeoutException ex) {
            future.cancel(true);
            throw new BulkheadFullException("Timed out waiting for isolated risk work", ex);
        } catch (InterruptedException ex) {
            future.cancel(true);
            Thread.currentThread().interrupt();
            throw new BulkheadFullException("Interrupted while waiting for risk assessment", ex);
        } catch (ExecutionException ex) {
            Throwable cause = ex.getCause();
            if (cause instanceof RuntimeException runtimeException) throw runtimeException;
            throw new IllegalStateException("Risk assessment failed", cause);
        }
    }

    public Snapshot snapshot() {
        return new Snapshot(executor.getActiveCount(), executor.getPoolSize(),
                executor.getQueue().size(), executor.getQueue().remainingCapacity(),
                executor.getCorePoolSize(), executor.getMaximumPoolSize());
    }

    public record Snapshot(int activeThreads, int poolSize, int queuedTasks,
                           int remainingQueueCapacity, int coreThreads, int maxThreads) {}
}
