package com.ram.fintech.customer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api")
public class CustomerController {
    private final SimulationState state;
    private final int port;
    public CustomerController(SimulationState state, @Value("${server.port}") int port) {
        this.state = state; this.port = port;
    }
    @GetMapping("/customers/{customerId}")
    public CustomerResponse find(@PathVariable String customerId) throws InterruptedException {
        if (state.get() == SimulationState.Mode.UNAVAILABLE) throw new ServiceUnavailableException();
        if (state.get() == SimulationState.Mode.SLOW) Thread.sleep(5000);
        return new CustomerResponse(customerId, "Ravi Kumar", "ACTIVE", port);
    }
    @PostMapping("/simulation/{mode}")
    public SimulationResponse setMode(@PathVariable String mode) {
        state.set(SimulationState.Mode.valueOf(mode.toUpperCase()));
        return new SimulationResponse(state.get().name(), port);
    }
    public record CustomerResponse(String customerId, String customerName, String status, int instancePort) {}
    public record SimulationResponse(String mode, int instancePort) {}
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    static class ServiceUnavailableException extends RuntimeException {}
}
