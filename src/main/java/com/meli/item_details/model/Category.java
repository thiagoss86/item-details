package com.meli.item_details.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * Represents a category in the item details service.
 * Contains fields for id, code, and name of the category.
 */
@Data
@AllArgsConstructor
@Builder
public class Category {
    private Long id;
    private String code;
    private String name;
}
