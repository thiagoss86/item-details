package com.meli.item_details.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * Represents a review for an item.
 */
@Data
@AllArgsConstructor
@Builder
public class Review {
    private Long id;
    private String author;
    private Integer rating;
    private String comment;
    private OffsetDateTime createdAt;
}
