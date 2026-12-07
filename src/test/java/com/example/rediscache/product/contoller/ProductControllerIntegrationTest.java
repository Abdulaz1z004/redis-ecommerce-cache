package com.example.rediscache.product.contoller;

import com.example.rediscache.product.entity.Product;
import com.example.rediscache.product.repository.ProductRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;


    @Test
    void shouldCreateRetrieveUpdateAndDeleteProduct() throws Exception {

        String slug = "test-product-" + UUID.randomUUID();

        String updatedSlug = slug + "-updated";


        // CREATE
        String createJson = """
                {
                    "name": "Test Product",
                    "slug": "%s",
                    "description": "Testing product",
                    "price": 199.99,
                    "stockQuantity": 10
                }
                """.formatted(slug);


        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test Product"))
                .andExpect(jsonPath("$.slug").value(slug));


        Product created = productRepository.findBySlug(slug)
                .orElseThrow();

        Long productId = created.getId();


        // RETRIEVE
        mockMvc.perform(get("/api/products/" + productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(productId));


        // UPDATE
        String updateJson = """
                {
                    "name": "Updated Product",
                    "slug": "%s",
                    "description": "Updated description",
                    "price": 299.99,
                    "stockQuantity": 15
                }
                """.formatted(updatedSlug);


        mockMvc.perform(put("/api/products/" + productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Product"))
                .andExpect(jsonPath("$.price").value(299.99));


        // DELETE
        mockMvc.perform(delete("/api/products/" + productId))
                .andExpect(status().isNoContent());


        // VERIFY DELETION
        mockMvc.perform(get("/api/products/" + productId))
                .andExpect(status().isNotFound());
    }


    @Test
    void shouldRejectInvalidProductRequest() throws Exception {

        String invalidJson = """
                {
                    "name": "",
                    "slug": "invalid slug",
                    "description": "Test",
                    "price": -100,
                    "stockQuantity": -5
                }
                """;


        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }


    @Test
    void shouldReturn404WhenProductDoesNotExist() throws Exception {

        mockMvc.perform(get("/api/products/9223372036854775807"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }
}