package com.meli.item_details.api.dto;

/**
 * DTO representing the result of a product detail request.
 *
 * @param body        The product detail information.
 * @param eTag        The ETag for caching purposes.
 * @param notModified Indicates if the resource has not been modified.
 */
public record DetailResultDTO(
        ProductDetailDTO body,
        String eTag,
        boolean notModified
) {
}
