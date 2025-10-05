package fr.guerin.products.api.repository;

import fr.guerin.products.api.domain.CartEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartsRepository extends JpaRepository<CartEntity, Long> {

    Optional<CartEntity> findByClientId(String clientId);
}
