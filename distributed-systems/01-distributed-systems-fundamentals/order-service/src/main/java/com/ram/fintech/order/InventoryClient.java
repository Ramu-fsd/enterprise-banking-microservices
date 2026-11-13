package com.ram.fintech.order;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Configuration
class InventoryClientConfiguration {
    @Bean
    RestClient inventoryRestClient(RestClient.Builder builder,
            @Value("${inventory.base-url}") String baseUrl) {
        return builder.baseUrl(baseUrl).build();
    }
}

@Component
class InventoryClient {
    private final RestClient client;
    InventoryClient(RestClient inventoryRestClient) { this.client = inventoryRestClient; }

    Reservation reserve(String sku, int quantity) {
        return client.post().uri("/api/inventory/{sku}/reserve", sku)
                .body(new ReservationRequest(quantity)).retrieve().body(Reservation.class);
    }
    record ReservationRequest(int quantity) {}
    record Reservation(String sku, int reservedQuantity, int remainingQuantity, String status) {}
}
