package com.multigenesys.booking.dto.reservation;

import com.multigenesys.booking.entity.ReservationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Schema(description = "Payload to update an existing reservation")
public class ReservationUpdateRequest {

    @NotNull(message = "Start time is required")
    @FutureOrPresent(message = "Start time must be current or in the future")
    @Schema(description = "Updated start time", example = "2026-09-01T14:00:00")
    private LocalDateTime startTime;

    @NotNull(message = "End time is required")
    @Future(message = "End time must be in the future")
    @Schema(description = "Updated end time", example = "2026-09-01T16:00:00")
    private LocalDateTime endTime;

    @Schema(description = "Optional status update (ADMIN only)", example = "CONFIRMED")
    private ReservationStatus status;

    @Schema(description = "Updated notes", example = "Rescheduled to afternoon slot")
    private String notes;

    public ReservationUpdateRequest() {
    }

    public ReservationUpdateRequest(LocalDateTime startTime, LocalDateTime endTime, ReservationStatus status, String notes) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.notes = notes;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private ReservationStatus status;
        private String notes;

        public Builder startTime(LocalDateTime startTime) { this.startTime = startTime; return this; }
        public Builder endTime(LocalDateTime endTime) { this.endTime = endTime; return this; }
        public Builder status(ReservationStatus status) { this.status = status; return this; }
        public Builder notes(String notes) { this.notes = notes; return this; }

        public ReservationUpdateRequest build() {
            return new ReservationUpdateRequest(startTime, endTime, status, notes);
        }
    }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}

