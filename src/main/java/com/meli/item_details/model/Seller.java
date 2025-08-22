package com.meli.item_details.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * Represents a seller in the item details.
 * Contains information about the seller's ID, nickname, reputation, and completed sales.
 */
@Data
@AllArgsConstructor
@Builder
public class Seller {
    private Long id;
    private String nickname;
    private Integer reputation;
    private Integer salesCompleted;
}
