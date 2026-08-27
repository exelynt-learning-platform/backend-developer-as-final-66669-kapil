package com.multigenesys.booking.dto.reservation;

import com.multigenesys.booking.dto.auth.UserDto;
import com.multigenesys.booking.dto.resource.ResourceSummaryDto;
import com.multigenesys.booking.entity.ReservationStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Reservation details response")
public class ReservationResponse {

    @Schema(description = "Reservation ID", example = "1")
    private Long id;

    @Schema(description = "Booked resource information")
    private ResourceSummaryDto resource;

    @Schema(description = "User who made the reservation")
    private UserDto user;

    @Schema(description = "Booking start timestamp", example = "2026-09-01T10:00:00")
    private LocalDateTime startTime;

    @Schema(description = "Booking end timestamp", example = "2026-09-01T12:00:00")
    private LocalDateTime endTime;

    @Schema(description = "Booking status", example = "CONFIRMED")
    private ReservationStatus status;

    @Schema(description = "Calculated total price as a decimal value", example = "151.00")
    private BigDecimal totalPrice;

    @Schema(description = "Notes or remarks", example = "Quarterly Architecture Review Meeting")
    private String notes;

    @Schema(description = "Timestamp when reservation was created")
    private LocalDateTime createdAt;

    @Schema(description = "Timestamp when reservation was last updated")
    private LocalDateTime updatedAt;

    public ReservationResponse() {
    }

    public ReservationResponse(Long id, ResourceSummaryDto resource, UserDto user, LocalDateTime startTime, LocalDateTime endTime, ReservationStatus status, BigDecimal totalPrice, String notes, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.resource = resource;
        this.user = user;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.totalPrice = totalPrice;
        this.notes = notes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private ResourceSummaryDto resource;
        private UserDto user;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private ReservationStatus status;
        private BigDecimal totalPrice;
        private String notes;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder resource(ResourceSummaryDto resource) { this.resource = resource; return this; }
        public Builder user(UserDto user) { this.user = user; return this; }
        public Builder startTime(LocalDateTime startTime) { this.startTime = startTime; return this; }
        public Builder endTime(LocalDateTime endTime) { this.endTime = endTime; return this; }
        public Builder status(ReservationStatus status) { this.status = status; return this; }
        public Builder totalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; return this; }
        public Builder notes(String notes) { this.notes = notes; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public ReservationResponse build() {
            return new ReservationResponse(id, resource, user, startTime, endTime, status, totalPrice, notes, createdAt, updatedAt);
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ResourceSummaryDto getResource() { return resource; }
    public void setResource(ResourceSummaryDto resource) { this.resource = resource; }

    public UserDto getUser() { return user; }
    public void setUser(UserDto user) { this.user = user; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }

    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

