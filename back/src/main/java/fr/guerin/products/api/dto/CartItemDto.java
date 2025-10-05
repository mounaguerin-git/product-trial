package fr.guerin.products.api.dto;

import java.math.BigDecimal;

public record CartItemDto(
        Long productId,
        String productName,
        BigDecimal price,
        Integer quantity) {}

