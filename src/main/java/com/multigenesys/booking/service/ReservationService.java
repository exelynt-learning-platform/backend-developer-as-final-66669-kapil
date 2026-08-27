package com.multigenesys.booking.service;

import com.multigenesys.booking.dto.common.PagedResponse;
import com.multigenesys.booking.dto.reservation.ReservationCreateRequest;
import com.multigenesys.booking.dto.reservation.ReservationResponse;
import com.multigenesys.booking.dto.reservation.ReservationStatusUpdateRequest;
import com.multigenesys.booking.dto.reservation.ReservationUpdateRequest;
import com.multigenesys.booking.entity.*;
import com.multigenesys.booking.exception.BadRequestException;
import com.multigenesys.booking.exception.ForbiddenException;
import com.multigenesys.booking.exception.ReservationConflictException;
import com.multigenesys.booking.exception.ResourceNotFoundException;
import com.multigenesys.booking.repository.ReservationRepository;
import com.multigenesys.booking.repository.ResourceRepository;
import com.multigenesys.booking.repository.UserRepository;
import com.multigenesys.booking.specification.ReservationSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ResourceRepository resourceRepository;
    private final UserRepository userRepository;
    private final ResourceService resourceService;
    private final AuthService authService;

    public ReservationService(ReservationRepository reservationRepository,
                              ResourceRepository resourceRepository,
                              UserRepository userRepository,
                              ResourceService resourceService,
                              AuthService authService) {
        this.reservationRepository = reservationRepository;
        this.resourceRepository = resourceRepository;
        this.userRepository = userRepository;
        this.resourceService = resourceService;
        this.authService = authService;
    }

    @Transactional
    public ReservationResponse createReservation(ReservationCreateRequest request, String currentUsername) {
        // Enforce user identity strictly from JWT context
        User user = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new BadRequestException("Authenticated user not found: " + currentUsername));

        validateTimeRange(request.getStartTime(), request.getEndTime());

        Resource resource = resourceRepository.findById(request.getResourceId())
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with ID: " + request.getResourceId()));

        if (Boolean.FALSE.equals(resource.getIsAvailable())) {
            throw new BadRequestException("Resource '" + resource.getName() + "' is currently unavailable for booking");
        }

        // Check for booking conflicts / overlapping slots
        List<Reservation> conflicts = reservationRepository.findOverlappingReservations(
                resource.getId(),
                request.getStartTime(),
                request.getEndTime(),
                ReservationStatus.CANCELLED
        );

        if (!conflicts.isEmpty()) {
            throw new ReservationConflictException(
                    "Resource '" + resource.getName() + "' is already reserved during the requested time period (" +
                            request.getStartTime() + " to " + request.getEndTime() + ")"
            );
        }

        // Compute total price as decimal based on duration and hourly rate
        BigDecimal totalPrice = calculatePrice(resource.getPricePerHour(), request.getStartTime(), request.getEndTime());

        Reservation reservation = Reservation.builder()
                .user(user)
                .resource(resource)
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .status(ReservationStatus.PENDING)
                .totalPrice(totalPrice)
                .notes(request.getNotes())
                .build();

        Reservation saved = reservationRepository.save(reservation);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(Long id, String currentUsername) {
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new BadRequestException("Authenticated user not found: " + currentUsername));

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));

        // Enforce ownership: USER can only view own reservation; ADMIN can view any
        if (currentUser.getRole() != Role.ROLE_ADMIN && !reservation.getUser().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Access denied: You can only access your own reservations");
        }

        return mapToResponse(reservation);
    }

    @Transactional(readOnly = true)
    public PagedResponse<ReservationResponse> getAllReservations(
            ReservationStatus status,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Long resourceId,
            LocalDateTime startAfter,
            LocalDateTime endBefore,
            Pageable pageable,
            String currentUsername) {

        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new BadRequestException("Authenticated user not found: " + currentUsername));

        // If USER role, filter by own ID; if ADMIN role, allow viewing all
        Long targetUserId = (currentUser.getRole() == Role.ROLE_ADMIN) ? null : currentUser.getId();

        Specification<Reservation> spec = ReservationSpecification.withFilters(
                targetUserId, status, minPrice, maxPrice, resourceId, startAfter, endBefore
        );

        Page<Reservation> page = reservationRepository.findAll(spec, pageable);
        return PagedResponse.fromPage(page.map(this::mapToResponse));
    }

    @Transactional
    public ReservationResponse updateReservation(Long id, ReservationUpdateRequest request, String currentUsername) {
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new BadRequestException("Authenticated user not found: " + currentUsername));

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));

        // Enforce ownership
        if (currentUser.getRole() != Role.ROLE_ADMIN && !reservation.getUser().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Access denied: You can only update your own reservations");
        }

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new BadRequestException("Cannot modify a cancelled reservation");
        }

        validateTimeRange(request.getStartTime(), request.getEndTime());

        // Check conflicts excluding self
        List<Reservation> conflicts = reservationRepository.findOverlappingReservationsExcludingSelf(
                reservation.getResource().getId(),
                request.getStartTime(),
                request.getEndTime(),
                ReservationStatus.CANCELLED,
                id
        );

        if (!conflicts.isEmpty()) {
            throw new ReservationConflictException("Resource is already booked during the newly requested time interval");
        }

        reservation.setStartTime(request.getStartTime());
        reservation.setEndTime(request.getEndTime());
        reservation.setNotes(request.getNotes());

        // Only ADMIN can change status via general update endpoint
        if (request.getStatus() != null) {
            if (currentUser.getRole() == Role.ROLE_ADMIN) {
                reservation.setStatus(request.getStatus());
            } else if (request.getStatus() == ReservationStatus.CANCELLED) {
                reservation.setStatus(ReservationStatus.CANCELLED);
            } else if (request.getStatus() != reservation.getStatus()) {
                throw new ForbiddenException("Only administrators can update reservation status directly");
            }
        }

        // Recalculate price
        BigDecimal newPrice = calculatePrice(reservation.getResource().getPricePerHour(), request.getStartTime(), request.getEndTime());
        reservation.setTotalPrice(newPrice);

        Reservation updated = reservationRepository.save(reservation);
        return mapToResponse(updated);
    }

    @Transactional
    public ReservationResponse updateReservationStatus(Long id, ReservationStatusUpdateRequest request) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));

        reservation.setStatus(request.getStatus());
        Reservation updated = reservationRepository.save(reservation);
        return mapToResponse(updated);
    }

    @Transactional
    public ReservationResponse cancelReservation(Long id, String currentUsername) {
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new BadRequestException("Authenticated user not found: " + currentUsername));

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));

        if (currentUser.getRole() != Role.ROLE_ADMIN && !reservation.getUser().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Access denied: You can only cancel your own reservations");
        }

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new BadRequestException("Reservation is already cancelled");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation cancelled = reservationRepository.save(reservation);
        return mapToResponse(cancelled);
    }

    @Transactional
    public void deleteReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with ID: " + id));

        reservationRepository.delete(reservation);
    }

    private void validateTimeRange(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new BadRequestException("Start time and end time are required");
        }

        if (!end.isAfter(start)) {
            throw new BadRequestException("End time must be after start time");
        }

        long minutes = Duration.between(start, end).toMinutes();
        if (minutes < 15) {
            throw new BadRequestException("Reservation duration must be at least 15 minutes");
        }
    }

    private BigDecimal calculatePrice(BigDecimal pricePerHour, LocalDateTime start, LocalDateTime end) {
        long minutes = Duration.between(start, end).toMinutes();
        BigDecimal hours = BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 4, RoundingMode.HALF_UP);
        return pricePerHour.multiply(hours).setScale(2, RoundingMode.HALF_UP);
    }

    public ReservationResponse mapToResponse(Reservation reservation) {
        return ReservationResponse.builder()
                .id(reservation.getId())
                .resource(resourceService.mapToSummary(reservation.getResource()))
                .user(authService.mapToUserDto(reservation.getUser()))
                .startTime(reservation.getStartTime())
                .endTime(reservation.getEndTime())
                .status(reservation.getStatus())
                .totalPrice(reservation.getTotalPrice())
                .notes(reservation.getNotes())
                .createdAt(reservation.getCreatedAt())
                .updatedAt(reservation.getUpdatedAt())
                .build();
    }
}

