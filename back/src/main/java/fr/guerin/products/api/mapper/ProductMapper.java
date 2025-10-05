package fr.guerin.products.api.mapper;

import fr.guerin.products.api.domain.ProductEntity;
import fr.guerin.products.api.dto.ProductDto;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductMapper extends EntityMapper<ProductDto, ProductEntity> {
}
