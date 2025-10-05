package fr.guerin.products.api.service.impl;

import fr.guerin.products.api.domain.UserEntity;
import fr.guerin.products.api.dto.UserDto;
import fr.guerin.products.api.exception.EmailAlreadyExistsException;
import fr.guerin.products.api.exception.UsernameAlreadyExistsException;
import fr.guerin.products.api.mapper.UserMapper;
import fr.guerin.products.api.repository.UserRepository;
import fr.guerin.products.api.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDto createUser(UserDto userDto) throws EmailAlreadyExistsException, UsernameAlreadyExistsException {
        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        if (userRepository.existsByUsername(userDto.getUsername())) {
            throw new UsernameAlreadyExistsException("Username already exists");
        }

        UserEntity userEntity = userMapper.toEntity(userDto);
        userEntity.setPassword(passwordEncoder.encode(userDto.getPassword()));

        UserEntity savedUser = userRepository.save(userEntity);
        return userMapper.toDto(savedUser);
    }
}