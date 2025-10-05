package fr.guerin.products.api.repository;

import fr.guerin.products.api.domain.ProductEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductsRepository extends JpaRepository<ProductEntity, Long> {

    Page<ProductEntity> findAllByOrderByIdDesc(Pageable pageable);

}
