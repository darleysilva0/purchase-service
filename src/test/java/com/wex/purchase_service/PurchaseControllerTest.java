package com.wex.purchase_service;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;



@SpringBootTest
@AutoConfigureMockMvc
class PurchaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreatePurchase() throws Exception {

        String body = """
        {
          "description": "Headphones",
          "transactionDate": "2026-05-03",
          "purchaseAmountUsd": 100.00
        }
        """;

        mockMvc.perform(post("/api/purchases").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.description").value("Headphones"));
    }

    @Test
    void shouldFindPurchaseById() throws Exception {

        String body = """
        {
          "description": "Headphones",
          "transactionDate": "2026-05-03",
          "purchaseAmountUsd": 100.00
        }
        """;

        String response = mockMvc.perform(post("/api/purchases")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)).andReturn().getResponse().getContentAsString();

        String id = objectMapper.readTree(response).get("id").asText();

        mockMvc.perform(get("/api/purchases/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Headphones"));
    }
}
