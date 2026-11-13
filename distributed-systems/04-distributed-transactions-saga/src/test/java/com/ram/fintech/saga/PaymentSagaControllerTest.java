package com.ram.fintech.saga;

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
class PaymentSagaControllerTest {
    @Autowired MockMvc mvc;

    @Test
    void successfulSagaCompletes() throws Exception {
        mvc.perform(post("/api/payments").contentType(MediaType.APPLICATION_JSON)
                .content("{\"paymentId\":\"PAY-TEST-1\",\"fromAccount\":\"ACCT-1001\",\"toAccount\":\"ACCT-2001\",\"amount\":\"100.00\"}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void ledgerFailureCompensatesDebitAndHold() throws Exception {
        mvc.perform(post("/api/simulation/failure")
                .param("paymentId", "PAY-TEST-2").param("step", "LEDGER_POST"))
                .andExpect(status().isOk());

        mvc.perform(post("/api/payments").contentType(MediaType.APPLICATION_JSON)
                .content("{\"paymentId\":\"PAY-TEST-2\",\"fromAccount\":\"ACCT-1001\",\"toAccount\":\"ACCT-2001\",\"amount\":\"125.00\"}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("COMPENSATED"))
                .andExpect(jsonPath("$.history[?(@.step == 'ACCOUNT_DEBIT_COMPENSATION')].state").isNotEmpty());
    }
}
