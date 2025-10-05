package fr.guerin.products.api.service.impl;

import fr.guerin.products.api.domain.CartEntity;
import fr.guerin.products.api.domain.CartItemEntity;
import fr.guerin.products.api.domain.ProductEntity;
import fr.guerin.products.api.dto.CartDto;
import fr.guerin.products.api.mapper.CartMapper;
import fr.guerin.products.api.repository.CartsRepository;
import fr.guerin.products.api.repository.ProductsRepository;
import fr.guerin.products.api.service.CartsService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
@Transactional
public class CartsServiceImpl implements CartsService {

    private final CartsRepository cartsRepository;
    private final ProductsRepository productsRepository;
    private final CartMapper cartMapper;

    @Override
    @Transactional(readOnly = true)
    public CartDto get(String clientId) {
        CartEntity cart = cartsRepository.findByClientId(clientId)
                .orElseThrow(() -> new IllegalArgumentException("No cart found for clientId=" + clientId));
        return cartMapper.toDto(cart);
    }

    @Override
    public CartDto getOrCreate(String clientId) {
        CartEntity cart = cartsRepository.findByClientId(clientId)
                .orElseGet(() -> {
                    CartEntity c = new CartEntity();
                    c.setClientId(clientId);
                    return cartsRepository.save(c);
                });
        return cartMapper.toDto(cart);
    }

    @Override
    public CartDto addProduct(String clientId, Long productId, Integer quantity) {
        CartEntity cart = cartsRepository.findByClientId(clientId)
                .orElseGet(() -> {
                    CartEntity c = new CartEntity();
                    c.setClientId(clientId);
                    return cartsRepository.save(c);
                });

        ProductEntity product = productsRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found for id=" + productId));

        boolean productFound = false;
        for (CartItemEntity item : cart.getItems()) {
            if (item.getProduct().getId().equals(productId)) {
                // Produit trouvé, augmenter la quantité
                item.setQuantity(item.getQuantity() + quantity);
                productFound = true;
                break;
            }
        }

        if (!productFound) {
            CartItemEntity newItem = new CartItemEntity();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(quantity);
            cart.getItems().add(newItem);
        }

        CartEntity saved = cartsRepository.save(cart);
        return cartMapper.toDto(saved);
    }

    @Override
    public CartDto removeProduct(String clientId, Long productId) {
        CartEntity cart = cartsRepository.findByClientId(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found for clientId = " + clientId));

        productsRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found for id = " + productId));

        boolean removed = cart.getItems().removeIf(item -> item.getProduct().getId().equals(productId));

        if (!removed) {
            throw new IllegalArgumentException("Product id=" + productId + " not present in cart for clientId=" + clientId);
        }

        CartEntity saved = cartsRepository.save(cart);
        return cartMapper.toDto(saved);
    }

    @Override
    public CartDto clear(String clientId) {
        CartEntity cart = cartsRepository.findByClientId(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found for clientId = " + clientId));

        cart.getItems().clear();

        CartEntity saved = cartsRepository.save(cart);
        return cartMapper.toDto(saved);
    }

    @Override
    public CartDto setQuantity(String clientId, Long productId, int quantity) {
        CartEntity cart = cartsRepository.findByClientId(clientId)
                .orElseThrow();

        ProductEntity product = productsRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Product not found"));

        if (quantity == 0) {
            cart.getItems().removeIf(ci -> ci.getProduct().getId().equals(productId));
        } else {
            CartItemEntity item = cart.getItems().stream()
                    .filter(ci -> ci.getProduct().getId().equals(productId))
                    .findFirst()
                    .orElseGet(() -> {
                        CartItemEntity ci = new CartItemEntity();
                        ci.setCart(cart);
                        ci.setProduct(product);
                        cart.getItems().add(ci);
                        return ci;
                    });
            item.setQuantity(quantity);
        }

        CartEntity saved = cartsRepository.save(cart);
        return cartMapper.toDto(saved);
    }
}
