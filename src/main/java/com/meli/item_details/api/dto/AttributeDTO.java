package com.meli.item_details.api.dto;

/**
 * Data Transfer Object for Item Attributes.
 * Represents an attribute of an item with a name and value.
 */
public record AttributeDTO(
        String name,
        String value) {}
