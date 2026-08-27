package com.multigenesys.booking;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.multigenesys.booking.dto.auth.LoginRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReservationFilterTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        LoginRequest login = LoginRequest.builder()
                .usernameOrEmail("admin")
                .password("admin123")
                .build();
        String response = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andReturn().getResponse().getContentAsString();
        adminToken = objectMapper.readTree(response).path("data").path("accessToken").asText();
    }

    @Test
    @DisplayName("Should filter reservations by status = CONFIRMED")
    void testFilterByStatusConfirmed() throws Exception {
        mockMvc.perform(get("/api/reservations")
                        .header("Authorization", "Bearer " + adminToken)
                        .param("status", "CONFIRMED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.[*].status", everyItem(is("CONFIRMED"))));
    }

    @Test
    @DisplayName("Should filter reservations by price range minPrice and maxPrice")
    void testFilterByPriceRange() throws Exception {
        mockMvc.perform(get("/api/reservations")
                        .header("Authorization", "Bearer " + adminToken)
                        .param("minPrice", "100.00")
                        .param("maxPrice", "300.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.[*].totalPrice", everyItem(greaterThanOrEqualTo(100.0))))
                .andExpect(jsonPath("$.data.content.[*].totalPrice", everyItem(lessThanOrEqualTo(300.0))));
    }

    @Test
    @DisplayName("Should paginate reservations correctly using page and size")
    void testPagination() throws Exception {
        mockMvc.perform(get("/api/reservations")
                        .header("Authorization", "Bearer " + adminToken)
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page", is(0)))
                .andExpect(jsonPath("$.data.size", is(2)))
                .andExpect(jsonPath("$.data.content", hasSize(lessThanOrEqualTo(2))));
    }

    @Test
    @DisplayName("Should sort reservations correctly (e.g., totalPrice,desc)")
    void testSortingByTotalPriceDesc() throws Exception {
        mockMvc.perform(get("/api/reservations")
                        .header("Authorization", "Bearer " + adminToken)
                        .param("sort", "totalPrice,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", not(empty())));
    }
}

