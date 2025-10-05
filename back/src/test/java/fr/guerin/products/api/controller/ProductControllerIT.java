package fr.guerin.products.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static fr.guerin.products.api.common.TestDataFactory.dto;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.core.AnyOf.anyOf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@WithMockUser
class ProductControllerIT {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /api/v1/products — return products")
    void list_ok() throws Exception {

        mockMvc.perform(get("/api/v1/products")
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].id", is(1029)))
                .andExpect(jsonPath("$.content[1].id", is(1028)))
                .andExpect(jsonPath("$.size", is(2)))
                .andExpect(jsonPath("$.totalElements", is(30)))
                .andExpect(jsonPath("$.pageable.pageNumber", anyOf(is(0), notNullValue())));
    }

    @Test
    @DisplayName("POST /api/v1/products — create product => 201 CREATED")
    @WithMockUser(username = "admin@guerinshop.com")
    void create_created201() throws Exception {

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto(null))))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.id", is(1)))
                        .andExpect(jsonPath("$.name", is("A powerful laptop")));
    }

    @Test
    @DisplayName("POST /api/v1/products — update product  => 200 OK")
    @WithMockUser(username = "admin@guerinshop.com")
    void update_ok200() throws Exception {

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto(1001L,"Black Watch V55"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1001)))
                .andExpect(jsonPath("$.name", is("Black Watch V55")));
    }

    @Test
    @DisplayName("DELETE /api/v1/products/{id} — delete by id => 204 NO_CONTENT")
    @WithMockUser(username = "admin@guerinshop.com")
    void delete_noContent204() throws Exception {
        Long id = 1025L;

        mockMvc.perform(delete("/api/v1/products/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /api/v1/products/{id}  EntityNotFound exception => 404 Not Found")
    @WithMockUser(username = "admin@guerinshop.com")
    void delete_notFound404() throws Exception {
        Long id = 999L;
        mockMvc.perform(delete("/api/v1/products/{id}", id).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/v1/products/{id} — EntityNotFound => 404 via ControllerAdvice")
    @WithMockUser(username = "admin@guerinshop.com")
    void delete_notFound_viaExceptionHandler() throws Exception {
        Long id = 888L;

        mockMvc.perform(delete("/api/v1/products/{id}", id))
                .andExpect(status().isNotFound());
    }
}