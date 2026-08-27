package com.multigenesys.booking.dto.reservation;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Schema(description = "Request payload to create a new reservation. Note: User identity is extracted automatically from the JWT.")
public class ReservationCreateRequest {

    @NotNull(message = "Resource ID is required")
    @Schema(description = "ID of the resource being booked", example = "1")
    private Long resourceId;

    @NotNull(message = "Start time is required")
    @FutureOrPresent(message = "Start time must be current or in the future")
    @Schema(description = "Reservation start timestamp (ISO-8601)", example = "2026-09-01T10:00:00")
    private LocalDateTime startTime;

    @NotNull(message = "End time is required")
    @Future(message = "End time must be in the future")
    @Schema(description = "Reservation end timestamp (ISO-8601)", example = "2026-09-01T12:00:00")
    private LocalDateTime endTime;

    @Schema(description = "Optional notes or purpose of reservation", example = "Quarterly Architecture Review Meeting")
    private String notes;

    public ReservationCreateRequest() {
    }

    public ReservationCreateRequest(Long resourceId, LocalDateTime startTime, LocalDateTime endTime, String notes) {
        this.resourceId = resourceId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.notes = notes;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long resourceId;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private String notes;

        public Builder resourceId(Long resourceId) { this.resourceId = resourceId; return this; }
        public Builder startTime(LocalDateTime startTime) { this.startTime = startTime; return this; }
        public Builder endTime(LocalDateTime endTime) { this.endTime = endTime; return this; }
        public Builder notes(String notes) { this.notes = notes; return this; }

        public ReservationCreateRequest build() {
            return new ReservationCreateRequest(resourceId, startTime, endTime, notes);
        }
    }

    public Long getResourceId() { return resourceId; }
    public void setResourceId(Long resourceId) { this.resourceId = resourceId; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}

