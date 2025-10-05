package fr.guerin.products.api.service.impl;

import fr.guerin.products.api.domain.InventoryStatus;
import fr.guerin.products.api.domain.ProductEntity;
import fr.guerin.products.api.dto.ProductDto;
import fr.guerin.products.api.mapper.ProductMapper;
import fr.guerin.products.api.repository.ProductsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;

import static fr.guerin.products.api.common.TestDataFactory.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductsServiceImplTest {
    @Mock
    private ProductsRepository productsRepository;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductsServiceImpl productsService;

    @Test
    void testListProducts_withOneProduct() {
        // GIVEN
        ProductEntity entity = createProductEntity(
                1L, "P001", "iPhone 15",
                new BigDecimal("1299.99"), InventoryStatus.INSTOCK);
        Page<ProductEntity> entityPage = new PageImpl<>(List.of(entity));

        when(productsRepository.findAllByOrderByIdDesc(any(PageRequest.class))).thenReturn(entityPage);

        ProductDto dto = createProductDto(
                1L, "P001", "iPhone 15",
                new BigDecimal("1299.99"), InventoryStatus.INSTOCK);
        when(productMapper.toDto(entity)).thenReturn(dto);

        // WHEN
        Page<ProductDto> result = productsService.list(PageRequest.of(0, 10));

        // THEN
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("iPhone 15", result.getContent().getFirst().name());
        assertEquals(new BigDecimal("1299.99"), result.getContent().getFirst().price());

        verify(productsRepository, times(1)).findAllByOrderByIdDesc(any(PageRequest.class));
        verify(productMapper, times(1)).toDto(entity);
    }

    @Test
    void createOrUpdate_create_withFactory() {
        // GIVEN
        ProductDto input = dto(null, "MacBook Air");

        ProductEntity entityToSave = entity(null, "MacBook Air");
        ProductEntity saved = entity(10L, "MacBook Air");
        ProductDto expected = dto(10L, "MacBook Air");

        given(productMapper.toEntity(any(ProductDto.class))).willReturn(entityToSave);
        given(productsRepository.save(any(ProductEntity.class))).willReturn(saved);
        given(productMapper.toDto(saved)).willReturn(expected);

        // WHEN
        ProductDto result = productsService.createOrUpdate(input);

        // THEN
        assertNotNull(result);
        assertEquals(10L, result.id());
        assertEquals("MacBook Air", result.name());

        ArgumentCaptor<ProductDto> dtoCaptor = ArgumentCaptor.forClass(ProductDto.class);
        verify(productMapper).toEntity(dtoCaptor.capture());
        ProductDto dtoPassedToMapper = dtoCaptor.getValue();
        assertEquals("MacBook Air", dtoPassedToMapper.name());

        verify(productsRepository).save(any(ProductEntity.class));
        verify(productMapper).toDto(saved);
        verifyNoMoreInteractions(productsRepository, productMapper);
    }


    @Test
    void createOrUpdate_update_withFactory() {
        // GIVEN
        ProductDto input = dto(42L, "MacBook Pro (M4)");

        ProductEntity entityToSave = entity(42L, "MacBook Pro (M4)");
        ProductEntity saved = entity(42L, "MacBook Pro (M4)");
        ProductDto expected = dto(42L, "MacBook Pro (M4)");

        given(productMapper.toEntity(input)).willReturn(entityToSave);
        given(productsRepository.save(entityToSave)).willReturn(saved);
        given(productMapper.toDto(saved)).willReturn(expected);

        // WHEN
        ProductDto result = productsService.createOrUpdate(input);

        // THEN
        assertEquals(42L, result.id());
        assertEquals("MacBook Pro (M4)", result.name());
        verify(productMapper).toEntity(input);
        verify(productsRepository).save(entityToSave);
        verify(productMapper).toDto(saved);
        verifyNoMoreInteractions(productsRepository, productMapper);
    }

    @Test
    void delete_ok_withFactory() {
        // GIVEN
        Long id = 1000L;

        // WHEN
        productsService.delete(id);

        // THEN
        verify(productsRepository).deleteById(id);
        verifyNoMoreInteractions(productsRepository);
    }

    @Test
    void delete_notFound_withFactory() {
        // GIVEN
        Long id = 9999L;

        // WHEN
        productsService.delete(id);

        // THEN
        verify(productsRepository).deleteById(id);
        verifyNoMoreInteractions(productsRepository);
    }

    @Test
    void existsById_true_false() {
        given(productsRepository.existsById(1L)).willReturn(true);
        given(productsRepository.existsById(2L)).willReturn(false);

        assertTrue(productsService.existsById(1L));
        assertFalse(productsService.existsById(2L));

        verify(productsRepository).existsById(1L);
        verify(productsRepository).existsById(2L);
        verifyNoMoreInteractions(productsRepository);
    }

}
