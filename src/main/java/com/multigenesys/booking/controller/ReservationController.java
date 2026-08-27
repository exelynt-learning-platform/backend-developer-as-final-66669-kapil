package com.multigenesys.booking.controller;

import com.multigenesys.booking.dto.common.ApiResponse;
import com.multigenesys.booking.dto.common.PagedResponse;
import com.multigenesys.booking.dto.reservation.ReservationCreateRequest;
import com.multigenesys.booking.dto.reservation.ReservationResponse;
import com.multigenesys.booking.dto.reservation.ReservationStatusUpdateRequest;
import com.multigenesys.booking.dto.reservation.ReservationUpdateRequest;
import com.multigenesys.booking.entity.ReservationStatus;
import com.multigenesys.booking.service.ReservationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.format.annotation.DateTimeFormat;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/reservations")
@Tag(
        name = "Reservations",
        description = "Reservation booking and management endpoints"
)
@SecurityRequirement(name = "Bearer Authentication")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    // =========================================================
    // CREATE RESERVATION
    // =========================================================

    @PostMapping
    @Operation(
            summary = "Create Reservation",
            description = "Creates a new reservation. The authenticated user identity is taken strictly from the JWT token."
    )
    public ResponseEntity<ApiResponse<ReservationResponse>> createReservation(
            @Valid @RequestBody ReservationCreateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        ReservationResponse response =
                reservationService.createReservation(
                        request,
                        userDetails.getUsername()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        ApiResponse.created(
                                "Reservation created successfully",
                                response
                        )
                );
    }

    // =========================================================
    // GET ALL RESERVATIONS
    // =========================================================

    @GetMapping
    @Operation(
            summary = "List Reservations",
            description = "Retrieves reservations with filtering by status, minPrice, maxPrice, plus pagination and sorting. ADMIN sees all; USER sees only their own."
    )
    public ResponseEntity<ApiResponse<PagedResponse<ReservationResponse>>> getAllReservations(

            @Parameter(
                    description = "Filter by status (PENDING, CONFIRMED, CANCELLED)"
            )
            @RequestParam(required = false)
            ReservationStatus status,

            @Parameter(
                    description = "Filter by minimum total price"
            )
            @RequestParam(required = false)
            BigDecimal minPrice,

            @Parameter(
                    description = "Filter by maximum total price"
            )
            @RequestParam(required = false)
            BigDecimal maxPrice,

            @Parameter(
                    description = "Filter by resource ID"
            )
            @RequestParam(required = false)
            Long resourceId,

            @Parameter(
                    description = "Filter reservations starting after timestamp (ISO-8601)"
            )
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startAfter,

            @Parameter(
                    description = "Filter reservations ending before timestamp (ISO-8601)"
            )
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endBefore,

            @Parameter(
                    description = "Zero-based page index"
            )
            @RequestParam(defaultValue = "0")
            @Min(
                    value = 0,
                    message = "Page must be greater than or equal to 0"
            )
            int page,

            @Parameter(
                    description = "Number of items per page"
            )
            @RequestParam(defaultValue = "10")
            @Min(
                    value = 1,
                    message = "Size must be greater than 0"
            )
            @Max(
                    value = 100,
                    message = "Size must not exceed 100"
            )
            int size,

            @Parameter(
                    description = "Sort property and direction (e.g. startTime,desc or totalPrice,asc)"
            )
            @RequestParam(defaultValue = "createdAt,desc")
            String sort,

            @AuthenticationPrincipal UserDetails userDetails) {

        Sort sortObj = parseSortParameter(sort);

        Pageable pageable = PageRequest.of(
                page,
                size,
                sortObj
        );

        PagedResponse<ReservationResponse> response =
                reservationService.getAllReservations(
                        status,
                        minPrice,
                        maxPrice,
                        resourceId,
                        startAfter,
                        endBefore,
                        pageable,
                        userDetails.getUsername()
                );

        return ResponseEntity.ok(
                ApiResponse.ok(response)
        );
    }

    // =========================================================
    // GET RESERVATION BY ID
    // =========================================================

    @GetMapping("/{id}")
    @Operation(
            summary = "Get Reservation by ID",
            description = "Retrieves reservation details. ADMIN can view any; USER can view only their own."
    )
    public ResponseEntity<ApiResponse<ReservationResponse>> getReservationById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        ReservationResponse response =
                reservationService.getReservationById(
                        id,
                        userDetails.getUsername()
                );

        return ResponseEntity.ok(
                ApiResponse.ok(response)
        );
    }

    // =========================================================
    // UPDATE RESERVATION
    // =========================================================

    @PutMapping("/{id}")
    @Operation(
            summary = "Update Reservation",
            description = "Updates reservation times and notes. USER can update own; ADMIN can update any."
    )
    public ResponseEntity<ApiResponse<ReservationResponse>> updateReservation(
            @PathVariable Long id,
            @Valid @RequestBody ReservationUpdateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        ReservationResponse response =
                reservationService.updateReservation(
                        id,
                        request,
                        userDetails.getUsername()
                );

        return ResponseEntity.ok(
                ApiResponse.ok(
                        "Reservation updated successfully",
                        response
                )
        );
    }

    // =========================================================
    // UPDATE RESERVATION STATUS - ADMIN ONLY
    // =========================================================

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Update Reservation Status",
            description = "Updates reservation status (PENDING, CONFIRMED, CANCELLED). ADMIN only."
    )
    public ResponseEntity<ApiResponse<ReservationResponse>> updateReservationStatus(
            @PathVariable Long id,
            @Valid @RequestBody ReservationStatusUpdateRequest request) {

        ReservationResponse response =
                reservationService.updateReservationStatus(
                        id,
                        request
                );

        return ResponseEntity.ok(
                ApiResponse.ok(
                        "Reservation status updated successfully",
                        response
                )
        );
    }

    // =========================================================
    // CANCEL RESERVATION
    // =========================================================

    @PatchMapping("/{id}/cancel")
    @Operation(
            summary = "Cancel Reservation",
            description = "Cancels a reservation. USER can cancel own; ADMIN can cancel any."
    )
    public ResponseEntity<ApiResponse<ReservationResponse>> cancelReservation(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        ReservationResponse response =
                reservationService.cancelReservation(
                        id,
                        userDetails.getUsername()
                );

        return ResponseEntity.ok(
                ApiResponse.ok(
                        "Reservation cancelled successfully",
                        response
                )
        );
    }

    // =========================================================
    // DELETE RESERVATION - ADMIN ONLY
    // =========================================================

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Delete Reservation",
            description = "Permanently deletes a reservation record. ADMIN only."
    )
    public ResponseEntity<ApiResponse<Void>> deleteReservation(
            @PathVariable Long id) {

        reservationService.deleteReservation(id);

        return ResponseEntity.ok(
                ApiResponse.ok(
                        "Reservation deleted successfully",
                        null
                )
        );
    }

    // =========================================================
    // SORTING
    // =========================================================

    private Sort parseSortParameter(String sortParam) {

        if (sortParam == null || sortParam.isBlank()) {
            return Sort.by(
                    Sort.Direction.DESC,
                    "createdAt"
            );
        }

        String[] parts = sortParam.split(",");

        String property = parts[0].trim();

        Sort.Direction direction =
                (parts.length > 1 &&
                        "desc".equalsIgnoreCase(parts[1].trim()))
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

        return Sort.by(
                direction,
                property
        );
    }
}