package com.meli.item_details.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO for creating a review.
 */
public record CreateReviewRequest(
        @NotBlank String author,
        @Min(1) @Max(5) int rating,
        @NotBlank String comment) { }
