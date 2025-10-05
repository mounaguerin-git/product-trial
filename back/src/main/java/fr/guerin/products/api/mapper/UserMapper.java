package fr.guerin.products.api.mapper;

import fr.guerin.products.api.domain.UserEntity;
import fr.guerin.products.api.dto.UserDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserEntity toEntity(UserDto dto);

    UserDto toDto(UserEntity entity);
}