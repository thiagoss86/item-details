package com.meli.item_details.api.controller;

import com.meli.item_details.api.dto.*;
import com.meli.item_details.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
@Validated
@Tag(name = "Items", description = "Operations related to items and reviews")
public class ItemDetailController {

    private final ProductService service;

    @Operation(summary = "Get item detail by SKU", description = "Retrieves detailed information of a product by its SKU.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProductDetailDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid SKU supplied", content = @Content)
    })
    @GetMapping("/{sku}")
    public ResponseEntity<ProductDetailDTO> getItemDetail(
            @Parameter(description = "SKU of the product", required = true) @PathVariable String sku,
            @RequestParam(name = "embed", required = false) Set<String> embed,
            @RequestHeader(value = "if-none-match", required = false) String ifNoneMatch) {
        if (StringUtils.isBlank(sku))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "sku must not be blank");

        var response = service.getDetail(sku, embed, ifNoneMatch);

        if(response.notModified())
            return ResponseEntity.status(HttpStatus.NOT_MODIFIED).eTag(response.eTag()).build();

        return ResponseEntity.ok()
                .eTag(response.eTag())
                .cacheControl(CacheControl.maxAge(service.defaultCacheTtl()).cachePublic())
                .body(response.body());
    }

    @Operation(summary = "Search items", description = "Searches items by query with pagination.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "302", description = "Items found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Page.class))),
            @ApiResponse(responseCode = "400", description = "Invalid pagination parameters supplied", content = @Content)
    })
    @GetMapping
    public ResponseEntity<Page<ProductSummaryDTO>> search(
            @Parameter(description = "Search query", example = "phone") @RequestParam(defaultValue = "") String q,
            @Parameter(description = "Page number (0-based)", example = "0") @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Page size", example = "10") @RequestParam(defaultValue = "10") @Min(1) int size) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .body(service.search(q, page, size));
    }

    @Operation(summary = "Get item reviews", description = "Retrieves reviews for a specific item by SKU.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "302", description = "Reviews found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Page.class))),
            @ApiResponse(responseCode = "400", description = "Invalid SKU or pagination parameters supplied", content = @Content)
    })
    @GetMapping("/{sku}/reviews")
    public ResponseEntity<Page<ReviewDTO>> getItemReviews(
            @Parameter(description = "SKU of the product", required = true) @PathVariable @NotBlank String sku,
            @Parameter(description = "Page number (0-based)", example = "0") @RequestParam(defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Page size", example = "10") @RequestParam(defaultValue = "10") @Min(1) int size) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .body(service.getReviews(sku, page, size));
    }

    @Operation(summary = "Create item", description = "Creates a new product item.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Item created", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProductDetailDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content)
    })
    @PostMapping
    public ResponseEntity<ProductDetailDTO> createItem(
            @Parameter(description = "Product data to create", required = true) @RequestBody @Valid UpsertProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.upsert(request));
    }

    @Operation(summary = "Update item", description = "Updates an existing product item by SKU.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Item update accepted", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProductDetailDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input or SKU", content = @Content)
    })
    @PutMapping("/{sku}")
    public ResponseEntity<ProductDetailDTO> updateItem(
            @Parameter(description = "SKU of the product", required = true) @PathVariable @NotBlank String sku,
            @Parameter(description = "Product data to update", required = true) @RequestBody @Valid UpsertProductRequest request) {
        return ResponseEntity.accepted()
                .body(service.upsert(new UpsertProductRequest(
                        sku,
                        request.title(),
                        request.price(),
                        request.currency(),
                        request.availableQuantity(),
                        request.soldQuantity(),
                        request.description(),
                        request.seller(),
                        request.category(),
                        request.pictures(),
                        request.attributes(),
                        request.shippingOptions())));
    }

    @Operation(summary = "Delete item", description = "Deletes a product item by SKU.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Item deleted", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid SKU supplied", content = @Content)
    })
    @DeleteMapping("/{sku}")
    public ResponseEntity<Void> deleteItem(
            @Parameter(description = "SKU of the product", required = true) @PathVariable @NotBlank String sku) {
        service.delete(sku);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Add review", description = "Adds a review for a product by SKU.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Review created", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ReviewDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input or SKU", content = @Content)
    })
    @PostMapping("/{sku}/reviews")
    public ResponseEntity<ReviewDTO> addReview(
            @Parameter(description = "SKU of the product", required = true) @PathVariable @NotBlank String sku,
            @Parameter(description = "Review data to add", required = true) @RequestBody @Valid CreateReviewRequest review) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.addReview(sku, review));
    }
}
