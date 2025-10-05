package fr.guerin.products.api.mapper;

import fr.guerin.products.api.domain.CartEntity;
import fr.guerin.products.api.domain.CartItemEntity;
import fr.guerin.products.api.dto.CartDto;
import fr.guerin.products.api.dto.CartItemDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring")
public interface CartMapper {

    @Mapping(target = "total", expression = "java(calculateTotal(cart))")
    CartDto toDto(CartEntity cart);

    default CartItemDto mapCartItemToDto(CartItemEntity item) {
        return new CartItemDto(
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getProduct().getPrice(),
                item.getQuantity()
        );
    }

    default double calculateTotal(CartEntity cart) {
        return cart.getItems().stream()
                .mapToDouble(item -> item.getProduct().getPrice().doubleValue() * item.getQuantity())
                .sum();
    }
}
