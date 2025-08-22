package com.meli.item_details.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * Represents an attribute of an item.
 */
@Data
@AllArgsConstructor
@Builder
public class Attribute {
    private Long id;
    private String name;
    private String value;
}
