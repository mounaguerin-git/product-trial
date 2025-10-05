package fr.guerin.products.api.service.impl;

import fr.guerin.products.api.common.TestDataFactory;
import fr.guerin.products.api.domain.CartEntity;
import fr.guerin.products.api.domain.CartItemEntity;
import fr.guerin.products.api.domain.InventoryStatus;
import fr.guerin.products.api.domain.ProductEntity;
import fr.guerin.products.api.dto.CartDto;
import fr.guerin.products.api.dto.CartItemDto;
import fr.guerin.products.api.mapper.CartMapper;
import fr.guerin.products.api.repository.CartsRepository;
import fr.guerin.products.api.repository.ProductsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartsServiceImplTest {

    @Mock
    CartsRepository cartsRepository;
    @Mock
    ProductsRepository productsRepository;
    @Mock
    CartMapper cartMapper;
    @InjectMocks
    CartsServiceImpl cartsService;

    @Test
    void get_returnsCartDto_whenCartExists() {
        CartEntity cart = new CartEntity();
        cart.setId(10L);
        cart.setClientId("client_A");
        cart.setItems(createCartItemsForCart(cart));

        CartDto expected = createCartDtoWithItems(10L, "client_A");

        when(cartsRepository.findByClientId("client_A")).thenReturn(Optional.of(cart));
        when(cartMapper.toDto(cart)).thenReturn(expected);

        CartDto result = cartsService.get("client_A");

        assertNotNull(result);
        assertEquals("client_A", result.clientId());
        assertEquals(expected.items().size(), result.items().size());
        verify(cartsRepository).findByClientId("client_A");
        verify(cartMapper).toDto(cart);
        verifyNoMoreInteractions(cartsRepository, cartMapper);
        verifyNoInteractions(productsRepository);
    }

    @Test
    void get_throws_whenCartMissing() {
        when(cartsRepository.findByClientId("unknown")).thenReturn(Optional.empty());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> cartsService.get("unknown"));
        assertTrue(ex.getMessage().contains("No cart found"));
    }

    @Test
    void getOrCreate_returnsExistingCart_whenPresent() {
        CartEntity existing = new CartEntity();
        existing.setId(11L);
        existing.setClientId("client_B");
        existing.setItems(new ArrayList<>());

        CartDto dto = new CartDto(11L, "client_B", Collections.emptyList(), 0.0);

        when(cartsRepository.findByClientId("client_B")).thenReturn(Optional.of(existing));
        when(cartMapper.toDto(existing)).thenReturn(dto);

        CartDto result = cartsService.getOrCreate("client_B");

        assertEquals("client_B", result.clientId());
        verify(cartsRepository).findByClientId("client_B");
        verify(cartMapper).toDto(existing);
        verifyNoMoreInteractions(cartsRepository, cartMapper);
        verifyNoInteractions(productsRepository);
    }

    @Test
    void getOrCreate_createsCart_whenAbsent() {
        when(cartsRepository.findByClientId("client_C")).thenReturn(Optional.empty());

        CartEntity toSave = new CartEntity();
        toSave.setClientId("client_C");

        CartEntity saved = new CartEntity();
        saved.setId(12L);
        saved.setClientId("client_C");
        saved.setItems(new ArrayList<>());

        CartDto dto = new CartDto(12L, "client_C", Collections.emptyList(), 0.0);

        when(cartsRepository.save(argThat(c -> "client_C".equals(c.getClientId())))).thenReturn(saved);
        when(cartMapper.toDto(saved)).thenReturn(dto);

        CartDto result = cartsService.getOrCreate("client_C");

        assertEquals(12L, result.id());
        assertEquals("client_C", result.clientId());
        verify(cartsRepository).findByClientId("client_C");
        verify(cartsRepository).save(any(CartEntity.class));
        verify(cartMapper).toDto(saved);
        verifyNoMoreInteractions(cartsRepository, cartMapper);
        verifyNoInteractions(productsRepository);
    }

    @Test
    void addProduct_addsAndReturnsDto() {
        // GIVEN
        when(cartsRepository.findByClientId("client_D")).thenReturn(Optional.empty());

        CartEntity created = new CartEntity();
        created.setId(20L);
        created.setClientId("client_D");
        created.setItems(new ArrayList<>());

        ProductEntity prod = TestDataFactory.createProductEntity(
                1L, "P001", "iPhone 15", new BigDecimal("1299.99"), InventoryStatus.INSTOCK);
        when(productsRepository.findById(1L)).thenReturn(Optional.of(prod));

        CartEntity saved = new CartEntity();
        saved.setId(20L);
        saved.setClientId("client_D");

        CartItemEntity cartItem = new CartItemEntity();
        cartItem.setCart(saved);
        cartItem.setProduct(prod);
        cartItem.setQuantity(1);
        saved.setItems(List.of(cartItem));

        when(cartsRepository.save(any(CartEntity.class))).thenReturn(created, saved);

        CartItemDto itemDto = new CartItemDto(1L, "iPhone 15", new BigDecimal("1299.99"), 1);
        CartDto expected = new CartDto(20L, "client_D", List.of(itemDto), 1299.99);
        when(cartMapper.toDto(saved)).thenReturn(expected);

        // WHEN
        CartDto result = cartsService.addProduct("client_D", 1L, 1);

        // THEN
        assertEquals(1, result.items().size());
        assertTrue(result.items().stream().anyMatch(item -> item.productName().equals("iPhone 15")));
        verify(cartsRepository, times(2)).save(any(CartEntity.class));
        verify(productsRepository).findById(1L);
        verify(cartMapper).toDto(saved);
    }

    @Test
    void addProduct_updatesQuantity_whenProductAlreadyInCart() {
        // GIVEN
        CartEntity existingCart = new CartEntity();
        existingCart.setId(21L);
        existingCart.setClientId("client_D2");
        existingCart.setItems(new ArrayList<>());

        ProductEntity prod = TestDataFactory.createProductEntity(
                1L, "P001", "iPhone 15", new BigDecimal("1299.99"), InventoryStatus.INSTOCK);

        CartItemEntity existingItem = new CartItemEntity();
        existingItem.setCart(existingCart);
        existingItem.setProduct(prod);
        existingItem.setQuantity(1); // Quantité initiale

        existingCart.getItems().add(existingItem);

        when(cartsRepository.findByClientId("client_D2")).thenReturn(Optional.of(existingCart));
        when(productsRepository.findById(1L)).thenReturn(Optional.of(prod));

        CartEntity updatedCart = new CartEntity();
        updatedCart.setId(21L);
        updatedCart.setClientId("client_D2");

        CartItemEntity updatedItem = new CartItemEntity();
        updatedItem.setCart(updatedCart);
        updatedItem.setProduct(prod);
        updatedItem.setQuantity(3);

        updatedCart.setItems(List.of(updatedItem));

        when(cartsRepository.save(any(CartEntity.class))).thenReturn(updatedCart);

        CartItemDto itemDto = new CartItemDto(1L, "iPhone 15", new BigDecimal("1299.99"), 3);
        CartDto expected = new CartDto(21L, "client_D2", List.of(itemDto), 3899.97);
        when(cartMapper.toDto(updatedCart)).thenReturn(expected);

        // WHEN
        CartDto result = cartsService.addProduct("client_D2", 1L, 2);

        // THEN
        assertEquals(1, result.items().size());
        assertEquals(3, result.items().getFirst().quantity());
        verify(cartsRepository).save(any(CartEntity.class));
        verify(productsRepository).findById(1L);
        verify(cartMapper).toDto(updatedCart);
    }

    @Test
    void addProduct_throws_whenProductMissing() {
        CartEntity cartEntity = new CartEntity();
        cartEntity.setItems(new ArrayList<>());

        when(cartsRepository.findByClientId("client_E")).thenReturn(Optional.of(cartEntity));
        when(productsRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> cartsService.addProduct("client_E", 99L, 1));
        assertTrue(ex.getMessage().contains("Product not found"));
    }

    @Test
    void removeProduct_removesItem() {
        // GIVEN
        ProductEntity p1 = TestDataFactory.createProductEntity(1L, "P001", "iPhone 15",
                new BigDecimal("1299.99"), InventoryStatus.INSTOCK);
        ProductEntity p2 = TestDataFactory.createProductEntity(2L, "P002", "PS5",
                new BigDecimal("549.00"), InventoryStatus.OUTOFSTOCK);

        CartEntity cart = new CartEntity();
        cart.setId(30L);
        cart.setClientId("client_F");
        cart.setItems(new ArrayList<>());

        CartItemEntity item1 = new CartItemEntity();
        item1.setCart(cart);
        item1.setProduct(p1);
        item1.setQuantity(1);

        CartItemEntity item2 = new CartItemEntity();
        item2.setCart(cart);
        item2.setProduct(p2);
        item2.setQuantity(2);

        cart.getItems().add(item1);
        cart.getItems().add(item2);

        // WHEN
        when(cartsRepository.findByClientId("client_F")).thenReturn(Optional.of(cart));
        when(productsRepository.findById(2L)).thenReturn(Optional.of(p2));

        CartEntity saved = new CartEntity();
        saved.setId(30L);
        saved.setClientId("client_F");
        saved.setItems(new ArrayList<>());

        CartItemEntity remainingItem = new CartItemEntity();
        remainingItem.setCart(saved);
        remainingItem.setProduct(p1);
        remainingItem.setQuantity(1);

        saved.getItems().add(remainingItem);

        when(cartsRepository.save(any(CartEntity.class))).thenReturn(saved);

        CartItemDto itemDto = new CartItemDto(1L, "iPhone 15", new BigDecimal("1299.99"), 1);
        CartDto expected = new CartDto(30L, "client_F", List.of(itemDto), 1299.99);
        when(cartMapper.toDto(saved)).thenReturn(expected);

        // THEN
        CartDto result = cartsService.removeProduct("client_F", 2L);

        assertEquals(1, result.items().size());
        assertTrue(result.items().stream().anyMatch(item -> item.productName().equals("iPhone 15")));
        verify(cartsRepository).save(any(CartEntity.class));
    }

    @Test
    void removeProduct_throws_whenCartMissing() {
        when(cartsRepository.findByClientId("missing")).thenReturn(Optional.empty());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> cartsService.removeProduct("missing", 1L));
        assertTrue(ex.getMessage().contains("Cart not found"));
    }

    @Test
    void removeProduct_throws_whenProductNotInCart() {
        CartEntity cart = new CartEntity();
        cart.setId(31L);
        cart.setClientId("client_F2");
        cart.setItems(new ArrayList<>());

        when(cartsRepository.findByClientId("client_F2")).thenReturn(Optional.of(cart));
        when(productsRepository.findById(3L)).thenReturn(Optional.of(new ProductEntity()));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> cartsService.removeProduct("client_F2", 3L));
        assertTrue(ex.getMessage().contains("not present in cart"));
    }

    @Test
    void clear_emptiesCartAndReturnsDto() {
        // GIVEN
        ProductEntity p = TestDataFactory.createProductEntity(1L, "P001", "iPhone 15",
                new BigDecimal("1299.99"), InventoryStatus.INSTOCK);

        CartEntity cart = new CartEntity();
        cart.setId(40L);
        cart.setClientId("client_G");
        cart.setItems(new ArrayList<>());

        CartItemEntity item = new CartItemEntity();
        item.setCart(cart);
        item.setProduct(p);
        item.setQuantity(1);

        cart.getItems().add(item);

        when(cartsRepository.findByClientId("client_G")).thenReturn(Optional.of(cart));

        CartEntity cleared = new CartEntity();
        cleared.setId(40L);
        cleared.setClientId("client_G");
        cleared.setItems(new ArrayList<>());

        when(cartsRepository.save(any(CartEntity.class))).thenReturn(cleared);

        CartDto expected = new CartDto(40L, "client_G", Collections.emptyList(), 0.0);
        when(cartMapper.toDto(cleared)).thenReturn(expected);

        // WHEN
        CartDto result = cartsService.clear("client_G");

        // THEN
        assertNotNull(result);
        assertEquals(0, result.items().size());
        verify(cartsRepository).findByClientId("client_G");
        verify(cartsRepository).save(any(CartEntity.class));
        verify(cartMapper).toDto(cleared);
        verifyNoInteractions(productsRepository);
    }

    @Test
    void clear_throws_whenCartMissing() {
        when(cartsRepository.findByClientId("ghost")).thenReturn(Optional.empty());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> cartsService.clear("ghost"));
        assertTrue(ex.getMessage().contains("Cart not found"));
    }

    private List<CartItemEntity> createCartItemsForCart(CartEntity cart) {
        List<CartItemEntity> items = new ArrayList<>();

        ProductEntity p1 = TestDataFactory.createProductEntity(1L, "P001", "iPhone 15",
                new BigDecimal("1299.99"), InventoryStatus.INSTOCK);
        ProductEntity p2 = TestDataFactory.createProductEntity(2L, "P002", "PS5",
                new BigDecimal("549.00"), InventoryStatus.OUTOFSTOCK);

        CartItemEntity item1 = new CartItemEntity();
        item1.setCart(cart);
        item1.setProduct(p1);
        item1.setQuantity(1);

        CartItemEntity item2 = new CartItemEntity();
        item2.setCart(cart);
        item2.setProduct(p2);
        item2.setQuantity(2);

        items.add(item1);
        items.add(item2);

        return items;
    }

    private CartDto createCartDtoWithItems(Long id, String clientId) {
        List<CartItemDto> items = new ArrayList<>();
        items.add(new CartItemDto(1L, "iPhone 15", new BigDecimal("1299.99"), 1));
        items.add(new CartItemDto(2L, "PS5", new BigDecimal("549.00"), 2));

        return new CartDto(id, clientId, items, 2397.99);
    }
}