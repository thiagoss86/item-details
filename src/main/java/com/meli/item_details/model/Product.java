package com.meli.item_details.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * Represents a product in the item details service.
 * Contains information such as SKU, title, description, price, currency,
 * available and sold quantities, rating average, seller, category,
 * pictures, attributes, shipping options, and reviews.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
public class Product {
    private Long id;
    private String sku;
    private String title;
    private String description;
    private BigDecimal price;
    private String currency;
    private Integer availableQuantity;
    private Integer soldQuantity;
    private Double ratingAverage;
    private Seller seller;
    private Category category;
    @Builder.Default
    private List<Picture> pictures = List.of();
    @Builder.Default
    private List<Attribute> attributes = List.of();
    @Builder.Default
    private List<ShippingOption> shippingOptions = List.of();
    @Builder.Default
    private List<Review> reviews = List.of();
}
