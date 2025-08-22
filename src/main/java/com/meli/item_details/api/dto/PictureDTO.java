package com.meli.item_details.api.dto;

/**
 * Data Transfer Object for Picture.
 * Represents a picture with its ID, URL, size, and order.
 */
public record PictureDTO(
        Long id,
        String url,
        String size,
        Integer order) { }
