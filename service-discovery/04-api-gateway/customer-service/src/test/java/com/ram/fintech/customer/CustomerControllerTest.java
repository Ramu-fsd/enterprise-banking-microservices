package com.ram.fintech.customer;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {
    @Autowired MockMvc mockMvc;

    @Test
    void returnsCustomerDetails() throws Exception {
        mockMvc.perform(get("/api/customers/CUST-GW-1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value("CUST-GW-1001"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }
}
