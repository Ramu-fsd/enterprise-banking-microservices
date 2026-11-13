package com.ram.fintech.inventory;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    private final Map<String, Integer> stock = new ConcurrentHashMap<>(
            Map.of("PAYMENT-BOOK", 100, "CARD-READER", 25));

    @GetMapping("/{sku}")
    public InventoryResponse get(@PathVariable String sku) {
        Integer quantity = stock.get(sku);
        if (quantity == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown SKU");
        return new InventoryResponse(sku, quantity);
    }

    @PostMapping("/{sku}/reserve")
    public ReservationResponse reserve(@PathVariable String sku, @RequestBody ReservationRequest request) {
        if (request.quantity() == null || request.quantity() < 1)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "quantity must be positive");

        Integer remaining = stock.compute(sku, (key, current) -> {
            if (current == null) throw new UnknownSkuException();
            if (current < request.quantity()) throw new InsufficientStockException();
            return current - request.quantity();
        });
        return new ReservationResponse(sku, request.quantity(), remaining, "RESERVED");
    }

    @ExceptionHandler(UnknownSkuException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    Map<String, String> unknownSku() { return Map.of("error", "Unknown SKU"); }

    @ExceptionHandler(InsufficientStockException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    Map<String, String> insufficient() { return Map.of("error", "Insufficient stock"); }

    record InventoryResponse(String sku, int availableQuantity) {}
    record ReservationRequest(Integer quantity) {}
    record ReservationResponse(String sku, int reservedQuantity, int remainingQuantity, String status) {}
    static class UnknownSkuException extends RuntimeException {}
    static class InsufficientStockException extends RuntimeException {}
}
