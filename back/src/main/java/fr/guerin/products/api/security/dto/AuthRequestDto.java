package fr.guerin.products.api.security.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
@Schema(description = "User login request")
public record AuthRequestDto(
        @Schema(description = "User email", example = "user@guerinshop.com")
        String email,
        @Schema(description = "User password", example = "user")
        String password
) {
}
