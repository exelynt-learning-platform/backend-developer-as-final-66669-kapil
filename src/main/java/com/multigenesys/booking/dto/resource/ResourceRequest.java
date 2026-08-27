package com.multigenesys.booking.dto.resource;

import com.multigenesys.booking.entity.ResourceType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Schema(description = "Request payload to create or update a resource")
public class ResourceRequest {

    @NotBlank(message = "Resource name is required")
    @Schema(description = "Resource name", example = "Executive Conference Room A")
    private String name;

    @Schema(description = "Resource description", example = "Equipped with 4K projector, video conferencing and seating for 12.")
    private String description;

    @NotNull(message = "Resource type is required")
    @Schema(description = "Type of the resource", example = "ROOM")
    private ResourceType type;

    @NotNull(message = "Price per hour is required")
    @DecimalMin(value = "0.01", message = "Price per hour must be greater than 0")
    @Schema(description = "Hourly rental price as a decimal value", example = "75.50")
    private BigDecimal pricePerHour;

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    @Schema(description = "Maximum capacity / seating / units", example = "12")
    private Integer capacity;

    @Schema(description = "Availability status", example = "true")
    private Boolean isAvailable = true;

    public ResourceRequest() {
    }

    public ResourceRequest(String name, String description, ResourceType type, BigDecimal pricePerHour, Integer capacity, Boolean isAvailable) {
        this.name = name;
        this.description = description;
        this.type = type;
        this.pricePerHour = pricePerHour;
        this.capacity = capacity;
        this.isAvailable = isAvailable != null ? isAvailable : true;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String name;
        private String description;
        private ResourceType type;
        private BigDecimal pricePerHour;
        private Integer capacity;
        private Boolean isAvailable = true;

        public Builder name(String name) { this.name = name; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder type(ResourceType type) { this.type = type; return this; }
        public Builder pricePerHour(BigDecimal pricePerHour) { this.pricePerHour = pricePerHour; return this; }
        public Builder capacity(Integer capacity) { this.capacity = capacity; return this; }
        public Builder isAvailable(Boolean isAvailable) { this.isAvailable = isAvailable; return this; }

        public ResourceRequest build() {
            return new ResourceRequest(name, description, type, pricePerHour, capacity, isAvailable);
        }
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public ResourceType getType() { return type; }
    public void setType(ResourceType type) { this.type = type; }

    public BigDecimal getPricePerHour() { return pricePerHour; }
    public void setPricePerHour(BigDecimal pricePerHour) { this.pricePerHour = pricePerHour; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public Boolean getIsAvailable() { return isAvailable; }
    public void setIsAvailable(Boolean isAvailable) { this.isAvailable = isAvailable; }
}

