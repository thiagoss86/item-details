package com.meli.item_details.api.dto;

/**
 * Data Transfer Object for Shipping Options.
 * This class represents the shipping options available for an item.
 */
public record ShippingOptionDTO(
        String type,
        String region,
        Integer estimatedDeliveryDays,
        Boolean freeShipping) { }
