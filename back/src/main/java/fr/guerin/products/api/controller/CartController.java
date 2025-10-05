package fr.guerin.products.api.controller;

import fr.guerin.products.api.dto.CartDto;
import fr.guerin.products.api.service.CartsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/carts")
@RequiredArgsConstructor
@Tag(name = "Carts", description = "Endpoints to manage shopping carts")
public class CartController {

    private final CartsService cartsService;

    @Operation(
            summary = "Get (or create) a cart by client id",
            description = "Returns the cart for the given client id. If no cart exists, a new empty cart is created and returned.",
            security = @SecurityRequirement(name = "bearer-jwt")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cart returned",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CartDto.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "clientId": "c-12345",
                                      "items": [
                                        { "productId": 1000, "name": "Bamboo Watch", "price": 65.00, "quantity": 2, "total": 130.00 }
                                      ],
                                      "total": 130.00
                                    }
                                    """))),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
    })
    @GetMapping("/{clientId}")
    public ResponseEntity<CartDto> getCart(
            @Parameter(description = "Unique client identifier", example = "c-12345")
            @PathVariable String clientId) {
        return ResponseEntity.ok(cartsService.getOrCreate(clientId));
    }

    @Operation(
            summary = "Add a product to the cart",
            description = "Adds the specified product to the client's cart. If the product already exists in the cart, its quantity is incremented by the provided amount (default 1).",
            security = @SecurityRequirement(name = "bearer-jwt")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product added; updated cart returned",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CartDto.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "clientId": "c-12345",
                                      "items": [
                                        { "productId": 1000, "name": "Bamboo Watch", "price": 65.00, "quantity": 3, "total": 195.00 }
                                      ],
                                      "total": 195.00
                                    }
                                    """))),
            @ApiResponse(responseCode = "400", description = "Invalid quantity or parameters", content = @Content),
            @ApiResponse(responseCode = "404", description = "Product not found", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
    })
    @PostMapping("/{clientId}/products/{productId}")
    public ResponseEntity<CartDto> addProductToCart(
            @Parameter(description = "Unique client identifier", example = "c-12345")
            @PathVariable String clientId,
            @Parameter(description = "Product identifier", example = "1000")
            @PathVariable Long productId,
            @Parameter(description = "Quantity to add (defaults to 1). Must be >= 1.", example = "2")
            @RequestParam(defaultValue = "1") Integer quantity
    ) {
        return ResponseEntity.ok(cartsService.addProduct(clientId, productId, quantity));
    }

    @Operation(
            summary = "Remove a product from the cart",
            description = "Removes the specified product from the client's cart.",
            security = @SecurityRequirement(name = "bearer-jwt")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product removed; updated cart returned",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CartDto.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "clientId": "c-12345",
                                      "items": [],
                                      "total": 0.00
                                    }
                                    """))),
            @ApiResponse(responseCode = "404", description = "Product not found in cart or cart not found", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
    })
    @DeleteMapping("/{clientId}/products/{productId}")
    public ResponseEntity<CartDto> removeProductFromCart(
            @Parameter(description = "Unique client identifier", example = "c-12345")
            @PathVariable String clientId,
            @Parameter(description = "Product identifier", example = "1000")
            @PathVariable Long productId
    ) {
        return ResponseEntity.ok(cartsService.removeProduct(clientId, productId));
    }

    @Operation(
            summary = "Clear a cart",
            description = "Removes all products from the client's cart.",
            security = @SecurityRequirement(name = "bearer-jwt")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Cart cleared", content = @Content),
            @ApiResponse(responseCode = "404", description = "Cart not found", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
    })
    @DeleteMapping("/{clientId}/clear")
    public ResponseEntity<Void> clearCart(
            @Parameter(description = "Unique client identifier", example = "c-12345")
            @PathVariable String clientId) {
        cartsService.clear(clientId);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Set the quantity of a product in the cart",
            description = "Sets the exact quantity for the specified product. Use 0 to remove the product from the cart.",
            security = @SecurityRequirement(name = "bearer-jwt")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Quantity updated; updated cart returned",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CartDto.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "clientId": "c-12345",
                                      "items": [
                                        { "productId": 1000, "name": "Bamboo Watch", "price": 65.00, "quantity": 5, "total": 325.00 }
                                      ],
                                      "total": 325.00
                                    }
                                    """))),
            @ApiResponse(responseCode = "400", description = "Invalid quantity (must be >= 0)", content = @Content),
            @ApiResponse(responseCode = "404", description = "Product or cart not found", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
    })
    @PutMapping("/{clientId}/products/{productId}/quantity/{quantity}")
    public ResponseEntity<CartDto> updateProductQuantity(
            @Parameter(description = "Unique client identifier", example = "c-12345")
            @PathVariable String clientId,
            @Parameter(description = "Product identifier", example = "1000")
            @PathVariable Long productId,
            @Parameter(description = "Target quantity (0 to remove)", example = "3")
            @PathVariable Integer quantity
    ) {
        if (quantity == null || quantity < 0) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(cartsService.setQuantity(clientId, productId, quantity));
    }
}
