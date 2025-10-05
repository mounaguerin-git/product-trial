package fr.guerin.products.api.mapper;

import java.util.List;

public interface EntityMapper <D, E> {

    D toDto(final E entity);
    E toEntity(final D dto);

    List<D> toDtos(final List<E> entities);

    List<E> toEntities(final List<D> dtos);

}
