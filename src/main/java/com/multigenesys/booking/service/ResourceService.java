package com.multigenesys.booking.service;

import com.multigenesys.booking.dto.common.PagedResponse;
import com.multigenesys.booking.dto.resource.ResourceRequest;
import com.multigenesys.booking.dto.resource.ResourceResponse;
import com.multigenesys.booking.dto.resource.ResourceSummaryDto;
import com.multigenesys.booking.entity.Resource;
import com.multigenesys.booking.entity.ResourceType;
import com.multigenesys.booking.exception.BadRequestException;
import com.multigenesys.booking.exception.ResourceNotFoundException;
import com.multigenesys.booking.repository.ReservationRepository;
import com.multigenesys.booking.repository.ResourceRepository;
import com.multigenesys.booking.specification.ResourceSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class ResourceService {

    private final ResourceRepository resourceRepository;
    private final ReservationRepository reservationRepository;

    public ResourceService(ResourceRepository resourceRepository, ReservationRepository reservationRepository) {
        this.resourceRepository = resourceRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public ResourceResponse createResource(ResourceRequest request) {
        if (resourceRepository.existsByNameIgnoreCase(request.getName().trim())) {
            throw new BadRequestException("A resource with name '" + request.getName() + "' already exists");
        }

        Resource resource = Resource.builder()
                .name(request.getName().trim())
                .description(request.getDescription())
                .type(request.getType())
                .pricePerHour(request.getPricePerHour())
                .capacity(request.getCapacity())
                .isAvailable(request.getIsAvailable() != null ? request.getIsAvailable() : true)
                .build();

        Resource saved = resourceRepository.save(resource);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public ResourceResponse getResourceById(Long id) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with ID: " + id));
        return mapToResponse(resource);
    }

    @Transactional(readOnly = true)
    public PagedResponse<ResourceResponse> getAllResources(
            String search,
            ResourceType type,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean isAvailable,
            Pageable pageable) {

        Specification<Resource> spec = ResourceSpecification.withFilters(
                search, type, minPrice, maxPrice, isAvailable
        );

        Page<Resource> page = resourceRepository.findAll(spec, pageable);
        return PagedResponse.fromPage(page.map(this::mapToResponse));
    }

    @Transactional
    public ResourceResponse updateResource(Long id, ResourceRequest request) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with ID: " + id));

        resourceRepository.findByNameIgnoreCase(request.getName().trim()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new BadRequestException("Another resource with name '" + request.getName() + "' already exists");
            }
        });

        resource.setName(request.getName().trim());
        resource.setDescription(request.getDescription());
        resource.setType(request.getType());
        resource.setPricePerHour(request.getPricePerHour());
        resource.setCapacity(request.getCapacity());
        if (request.getIsAvailable() != null) {
            resource.setIsAvailable(request.getIsAvailable());
        }

        Resource updated = resourceRepository.save(resource);
        return mapToResponse(updated);
    }

    @Transactional
    public void deleteResource(Long id) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with ID: " + id));

        // Check if active reservations exist
        if (!reservationRepository.findByResourceId(id).isEmpty()) {
            throw new BadRequestException("Cannot delete resource: active or past reservations exist for this resource");
        }

        resourceRepository.delete(resource);
    }

    public ResourceResponse mapToResponse(Resource resource) {
        return ResourceResponse.builder()
                .id(resource.getId())
                .name(resource.getName())
                .description(resource.getDescription())
                .type(resource.getType())
                .pricePerHour(resource.getPricePerHour())
                .capacity(resource.getCapacity())
                .isAvailable(resource.getIsAvailable())
                .createdAt(resource.getCreatedAt())
                .updatedAt(resource.getUpdatedAt())
                .build();
    }

    public ResourceSummaryDto mapToSummary(Resource resource) {
        return ResourceSummaryDto.builder()
                .id(resource.getId())
                .name(resource.getName())
                .type(resource.getType())
                .pricePerHour(resource.getPricePerHour())
                .capacity(resource.getCapacity())
                .build();
    }
}

