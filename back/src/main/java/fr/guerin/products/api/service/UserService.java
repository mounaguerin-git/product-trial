package fr.guerin.products.api.service;

import fr.guerin.products.api.dto.UserDto;
import fr.guerin.products.api.exception.EmailAlreadyExistsException;
import fr.guerin.products.api.exception.UsernameAlreadyExistsException;

public interface UserService {
    UserDto createUser(UserDto userDto) throws EmailAlreadyExistsException, UsernameAlreadyExistsException;
}