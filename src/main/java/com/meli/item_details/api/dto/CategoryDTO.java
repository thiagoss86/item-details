package com.meli.item_details.api.dto;

/**
 * Data Transfer Object for Category.
 * This class is used to transfer category data between layers.
 */
public record CategoryDTO(
        Long id,
        String code,
        String name) { }
