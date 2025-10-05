package fr.guerin.products.api.common;

import fr.guerin.products.api.domain.InventoryStatus;
import fr.guerin.products.api.domain.ProductEntity;
import fr.guerin.products.api.dto.CartDto;
import fr.guerin.products.api.dto.CartItemDto;
import fr.guerin.products.api.dto.ProductDto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class TestDataFactory {
    public static ProductDto createProductDto(
            Long id,
            String code,
            String name,
            BigDecimal price,
            InventoryStatus status
    ) {
        return new ProductDto(
                id,
                code,
                name,
                "Description de " + name,
                name.toLowerCase() + ".png",
                "Category",
                price,
                "INT-" + code,
                id,
                status,
                4.5,
                Instant.now(),
                Instant.now()
        );
    }

    public static ProductDto dto(Long id) {
        return new ProductDto(
                id,
                "Laptop Pro",
                "A powerful laptop",
                "computers",
                id + ".png",
                "Category",
                new BigDecimal("1500.0"),
                "INT-" + id,
                1L,
                InventoryStatus.LOWSTOCK,
                4.5,
                Instant.now(),
                Instant.now()
        );
    }
    public static ProductDto dto(Long id, String name) {
        return new ProductDto(
                id,
                "Laptop Pro",
                name,
                "computers",
                id + ".png",
                "Category",
                new BigDecimal("1500.0"),
                "INT-" + id,
                1L,
                InventoryStatus.LOWSTOCK,
                4.5,
                Instant.now(),
                Instant.now()
        );
    }

    public static ProductEntity entity(Long id, String name) {
        return new ProductEntity(
                id,
                "Laptop Pro",
                name,
                "computers",
                id + ".png",
                "Category",
                new BigDecimal("1500.0"),
                "INT-" + id,
                1L,
                InventoryStatus.LOWSTOCK,
                4.5,
                Instant.now(),
                Instant.now()
        );
    }

    public static ProductEntity createProductEntity(
            Long id,
            String code,
            String name,
            BigDecimal price,
            InventoryStatus status
    ) {
        return new ProductEntity(
                id,
                code,
                name,
                "Description de " + name,
                name.toLowerCase() + ".png",
                "Category",
                price,
                "INT-" + code,
                id,
                status,
                4.5,
                Instant.now(),
                Instant.now()
        );
    }



    public static CartItemDto createCartItemDto(
            Long productId,
            String productName,
            BigDecimal price,
            Integer quantity
    ) {
        return new CartItemDto(productId, productName, price, quantity);
    }

    public static CartDto createCartDto(Long id, String clientId, List<CartItemDto> items, BigDecimal total) {
        return new CartDto(id, clientId, items, total.doubleValue());
    }

    public static CartDto createCartDto(Long id, String clientId, Set<ProductDto> products) {
        List<CartItemDto> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (ProductDto product : products) {
            CartItemDto item = createCartItemDto(product.id(), product.name(), product.price(), 1);
            items.add(item);
            total = total.add(product.price());
        }

        return createCartDto(id, clientId, items, total);
    }

    public static CartDto createCartDtoWithTwoProducts(Long cartId, String clientId) {
        CartItemDto item1 = createCartItemDto(1L, "iPhone 15", new BigDecimal("1299.99"), 1);
        CartItemDto item2 = createCartItemDto(2L, "PS5", new BigDecimal("549.00"), 1);

        BigDecimal total = new BigDecimal("1299.99").add(new BigDecimal("549.00"));
        return createCartDto(cartId, clientId, List.of(item1, item2), total);
    }

}