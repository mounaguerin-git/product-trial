package fr.guerin.products.api.controller;

import fr.guerin.products.api.dto.ProductDto;
import fr.guerin.products.api.security.AdminOnly;
import fr.guerin.products.api.service.ProductsService;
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
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Product management endpoints")
public class ProductController {

    private final ProductsService productsService;

    @Operation(
            summary = "List products",
            description = "Returns a paginated list of products.",
            parameters = {
                    @Parameter(name = "page", description = "Page index (0-based)"),
                    @Parameter(name = "size", description = "Page size"),
                    @Parameter(name = "sort", description = "Sorting criteria in the format: property,(asc|desc). " +
                            "Multiple sort parameters are supported.")
            }
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of products returned",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProductDto.class)))
    })
    @GetMapping
    public Page<ProductDto> list(
            @ParameterObject
            @PageableDefault(size = 20, sort = "updatedAt")
            Pageable pageable) {
        return productsService.list(pageable);
    }

    @Operation(
            summary = "Create or update a product",
            description = "Creates a new product when the payload has no id; updates an existing product otherwise.",
            security = @SecurityRequirement(name = "bearer-jwt")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Product created",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProductDto.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "id": 1001,
                                      "code": "NVK-001",
                                      "name": "Black Watch",
                                      "description": "Stainless steel, water resistant",
                                      "image": "black-watch.jpg",
                                      "category": "Accessories",
                                      "price": 72.00,
                                      "internalReference": "REF-123-456",
                                      "shellId": 15,
                                      "inventoryStatus": "INSTOCK",
                                      "rating": 4.0,
                                      "createdAt": "2025-10-04T10:15:30Z",
                                      "updatedAt": "2025-10-04T10:15:30Z"
                                    }
                                    """))),
            @ApiResponse(responseCode = "200", description = "Product updated",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProductDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized (no/invalid token)", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (not admin)", content = @Content)
    })
    @PostMapping
    @AdminOnly
    public ResponseEntity<ProductDto> createOrSaveProduct(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Product payload",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ProductDto.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "code": "NVK-001",
                                      "name": "Black Watch",
                                      "description": "Stainless steel, water resistant",
                                      "image": "black-watch.jpg",
                                      "category": "Accessories",
                                      "price": 72.00,
                                      "internalReference": "REF-123-456",
                                      "shellId": 15,
                                      "inventoryStatus": "INSTOCK",
                                      "rating": 4.0
                                    }
                                    """)))
            @RequestBody ProductDto productDto) {

        boolean isNew = (productDto.id() == null);
        ProductDto savedProduct = productsService.createOrUpdate(productDto);

        return ResponseEntity
                .status(isNew ? HttpStatus.CREATED : HttpStatus.OK)
                .body(savedProduct);
    }

    @Operation(
            summary = "Delete a product",
            description = "Deletes a product by its identifier.",
            security = @SecurityRequirement(name = "bearer-jwt")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Product deleted", content = @Content),
            @ApiResponse(responseCode = "404", description = "Product not found", content = @Content),
            @ApiResponse(responseCode = "401", description = "Unauthorized (no/invalid token)", content = @Content),
            @ApiResponse(responseCode = "403", description = "Forbidden (not admin)", content = @Content)
    })
    @DeleteMapping("/{id}")
    @AdminOnly
    public ResponseEntity<Void> deleteProduct(
            @Parameter(description = "Product identifier", example = "1000")
            @PathVariable Long id) {
        if (!productsService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        productsService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
