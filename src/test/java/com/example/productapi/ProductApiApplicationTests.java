package com.example.productapi;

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
class ProductApiApplicationTests {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @Test
    void operationsCrud() throws Exception {
        String created = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Ordinateur Portable","description":"Laptop 15 pouces","price":1200.50,"quantity":10}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Ordinateur Portable"))
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn().getResponse().getContentAsString();
        long id = objectMapper.readTree(created).get("id").asLong();

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
        mockMvc.perform(get("/api/products/{id}", id))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));

        mockMvc.perform(put("/api/products/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Ordinateur Portable Pro","description":"Laptop 15 pouces amélioré","price":1300.00,"quantity":8}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ordinateur Portable Pro"))
                .andExpect(jsonPath("$.price").value(1300.0))
                .andExpect(jsonPath("$.quantity").value(8));

        mockMvc.perform(delete("/api/products/{id}", id))
                .andExpect(status().isNoContent()).andExpect(content().string(""));
        mockMvc.perform(get("/api/products/{id}", id))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.error").exists());
        mockMvc.perform(get("/api/products")).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")]").isEmpty());
    }

    @Test
    void validationNomObligatoire() throws Exception {
        mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description":"Laptop","price":100,"quantity":1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").value("Le nom est obligatoire"));
    }

    @Test
    void validationPrixQuantite() throws Exception {
        mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Test","price":-1,"quantity":-5}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.price").exists())
                .andExpect(jsonPath("$.quantity").exists());
    }

    @Test
    void ressourceIntrouvable() throws Exception {
        mockMvc.perform(get("/api/products/999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Produit introuvable avec l'id: 999"));
        mockMvc.perform(delete("/api/products/999")).andExpect(status().isNotFound());
        mockMvc.perform(put("/api/products/999").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Test","price":1,"quantity":0}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void jsonMalforme() throws Exception {
        mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Corps JSON invalide"));
    }
}
