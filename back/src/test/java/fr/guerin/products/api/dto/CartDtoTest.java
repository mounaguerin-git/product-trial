package fr.guerin.products.api.dto;

import fr.guerin.products.api.common.TestDataFactory;
import fr.guerin.products.api.domain.InventoryStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CartDtoTest {

    @Test
    void testCartDtoFactory() {
        CartItemDto cartItem = TestDataFactory.createCartItemDto(
                1L, "iPhone 15", new BigDecimal("1299.99"), 1);

        CartDto cart = TestDataFactory.createCartDto(
                100L, "client_A", List.of(cartItem), new BigDecimal("1299.99"));

        assertEquals(100L, cart.id());
        assertEquals("client_A", cart.clientId());
        assertEquals(1, cart.items().size());
        assertEquals("iPhone 15", cart.items().getFirst().productName());
        assertEquals(1299.99, cart.total());
    }

    @Test
    void testCartDtoFactoryCompatibility() {
        ProductDto product = TestDataFactory.createProductDto(
                1L, "P001", "iPhone 15", new BigDecimal("1299.99"), InventoryStatus.INSTOCK);

        CartDto cart = TestDataFactory.createCartDto(100L, "client_A", Set.of(product));

        assertEquals(100L, cart.id());
        assertEquals("client_A", cart.clientId());
        assertEquals(1, cart.items().size());
    }

    @Test
    void testCartWithTwoProducts() {
        CartDto cart = TestDataFactory.createCartDtoWithTwoProducts(200L, "client_B");

        assertEquals(2, cart.items().size());
        assertTrue(cart.items().stream().anyMatch(item -> item.productName().equals("iPhone 15")));
        assertTrue(cart.items().stream().anyMatch(item -> item.productName().equals("PS5")));

        // Vérifier le total
        assertEquals(1848.99, cart.total());
    }

    @Test
    void testCartItemDto() {
        CartItemDto item = TestDataFactory.createCartItemDto(
                3L, "MacBook Pro", new BigDecimal("2499.99"), 2);

        assertEquals(3L, item.productId());
        assertEquals("MacBook Pro", item.productName());
        assertEquals(new BigDecimal("2499.99"), item.price());
        assertEquals(2, item.quantity());
    }
}