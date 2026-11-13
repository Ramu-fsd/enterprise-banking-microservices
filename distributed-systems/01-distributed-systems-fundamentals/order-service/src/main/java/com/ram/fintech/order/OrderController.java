package com.ram.fintech.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final InventoryClient inventory;
    private final Map<String, OrderResponse> orders = new ConcurrentHashMap<>();

    OrderController(InventoryClient inventory) { this.inventory = inventory; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody CreateOrderRequest request) {
        if (orders.containsKey(request.orderId()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order already exists");
        try {
            InventoryClient.Reservation reservation =
                    inventory.reserve(request.sku(), request.quantity());
            OrderResponse response = new OrderResponse(request.orderId(), request.sku(),
                    request.quantity(), "ACCEPTED", reservation.status(),
                    reservation.remainingQuantity());
            orders.put(request.orderId(), response);
            return response;
        } catch (RestClientException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Inventory service call failed; remote outcome may be unknown", ex);
        }
    }

    @GetMapping("/{orderId}")
    public OrderResponse get(@PathVariable String orderId) {
        OrderResponse response = orders.get(orderId);
        if (response == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found");
        return response;
    }

    record CreateOrderRequest(@NotBlank String orderId, @NotBlank String sku, @Min(1) int quantity) {}
    record OrderResponse(String orderId, String sku, int quantity, String orderStatus,
                         String inventoryStatus, int remainingInventory) {}
}
