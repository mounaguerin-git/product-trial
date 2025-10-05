package fr.guerin.products.api.service;

import fr.guerin.products.api.security.dto.AuthRequestDto;
import fr.guerin.products.api.security.dto.AuthResponseDto;

public interface AuthService {
    AuthResponseDto authenticate(AuthRequestDto request);
}