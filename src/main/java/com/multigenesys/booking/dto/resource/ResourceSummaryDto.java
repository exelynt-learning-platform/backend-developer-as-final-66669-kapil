package com.multigenesys.booking.dto.resource;

import com.multigenesys.booking.entity.ResourceType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Compact resource summary for nested responses")
public class ResourceSummaryDto {
    private Long id;
    private String name;
    private ResourceType type;
    private BigDecimal pricePerHour;
    private Integer capacity;

    public ResourceSummaryDto() {
    }

    public ResourceSummaryDto(Long id, String name, ResourceType type, BigDecimal pricePerHour, Integer capacity) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.pricePerHour = pricePerHour;
        this.capacity = capacity;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String name;
        private ResourceType type;
        private BigDecimal pricePerHour;
        private Integer capacity;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder type(ResourceType type) { this.type = type; return this; }
        public Builder pricePerHour(BigDecimal pricePerHour) { this.pricePerHour = pricePerHour; return this; }
        public Builder capacity(Integer capacity) { this.capacity = capacity; return this; }

        public ResourceSummaryDto build() {
            return new ResourceSummaryDto(id, name, type, pricePerHour, capacity);
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public ResourceType getType() { return type; }
    public void setType(ResourceType type) { this.type = type; }

    public BigDecimal getPricePerHour() { return pricePerHour; }
    public void setPricePerHour(BigDecimal pricePerHour) { this.pricePerHour = pricePerHour; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
}

