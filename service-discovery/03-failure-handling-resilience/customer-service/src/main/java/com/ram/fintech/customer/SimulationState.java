package com.ram.fintech.customer;
import org.springframework.stereotype.Component;
import java.util.concurrent.atomic.AtomicReference;
@Component
public class SimulationState {
    public enum Mode { NORMAL, SLOW, UNAVAILABLE }
    private final AtomicReference<Mode> mode = new AtomicReference<>(Mode.NORMAL);
    public Mode get() { return mode.get(); }
    public void set(Mode next) { mode.set(next); }
}
