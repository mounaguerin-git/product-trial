package fr.guerin.products.api.dto;

import fr.guerin.products.api.common.TestDataFactory;
import fr.guerin.products.api.domain.InventoryStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProductDtoTest {

    @Test
    void testProductDtoCreationAndGetters() {
        ProductDto product = TestDataFactory.createProductDto(
                1L, "P001", "iPhone 15", new BigDecimal("1299.99"), InventoryStatus.INSTOCK);

        assertEquals(1L, product.id());
        assertEquals("P001", product.code());
        assertEquals("iPhone 15", product.name());
        assertEquals(new BigDecimal("1299.99"), product.price());
        assertEquals(InventoryStatus.INSTOCK, product.inventoryStatus());
    }

    @Test
    void testEqualsAndHashCode_sameValues() {
        ProductDto p1 = TestDataFactory.createProductDto(
                1L, "P001", "iPhone 15", new BigDecimal("1299.99"), InventoryStatus.INSTOCK);

        ProductDto p2 = TestDataFactory.createProductDto(
                1L, "P001", "iPhone 15", new BigDecimal("1299.99"), InventoryStatus.INSTOCK);

        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
    }

    @Test
    void testEqualsAndHashCode_differentValues() {
        ProductDto p1 = TestDataFactory.createProductDto(
                1L, "P001", "iPhone 15", new BigDecimal("1299.99"), InventoryStatus.INSTOCK);

        ProductDto p2 = TestDataFactory.createProductDto(
                2L, "P002", "PS5", new BigDecimal("549.00"), InventoryStatus.OUTOFSTOCK);

        assertNotEquals(p1, p2);
    }

    @Test
    void testToStringContainsFields() {
        ProductDto product = TestDataFactory.createProductDto(
                1L, "P001", "iPhone 15", new BigDecimal("1299.99"), InventoryStatus.INSTOCK);

        String str = product.toString();
        assertTrue(str.contains("iPhone 15"));
        assertTrue(str.contains("P001"));
        assertTrue(str.contains("1299.99"));
    }

}