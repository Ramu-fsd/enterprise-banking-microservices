package com.ram.fintech.order;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerTest {
    @Autowired MockMvc mvc;
    @MockBean InventoryClient inventory;

    @Test
    void createsOrderAfterInventoryReservation() throws Exception {
        when(inventory.reserve(eq("PAYMENT-BOOK"), eq(2)))
                .thenReturn(new InventoryClient.Reservation("PAYMENT-BOOK", 2, 98, "RESERVED"));
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"ORD-TEST-1\",\"sku\":\"PAYMENT-BOOK\",\"quantity\":2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderStatus").value("ACCEPTED"))
                .andExpect(jsonPath("$.remainingInventory").value(98));
    }
}
