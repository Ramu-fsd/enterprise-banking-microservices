package com.ram.fintech.payment.resilience;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.Callable;

@Component
public class CircuitBreaker {
    public enum State { CLOSED, OPEN, HALF_OPEN }

    private final int windowSize;
    private final int minimumCalls;
    private final double failureRateThreshold;
    private final long openDurationMillis;
    private final int halfOpenPermittedCalls;

    private final Deque<Boolean> outcomes = new ArrayDeque<>();
    private State state = State.CLOSED;
    private long openedAtMillis;
    private int halfOpenCalls;
    private int halfOpenSuccesses;

    public CircuitBreaker(
            @Value("${resilience.circuit-breaker.window-size:5}") int windowSize,
            @Value("${resilience.circuit-breaker.minimum-calls:5}") int minimumCalls,
            @Value("${resilience.circuit-breaker.failure-rate-threshold:50}") double failureRateThreshold,
            @Value("${resilience.circuit-breaker.open-state-duration:5s}") Duration openDuration,
            @Value("${resilience.circuit-breaker.half-open-permitted-calls:2}") int halfOpenPermittedCalls) {
        if (windowSize < 1 || minimumCalls < 1 || minimumCalls > windowSize
                || failureRateThreshold <= 0 || failureRateThreshold > 100
                || halfOpenPermittedCalls < 1) {
            throw new IllegalArgumentException("Invalid circuit-breaker configuration");
        }
        this.windowSize = windowSize;
        this.minimumCalls = minimumCalls;
        this.failureRateThreshold = failureRateThreshold;
        this.openDurationMillis = openDuration.toMillis();
        this.halfOpenPermittedCalls = halfOpenPermittedCalls;
    }

    public synchronized <T> T execute(Callable<T> action) {
        beforeCall();
        try {
            T result = action.call();
            recordSuccess();
            return result;
        } catch (RuntimeException ex) {
            recordFailure();
            throw ex;
        } catch (Exception ex) {
            recordFailure();
            throw new RuntimeException(ex);
        }
    }

    private void beforeCall() {
        if (state == State.OPEN) {
            if (System.currentTimeMillis() - openedAtMillis >= openDurationMillis) {
                state = State.HALF_OPEN;
                halfOpenCalls = 0;
                halfOpenSuccesses = 0;
            } else {
                throw new CircuitBreakerOpenException("Circuit is OPEN; request rejected");
            }
        }
        if (state == State.HALF_OPEN) {
            if (halfOpenCalls >= halfOpenPermittedCalls) {
                throw new CircuitBreakerOpenException("Circuit is HALF_OPEN; trial-call limit reached");
            }
            halfOpenCalls++;
        }
    }

    private synchronized void recordSuccess() {
        if (state == State.HALF_OPEN) {
            halfOpenSuccesses++;
            if (halfOpenSuccesses >= halfOpenPermittedCalls) {
                state = State.CLOSED;
                outcomes.clear();
                halfOpenCalls = 0;
                halfOpenSuccesses = 0;
            }
            return;
        }
        recordOutcome(true);
    }

    private synchronized void recordFailure() {
        if (state == State.HALF_OPEN) {
            open();
            return;
        }
        recordOutcome(false);
        if (outcomes.size() >= minimumCalls) {
            long failures = outcomes.stream().filter(success -> !success).count();
            double failureRate = failures * 100.0 / outcomes.size();
            if (failureRate >= failureRateThreshold) open();
        }
    }

    private void recordOutcome(boolean success) {
        outcomes.addLast(success);
        while (outcomes.size() > windowSize) outcomes.removeFirst();
    }

    private void open() {
        state = State.OPEN;
        openedAtMillis = System.currentTimeMillis();
        halfOpenCalls = 0;
        halfOpenSuccesses = 0;
    }

    public synchronized Snapshot snapshot() {
        long failures = outcomes.stream().filter(success -> !success).count();
        return new Snapshot(state, outcomes.size(), failures, halfOpenCalls, halfOpenSuccesses);
    }

    public record Snapshot(State state, int windowSize, long failureCount,
                           int halfOpenCalls, int halfOpenSuccesses) {}
}
