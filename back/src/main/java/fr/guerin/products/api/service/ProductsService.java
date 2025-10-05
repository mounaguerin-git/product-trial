package fr.guerin.products.api.service;

import fr.guerin.products.api.dto.ProductDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductsService {

    Page<ProductDto> list(Pageable pageable);
    ProductDto createOrUpdate(ProductDto productDto);
    boolean existsById(Long id);
    void delete(Long id);
}
