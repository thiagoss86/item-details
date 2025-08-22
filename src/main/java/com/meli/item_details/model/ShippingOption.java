package com.meli.item_details.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * Represents a shipping option in the item details.
 * Contains information about the shipping option's ID, type, region, estimated delivery days, and whether it is free shipping.
 */
@Data
@AllArgsConstructor
@Builder
public class ShippingOption {
    private Long id;
    private String type;
    private String region;
    private Integer estimatedDeliveryDays;
    private Boolean freeShipping;
}
