package com.ram.fintech.cap;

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
class CapControllerTest {
    @Autowired MockMvc mvc;

    @Test
    void strictReadRejectsStaleReplicaDuringPartition() throws Exception {
        mvc.perform(post("/api/cap/partition").param("enabled", "true"))
                .andExpect(status().isOk());

        mvc.perform(post("/api/cap/write").contentType(MediaType.APPLICATION_JSON)
                .content("{\"accountId\":\"ACCT-1001\",\"balance\":\"12500.00\"}"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/cap/read").param("node", "B").param("policy", "STRICT"))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void availableReadReturnsStaleReplicaDuringPartition() throws Exception {
        mvc.perform(post("/api/cap/partition").param("enabled", "true"));
        mvc.perform(post("/api/cap/write").contentType(MediaType.APPLICATION_JSON)
                .content("{\"accountId\":\"ACCT-1001\",\"balance\":\"13000.00\"}"));

        mvc.perform(get("/api/cap/read").param("node", "B").param("policy", "AVAILABLE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stale").value(true));
    }

    @Test
    void healingPartitionSynchronizesReplica() throws Exception {
        mvc.perform(post("/api/cap/partition").param("enabled", "true"));
        mvc.perform(post("/api/cap/write").contentType(MediaType.APPLICATION_JSON)
                .content("{\"accountId\":\"ACCT-1001\",\"balance\":\"14000.00\"}"));
        mvc.perform(post("/api/cap/heal")).andExpect(status().isOk());

        mvc.perform(get("/api/cap/read").param("node", "B").param("policy", "STRICT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stale").value(false));
    }
}
