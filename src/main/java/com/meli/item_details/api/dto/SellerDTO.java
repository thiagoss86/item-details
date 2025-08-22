package com.meli.item_details.api.dto;

/**
 * Data Transfer Object for Seller information.
 * This class is used to transfer seller data between layers.
 */
public record SellerDTO(
        Long id,
        String nickname,
        Integer reputation,
        Integer salesCompleted) { }
