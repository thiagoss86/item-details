package com.meli.item_details.api.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO for product details.
 * Contains information about the product such as id, sku, title, description, price, currency,
 * available and sold quantities, rating average, seller information, category details,
 * pictures, attributes, and shipping options.
 */
public record ProductDetailDTO(
        Long id,
        String sku,
        String title,
        String description,
        BigDecimal price,
        String currency,
        Integer availableQuantity,
        Integer soldQuantity,
        Double ratingAverage,
        SellerDTO seller,
        CategoryDTO categoryDTO,
        List<PictureDTO> pictures,
        List<AttributeDTO> attributes,
        List<ShippingOptionDTO> shippingOptions) {
}
