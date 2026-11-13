package com.ram.fintech.risk;

import org.springframework.stereotype.Component;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class SimulationState {
    public enum Mode { NORMAL, SLOW, UNAVAILABLE }
    private final AtomicReference<Mode> mode = new AtomicReference<>(Mode.NORMAL);
    public Mode get() { return mode.get(); }
    public void set(Mode value) { mode.set(value); }
}
