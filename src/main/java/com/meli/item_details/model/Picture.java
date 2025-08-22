package com.meli.item_details.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * Represents a picture associated with an item.
 * Contains fields for the picture's ID, URL, size, and order index.
 */
@Data
@AllArgsConstructor
@Builder
public class Picture {
    private Long id;
    private String url;
    private String size;
    private Integer orderIndex;
}
