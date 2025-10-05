package fr.guerin.products.api.dto;


import com.fasterxml.jackson.annotation.JsonInclude;
import fr.guerin.products.api.domain.InventoryStatus;
import lombok.With;

import java.math.BigDecimal;
import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProductDto(
        Long id,
        String code,
        String name,
        String description,
        String image,
        String category,
        BigDecimal price,
        String internalReference,
        long shellId,
        @With
        InventoryStatus inventoryStatus,
        double rating,
        Instant createdAt,
        Instant updatedAt
) {}

