package com.ram.fintech.consistency;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ConsistencyControllerTest {

    @Autowired MockMvc mvc;

    @Test
    void replicaCanBeStaleUntilSynchronization() throws Exception {
        mvc.perform(put("/api/profiles/CUST-1001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"updated@example.com\",\"marketingOptIn\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(2));

        mvc.perform(get("/api/profiles/CUST-1001/replica"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(1));

        mvc.perform(post("/api/replication/sync"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/profiles/CUST-1001/replica"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(2));
    }

    @Test
    void sessionReadRejectsReplicaBelowMinimumVersion() throws Exception {
        mvc.perform(put("/api/profiles/CUST-1001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"new@example.com\",\"marketingOptIn\":true}"));

        mvc.perform(get("/api/profiles/CUST-1001/session").param("minVersion", "2"))
                .andExpect(status().isServiceUnavailable());
    }
}
