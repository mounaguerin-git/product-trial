package fr.guerin.products.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@WithMockUser
class CartControllerIT {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /api/v1/carts/{clientId} — return cart (200)")
    @Sql(value = "/sql/cart-two-products.sql")
    void getCart_ok() throws Exception {
        String clientId = "client-123";

        mockMvc.perform(get("/api/v1/carts/{clientId}", clientId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.clientId").value(clientId))
                .andExpect(jsonPath("$.items", hasSize(2)));
    }

    @Test
    @DisplayName("POST /api/v1/carts/{clientId}/products/{productId}?quantity=2 — add product in cart (200)")
    void addProduct_ok() throws Exception {
        String clientId = "client-123";
        long productId = 1000L;
        int quantity = 2;

        mockMvc.perform(post("/api/v1/carts/{clientId}/products/{productId}", clientId, productId)
                        .param("quantity", String.valueOf(quantity))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.clientId").value(clientId))
                .andExpect(jsonPath("$.items").isArray())
                .andExpect(jsonPath("$.items[0].productId").value((int) productId))
                .andExpect(jsonPath("$.items[0].quantity").value(quantity))
                .andExpect(jsonPath("$.total").value(130));
    }

    @Test
    @DisplayName("DELETE /api/v1/carts/{clientId}/products/{productId} — delete product from cart (200)")
    @Sql(value = "/sql/cart-two-products.sql")
    void removeProduct_ok() throws Exception {
        String clientId = "client-123";
        long productId = 1000L;

        mockMvc.perform(delete("/api/v1/carts/{clientId}/products/{productId}", clientId, productId))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.clientId").value(clientId))
                .andExpect(jsonPath("$.items", hasSize(1)));
    }

    @Test
    @DisplayName("DELETE /api/v1/carts/{clientId}/clear — clear cart (204)")
    @Sql(value = "/sql/cart-two-products.sql")
    void clearCart_noContent() throws Exception {
        String clientId = "client-123";

        mockMvc.perform(delete("/api/v1/carts/{clientId}/clear", clientId))
                .andExpect(status().isNoContent());
    }
}
