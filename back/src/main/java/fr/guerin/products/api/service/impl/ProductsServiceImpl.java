package fr.guerin.products.api.service.impl;

import fr.guerin.products.api.domain.InventoryStatus;
import fr.guerin.products.api.domain.ProductEntity;
import fr.guerin.products.api.dto.ProductDto;
import fr.guerin.products.api.mapper.ProductMapper;
import fr.guerin.products.api.repository.ProductsRepository;
import fr.guerin.products.api.service.ProductsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly=true)
public class ProductsServiceImpl implements ProductsService {

    private final ProductsRepository productsRepository;
    private final ProductMapper productMapper;

    @Override
    public Page<ProductDto> list(Pageable pageable) {
        return productsRepository.findAllByOrderByIdDesc(pageable).map(productMapper::toDto);
    }


    @Override
    @Transactional
    public ProductDto createOrUpdate(ProductDto productDto) {
        boolean isNew = (productDto.id() == null);
        if (isNew) {
            productDto = productDto.withInventoryStatus(InventoryStatus.INSTOCK);
        }
        ProductEntity savedEntity  = productsRepository.save(productMapper.toEntity(productDto));
        return productMapper.toDto(savedEntity);
    }

    @Override
    public boolean existsById(Long id) {
        return productsRepository.existsById(id);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        productsRepository.deleteById(id);
    }
}
