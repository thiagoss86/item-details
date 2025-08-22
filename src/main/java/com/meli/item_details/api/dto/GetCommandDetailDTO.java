package com.meli.item_details.api.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.Set;

/**
 * DTO representing the command to get product details.
 *
 * @param sku         The SKU of the product to retrieve details for.
 * @param embed       A set of related resources to embed in the response.
 * @param ifNoneMatch The ETag value for conditional requests.
 */
public record GetCommandDetailDTO(
        @NotBlank String sku,
        Set<String> embed,
        String ifNoneMatch
) {

    public GetCommandDetailDTO(String sku, Set<String> embed, String ifNoneMatch) {
        this.sku = sku;
        this.embed = (embed != null) ? embed : Set.of();
        this.ifNoneMatch = ifNoneMatch;
    }
}
