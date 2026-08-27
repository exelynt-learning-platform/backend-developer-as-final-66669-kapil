package com.multigenesys.booking.controller;

import com.multigenesys.booking.dto.common.ApiResponse;
import com.multigenesys.booking.dto.common.PagedResponse;
import com.multigenesys.booking.dto.resource.ResourceRequest;
import com.multigenesys.booking.dto.resource.ResourceResponse;
import com.multigenesys.booking.entity.ResourceType;
import com.multigenesys.booking.service.ResourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/resources")
@Tag(name = "Resources", description = "Resource management endpoints (Rooms, Vehicles, Equipment, etc.)")
@SecurityRequirement(name = "Bearer Authentication")
public class ResourceController {

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @GetMapping
    @Operation(summary = "List Resources", description = "Retrieves a paginated list of resources with optional search and filters. Accessible by USER and ADMIN.")
    public ResponseEntity<ApiResponse<PagedResponse<ResourceResponse>>> getAllResources(
            @Parameter(description = "Keyword search in name or description")
            @RequestParam(required = false) String search,
            @Parameter(description = "Filter by resource type (ROOM, VEHICLE, EQUIPMENT, FACILITY, OTHER)")
            @RequestParam(required = false) ResourceType type,
            @Parameter(description = "Filter by minimum price per hour")
            @RequestParam(required = false) BigDecimal minPrice,
            @Parameter(description = "Filter by maximum price per hour")
            @RequestParam(required = false) BigDecimal maxPrice,
            @Parameter(description = "Filter by availability status")
            @RequestParam(required = false) Boolean isAvailable,
            @Parameter(description = "Zero-based page index")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Number of items per page")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort property and direction (e.g. name,asc or pricePerHour,desc)")
            @RequestParam(defaultValue = "id,asc") String sort) {

        Sort sortObj = parseSortParameter(sort);
        Pageable pageable = PageRequest.of(page, size, sortObj);

        PagedResponse<ResourceResponse> response = resourceService.getAllResources(
                search, type, minPrice, maxPrice, isAvailable, pageable
        );
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Resource by ID", description = "Retrieves resource details by ID. Accessible by USER and ADMIN.")
    public ResponseEntity<ApiResponse<ResourceResponse>> getResourceById(@PathVariable Long id) {
        ResourceResponse response = resourceService.getResourceById(id);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create Resource", description = "Creates a new bookable resource. ADMIN only.")
    public ResponseEntity<ApiResponse<ResourceResponse>> createResource(
            @Valid @RequestBody ResourceRequest request) {
        ResourceResponse response = resourceService.createResource(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Resource created successfully", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update Resource", description = "Updates an existing resource. ADMIN only.")
    public ResponseEntity<ApiResponse<ResourceResponse>> updateResource(
            @PathVariable Long id,
            @Valid @RequestBody ResourceRequest request) {
        ResourceResponse response = resourceService.updateResource(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Resource updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete Resource", description = "Deletes a resource. ADMIN only.")
    public ResponseEntity<ApiResponse<Void>> deleteResource(@PathVariable Long id) {
        resourceService.deleteResource(id);
        return ResponseEntity.ok(ApiResponse.ok("Resource deleted successfully", null));
    }

    private Sort parseSortParameter(String sortParam) {
        if (sortParam == null || sortParam.isBlank()) {
            return Sort.by(Sort.Direction.ASC, "id");
        }
        String[] parts = sortParam.split(",");
        String property = parts[0].trim();
        Sort.Direction direction = (parts.length > 1 && "desc".equalsIgnoreCase(parts[1].trim()))
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        return Sort.by(direction, property);
    }
}

