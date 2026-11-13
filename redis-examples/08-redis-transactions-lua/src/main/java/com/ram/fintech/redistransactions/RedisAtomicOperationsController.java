package com.ram.fintech.redistransactions;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/inventory")
public class RedisAtomicOperationsController {
    private final RedisAtomicOperationsService service;

    public RedisAtomicOperationsController(RedisAtomicOperationsService service) {
        this.service = service;
    }

    @PutMapping("/{sku}/available")
    public InventoryResponse setAvailable(@PathVariable String sku, @RequestParam @Min(0) long quantity) {
        service.setAvailableInventory(sku, quantity);
        return new InventoryResponse(sku, quantity, "Inventory initialized");
    }

    @PostMapping("/{sku}/reserve")
    public ReservationResponse reserve(@PathVariable String sku, @RequestBody @Valid ReservationRequest request) {
        boolean reserved = service.reserveInventory(sku, request.quantity());
        String available = service.getAvailableInventory(sku);
        return new ReservationResponse(sku, request.quantity(), reserved,
                reserved ? "Inventory reserved" : "Insufficient inventory", available);
    }

    public record ReservationRequest(@Min(1) long quantity) {}
    public record InventoryResponse(String sku, long availableQuantity, String message) {}
    public record ReservationResponse(String sku, long requestedQuantity, boolean reserved,
                                      String message, String remainingQuantity) {}
}
