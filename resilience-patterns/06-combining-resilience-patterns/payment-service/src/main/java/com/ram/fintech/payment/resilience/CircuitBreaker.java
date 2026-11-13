package com.ram.fintech.payment.resilience;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Supplier;

@Component
public class CircuitBreaker {
    public enum State { CLOSED, OPEN, HALF_OPEN }
    private final int windowSize, minimumCalls, halfOpenPermittedCalls;
    private final double threshold;
    private final long openDurationMillis;
    private final Deque<Boolean> outcomes = new ArrayDeque<>();
    private State state = State.CLOSED;
    private long openedAt;
    private int halfOpenCalls, halfOpenSuccesses;

    public CircuitBreaker(@Value("${resilience.circuit-breaker.window-size:5}") int windowSize,
                          @Value("${resilience.circuit-breaker.minimum-calls:5}") int minimumCalls,
                          @Value("${resilience.circuit-breaker.failure-rate-threshold:50}") double threshold,
                          @Value("${resilience.circuit-breaker.open-state-duration:5s}") Duration openDuration,
                          @Value("${resilience.circuit-breaker.half-open-permitted-calls:2}") int halfOpenPermittedCalls) {
        if (windowSize < 1 || minimumCalls < 1 || minimumCalls > windowSize
                || threshold <= 0 || threshold > 100 || halfOpenPermittedCalls < 1)
            throw new IllegalArgumentException("Invalid circuit breaker configuration");
        this.windowSize = windowSize; this.minimumCalls = minimumCalls; this.threshold = threshold;
        this.openDurationMillis = openDuration.toMillis(); this.halfOpenPermittedCalls = halfOpenPermittedCalls;
    }

    public <T> T execute(Supplier<T> action) {
        beforeCall();
        try {
            T result = action.get();
            success();
            return result;
        } catch (RuntimeException ex) {
            failure();
            throw ex;
        }
    }
    private synchronized void beforeCall() {
        if (state == State.OPEN) {
            if (System.currentTimeMillis() - openedAt >= openDurationMillis) {
                state = State.HALF_OPEN; halfOpenCalls = 0; halfOpenSuccesses = 0;
            } else throw new CircuitOpenException("Risk circuit is OPEN");
        }
        if (state == State.HALF_OPEN) {
            if (halfOpenCalls >= halfOpenPermittedCalls)
                throw new CircuitOpenException("Risk circuit HALF_OPEN trial limit reached");
            halfOpenCalls++;
        }
    }
    private synchronized void success() {
        if (state == State.HALF_OPEN) {
            if (++halfOpenSuccesses >= halfOpenPermittedCalls) {
                state = State.CLOSED; outcomes.clear(); halfOpenCalls = 0; halfOpenSuccesses = 0;
            }
        } else record(true);
    }
    private synchronized void failure() {
        if (state == State.HALF_OPEN) { open(); return; }
        record(false);
        if (outcomes.size() >= minimumCalls) {
            long failures = outcomes.stream().filter(v -> !v).count();
            if (failures * 100.0 / outcomes.size() >= threshold) open();
        }
    }
    private void record(boolean success) {
        outcomes.addLast(success);
        while (outcomes.size() > windowSize) outcomes.removeFirst();
    }
    private void open() { state = State.OPEN; openedAt = System.currentTimeMillis(); halfOpenCalls = 0; halfOpenSuccesses = 0; }
    public synchronized Snapshot snapshot() {
        long failures = outcomes.stream().filter(v -> !v).count();
        return new Snapshot(state, outcomes.size(), failures, halfOpenCalls, halfOpenSuccesses);
    }
    public record Snapshot(State state, int recordedCalls, long failures, int halfOpenCalls, int halfOpenSuccesses) {}
    public static class CircuitOpenException extends RuntimeException {
        public CircuitOpenException(String message) { super(message); }
    }
}
