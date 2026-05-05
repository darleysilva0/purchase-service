package com.wex.purchase_service;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.wex.purchase_service.client.TreasuryClient;
import com.wex.purchase_service.client.TreasuryRate;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

@SpringBootTest
@AutoConfigureMockMvc
class PurchaseControllerConvertTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TreasuryClient treasuryClient;

    @Test
    void shouldConvertPurchaseSuccessfully() throws Exception {

        // MOCK da API externa
        when(treasuryClient.findRates(any(), any(), any()))
                .thenReturn(List.of(new TreasuryRate("Brazil-Real", new BigDecimal("5.00"), LocalDate.of(2026, 5, 3))));

        // cria purchase
        String request = """
                {
                  "description": "Headphones",
                  "transactionDate": "2026-05-03",
                  "purchaseAmountUsd": 100.00
                }
                """;

        String response = mockMvc.perform(post("/api/purchases").contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();

        String id = objectMapper.readTree(response).get("id").asText();

        // chama convert
        mockMvc.perform(get("/api/purchases/{id}/convert", id).param("currency", "Brazil-Real"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.description").value("Headphones"))
                .andExpect(jsonPath("$.originalAmountUsd").value(100.00))
                .andExpect(jsonPath("$.exchangeRate").value(5.00))
                .andExpect(jsonPath("$.convertedAmount").value(500.00));
    }
}