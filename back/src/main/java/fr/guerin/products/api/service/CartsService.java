package fr.guerin.products.api.service;

import fr.guerin.products.api.dto.CartDto;

public interface CartsService {

    CartDto get(String clientId);

    CartDto getOrCreate(String clientId);

    CartDto addProduct(String clientId, Long productId, Integer quantity);

    CartDto removeProduct(String clientId, Long productId);

    CartDto clear(String clientId);

    CartDto setQuantity(String clientId, Long productId, int quantity);
}
