package com.multigenesys.booking.specification;

import com.multigenesys.booking.entity.Reservation;
import com.multigenesys.booking.entity.ReservationStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReservationSpecification {

    public static Specification<Reservation> withFilters(
            Long userId,
            ReservationStatus status,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Long resourceId,
            LocalDateTime startAfter,
            LocalDateTime endBefore) {

        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // If userId is provided, filter by user ownership
            if (userId != null) {
                predicates.add(criteriaBuilder.equal(root.get("user").get("id"), userId));
            }

            // Filter by Status (PENDING, CONFIRMED, CANCELLED)
            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }

            // Filter by Minimum Price
            if (minPrice != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("totalPrice"), minPrice));
            }

            // Filter by Maximum Price
            if (maxPrice != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("totalPrice"), maxPrice));
            }

            // Filter by Resource ID
            if (resourceId != null) {
                predicates.add(criteriaBuilder.equal(root.get("resource").get("id"), resourceId));
            }

            // Filter by Start Time after or equal
            if (startAfter != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("startTime"), startAfter));
            }

            // Filter by End Time before or equal
            if (endBefore != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("endTime"), endBefore));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}

