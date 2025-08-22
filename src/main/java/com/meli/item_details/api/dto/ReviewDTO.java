package com.meli.item_details.api.dto;

import java.time.OffsetDateTime;

/**
 * Data Transfer Object for Review.
 * This class is used to transfer review data between layers.
 */
public record ReviewDTO(
        Long id,
        String author,
        Integer rating,
        String comment,
        OffsetDateTime createdAt) { }
