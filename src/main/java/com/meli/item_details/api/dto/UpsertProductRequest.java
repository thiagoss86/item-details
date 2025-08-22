package com.meli.item_details.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.List;

/**
 * Represents a request to upsert a product.
 * This DTO is used for creating or updating product details in the system.
 */
public record UpsertProductRequest(
        @NotBlank String sku,
        @NotBlank String title,
        @NotNull BigDecimal price,
        @NotBlank String currency,
        @PositiveOrZero Integer availableQuantity,
        @PositiveOrZero Integer soldQuantity,
        String description,
        SellerDTO seller,
        CategoryDTO category,
        List<PictureDTO> pictures,
        List<AttributeDTO> attributes,
        List<ShippingOptionDTO> shippingOptions) { }
