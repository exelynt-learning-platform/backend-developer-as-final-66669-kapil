package com.multigenesys.booking;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.multigenesys.booking.dto.auth.LoginRequest;
import com.multigenesys.booking.dto.reservation.ReservationCreateRequest;
import com.multigenesys.booking.dto.reservation.ReservationStatusUpdateRequest;
import com.multigenesys.booking.entity.ReservationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String adminToken;
    private String userToken;
    private String johnToken;

    @BeforeEach
    void setUp() throws Exception {
        adminToken = login("admin", "admin123");
        userToken = login("user", "user123");
        johnToken = login("john", "user123");
    }

    private String login(String username, String password) throws Exception {
        LoginRequest login = LoginRequest.builder()
                .usernameOrEmail(username)
                .password(password)
                .build();
        String response = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(login)))
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).path("data").path("accessToken").asText();
    }

    @Test
    @DisplayName("USER should create reservation successfully with user identity derived strictly from JWT")
    void testCreateReservation() throws Exception {
        LocalDateTime start = LocalDateTime.now().plusDays(10).withHour(10).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime end = start.plusHours(2);

        ReservationCreateRequest request = ReservationCreateRequest.builder()
                .resourceId(1L) // Executive Boardroom ($120/hr)
                .startTime(start)
                .endTime(end)
                .notes("Quarterly Strategy Session")
                .build();

        mockMvc.perform(post("/api/reservations")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.user.username", is("user")))
                .andExpect(jsonPath("$.data.status", is("PENDING")))
                .andExpect(jsonPath("$.data.totalPrice", is(240.00)))
                .andExpect(jsonPath("$.data.resource.id", is(1)));
    }

    @Test
    @DisplayName("Should reject reservation when end time is before or equal to start time (Validation)")
    void testCreateReservationInvalidTimes() throws Exception {
        LocalDateTime start = LocalDateTime.now().plusDays(10).withHour(14).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime end = start.minusHours(1); // Invalid: before start

        ReservationCreateRequest request = ReservationCreateRequest.builder()
                .resourceId(1L)
                .startTime(start)
                .endTime(end)
                .notes("Invalid times")
                .build();

        mockMvc.perform(post("/api/reservations")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", containsString("End time must be after start time")));
    }

    @Test
    @DisplayName("Should return 409 Conflict when attempting to double-book an already reserved resource slot")
    void testDoubleBookingConflict() throws Exception {
        LocalDateTime start = LocalDateTime.now().plusDays(12).withHour(10).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime end = start.plusHours(2);

        ReservationCreateRequest request = ReservationCreateRequest.builder()
                .resourceId(2L) // Conference Room A
                .startTime(start)
                .endTime(end)
                .notes("First Booking")
                .build();

        // 1st Booking succeeds
        mockMvc.perform(post("/api/reservations")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        // 2nd Booking overlaps -> 409 Conflict
        ReservationCreateRequest overlappingRequest = ReservationCreateRequest.builder()
                .resourceId(2L)
                .startTime(start.plusMinutes(30))
                .endTime(end.plusMinutes(30))
                .notes("Conflicting Booking")
                .build();

        mockMvc.perform(post("/api/reservations")
                        .header("Authorization", "Bearer " + johnToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(overlappingRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.error", is("Reservation Conflict")));
    }

    @Test
    @DisplayName("USER should only see their own reservations on GET /api/reservations")
    void testUserIsolationOnListReservations() throws Exception {
        mockMvc.perform(get("/api/reservations")
                        .header("Authorization", "Bearer " + johnToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.[*].user.username", everyItem(is("john"))));
    }

    @Test
    @DisplayName("ADMIN should see all reservations across all users on GET /api/reservations")
    void testAdminCanSeeAllReservations() throws Exception {
        mockMvc.perform(get("/api/reservations")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements", greaterThan(1)));
    }

    @Test
    @DisplayName("USER should be FORBIDDEN (403) from accessing another user's reservation by ID")
    void testUserCannotAccessOthersReservation() throws Exception {
        mockMvc.perform(get("/api/reservations/1")
                        .header("Authorization", "Bearer " + johnToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)));
    }

    @Test
    @DisplayName("ADMIN should be allowed to access any user's reservation by ID")
    void testAdminCanAccessAnyReservation() throws Exception {
        mockMvc.perform(get("/api/reservations/1")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id", is(1)));
    }

    @Test
    @DisplayName("USER should be able to cancel their own reservation")
    void testUserCanCancelOwnReservation() throws Exception {
        LocalDateTime start = LocalDateTime.now().plusDays(15).withHour(10).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime end = start.plusHours(1);

        ReservationCreateRequest request = ReservationCreateRequest.builder()
                .resourceId(3L)
                .startTime(start)
                .endTime(end)
                .notes("To be cancelled")
                .build();

        String createdRes = mockMvc.perform(post("/api/reservations")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        long id = objectMapper.readTree(createdRes).path("data").path("id").asLong();

        // Cancel
        mockMvc.perform(patch("/api/reservations/" + id + "/cancel")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status", is("CANCELLED")));
    }

    @Test
    @DisplayName("ADMIN should be able to update reservation status to CONFIRMED")
    void testAdminCanUpdateReservationStatus() throws Exception {
        ReservationStatusUpdateRequest statusUpdate = ReservationStatusUpdateRequest.builder()
                .status(ReservationStatus.CONFIRMED)
                .build();

        mockMvc.perform(patch("/api/reservations/2/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(statusUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status", is("CONFIRMED")));
    }
}

