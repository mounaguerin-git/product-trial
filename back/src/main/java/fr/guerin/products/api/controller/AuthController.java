package fr.guerin.products.api.controller;

import fr.guerin.products.api.dto.UserDto;
import fr.guerin.products.api.exception.EmailAlreadyExistsException;
import fr.guerin.products.api.exception.UsernameAlreadyExistsException;
import fr.guerin.products.api.security.dto.AuthRequestDto;
import fr.guerin.products.api.security.dto.AuthResponseDto;
import fr.guerin.products.api.service.AuthService;
import fr.guerin.products.api.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoints for user registration and authentication")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @Operation(
            summary = "Create a new user account",
            description = "Registers a new user account. Returns 201 Created on success, or 409 Conflict if the email or username already exists."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "User account successfully created",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserDto.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "id": 42,
                                      "username": "mouna",
                                      "email": "mouna.guerin@example.com",
                                      "roles": ["USER"],
                                      "createdAt": "2025-10-05T09:00:00Z"
                                    }
                                    """))
            ),
            @ApiResponse(responseCode = "409", description = "Email or username already exists", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content)
    })
    @PostMapping("/account")
    public ResponseEntity<UserDto> createAccount(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "User registration payload",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserDto.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "username": "mouna",
                                      "firstname": "Mouna",
                                      "email": "user@guerinshop.com",
                                      "password": "user"
                                    }
                                    """)))
            @RequestBody UserDto userDto) {

        try {
            UserDto createdUser = userService.createUser(userDto);
            return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
        } catch (EmailAlreadyExistsException | UsernameAlreadyExistsException e) {
            return new ResponseEntity<>(HttpStatus.CONFLICT);
        }
    }

    @Operation(
            summary = "Authenticate and obtain JWT token",
            description = "Authenticates a user using username/email and password. Returns a JWT token upon success."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Authentication successful; JWT token returned",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = AuthResponseDto.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
                                      "type": "Bearer",
                                      "username": "mouna",
                                      "roles": ["USER"]
                                    }
                                    """))
            ),
            @ApiResponse(responseCode = "401", description = "Invalid credentials", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request format", content = @Content)
    })
    @PostMapping("/token")
    public ResponseEntity<AuthResponseDto> authenticate(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "User login credentials",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = AuthRequestDto.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "email": "user@guerinshop.com",
                                      "password": "user"
                                    }
                                    """)))
            @RequestBody AuthRequestDto request) {

        return ResponseEntity.ok(authService.authenticate(request));
    }
}
