package com.meli.item_details.api.dto;

import java.math.BigDecimal;

/**
 * Data Transfer Object for product summary information.
 * This class is used to transfer product summary data between layers.
 */
public record ProductSummaryDTO(
        Long id,
        String sku,
        String title,
        BigDecimal price,
        String currency,
        Integer soldQuantity,
        Double ratingAverage,
        String thunbnailUrl) {
}
