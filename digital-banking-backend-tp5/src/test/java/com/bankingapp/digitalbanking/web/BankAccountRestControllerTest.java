package com.bankingapp.digitalbanking.web;

import com.bankingapp.digitalbanking.dtos.CurrentAccountRequestDTO;
import com.bankingapp.digitalbanking.dtos.CustomerDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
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
class BankAccountRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateCustomerThenCurrentAccount() throws Exception {
        CustomerDTO customerDTO = new CustomerDTO();
        customerDTO.setName("Test Client");
        customerDTO.setEmail("test.client@example.com");

        String response = mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customerDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Client"))
                .andReturn().getResponse().getContentAsString();

        CustomerDTO created = objectMapper.readValue(response, CustomerDTO.class);

        CurrentAccountRequestDTO request = new CurrentAccountRequestDTO();
        request.setInitialBalance(1000);
        request.setOverDraft(200);
        request.setCustomerId(created.getId());

        mockMvc.perform(post("/api/accounts/current")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(1000))
                .andExpect(jsonPath("$.overDraft").value(200));
    }

    @Test
    void shouldReturn404ForUnknownAccount() throws Exception {
        mockMvc.perform(get("/api/accounts/unknown-id"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldListCustomers() throws Exception {
        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk());
    }
}
