package fr.guerin.products.api.dto;

import java.util.List;

public record CartDto(
        Long id,
        String clientId,
        List<CartItemDto> items,
        Double total) {}


