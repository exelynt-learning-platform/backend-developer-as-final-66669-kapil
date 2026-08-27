package com.multigenesys.booking.dto.reservation;

import com.multigenesys.booking.entity.ReservationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Payload to update reservation status")
public class ReservationStatusUpdateRequest {

    @NotNull(message = "Reservation status is required (PENDING, CONFIRMED, CANCELLED)")
    @Schema(description = "New reservation status", example = "CONFIRMED")
    private ReservationStatus status;

    public ReservationStatusUpdateRequest() {
    }

    public ReservationStatusUpdateRequest(ReservationStatus status) {
        this.status = status;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private ReservationStatus status;

        public Builder status(ReservationStatus status) { this.status = status; return this; }

        public ReservationStatusUpdateRequest build() {
            return new ReservationStatusUpdateRequest(status);
        }
    }

    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }
}

