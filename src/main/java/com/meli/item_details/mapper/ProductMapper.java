package com.meli.item_details.mapper;

import com.meli.item_details.api.dto.*;
import com.meli.item_details.model.*;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

import static com.meli.item_details.utils.ApiStringUtils.mapList;

/**
 * Mapper class to convert Product and Review entities to their respective DTOs.
 * This class provides static methods to transform the data models into a format suitable for API responses.
 */
@Component
@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class ProductMapper {

    /**
     * Converts a Product entity to a ProductDetailDTO.
     *
     * @param p the Product entity to convert
     * @return a ProductDetailDTO containing product details
     */
    public static ProductDetailDTO toDetail(Product p) {
        return new ProductDetailDTO(
                p.getId(),
                p.getSku(),
                p.getTitle(),
                p.getDescription(),
                p.getPrice(),
                p.getCurrency(),
                p.getAvailableQuantity(),
                p.getSoldQuantity(),
                p.getRatingAverage(),
                toSellerDTO(p.getSeller()),
                toCategoryDTO(p.getCategory()),
                mapList(p.getPictures(), ProductMapper::toPictureDTO),
                mapList(p.getAttributes(), ProductMapper::toAttributeDTO),
                mapList(p.getShippingOptions(), ProductMapper::toShippingDTO)
        );
    }

    /**
     * Converts a Product entity to a ProductDetailDTO with optional embedded details.
     *
     * @param p      the Product entity to convert
     * @param embeds a set of strings indicating which related entities to embed
     * @return a ProductDetailDTO containing product details with specified embeddings
     */
    public static ProductDetailDTO toDetailEmbed(Product p, Set<String> embeds) {

        List<PictureDTO> pictures = embeds.contains("pictures") ?
                mapList(p.getPictures(), ProductMapper::toPictureDTO)
                : null;

        List<AttributeDTO> attributes = embeds.contains("attributes") ?
                mapList(p.getAttributes(), ProductMapper::toAttributeDTO)
                : null;

        List<ShippingOptionDTO> shippingOptions = embeds.contains("shippingOptions") ?
                mapList(p.getShippingOptions(), ProductMapper::toShippingDTO)
                : null;

        return new ProductDetailDTO(
                p.getId(),
                p.getSku(),
                p.getTitle(),
                p.getDescription(),
                p.getPrice(),
                p.getCurrency(),
                p.getAvailableQuantity(),
                p.getSoldQuantity(),
                p.getRatingAverage(),
                toSellerDTO(p.getSeller()),
                toCategoryDTO(p.getCategory()),
                pictures,
                attributes,
                shippingOptions);
    }

    /**
     * Converts a Product entity to a ProductSummaryDTO.
     *
     * @param p the Product entity to convert
     * @return a ProductSummaryDTO containing summary information about the product
     */
    public static ProductSummaryDTO toSummary(Product p) {
        String thumb = p.getPictures().stream()
                .sorted(Comparator.comparing(Picture::getOrderIndex, Comparator.nullsLast(Integer::compareTo)))
                .map(Picture::getUrl)
                .findFirst()
                .orElse(null);

        return new ProductSummaryDTO(
                p.getId(),
                p.getSku(),
                p.getTitle(),
                p.getPrice(),
                p.getCurrency(),
                p.getSoldQuantity(),
                p.getRatingAverage(),
                thumb
        );
    }

    /**
     * Converts a Review entity to a ReviewDTO.
     *
     * @param r the Review entity to convert
     * @return a ReviewDTO containing review details
     */
    public static ReviewDTO toReview(Review r) {
        return new ReviewDTO(
                r.getId(),
                r.getAuthor(),
                r.getRating(),
                r.getComment(),
                r.getCreatedAt()
        );
    }

    /**
     * Converts a Seller entity to a SellerDTO.
     *
     * @param s the Seller entity to convert
     * @return a SellerDTO containing seller details
     */
    private static SellerDTO toSellerDTO(Seller s) {
        if (s == null) return null;
        return new SellerDTO(s.getId(), s.getNickname(), s.getReputation(), s.getSalesCompleted());
    }

    /**
     * Converts a Category entity to a CategoryDTO.
     *
     * @param c the Category entity to convert
     * @return a CategoryDTO containing category details
     */
    private static CategoryDTO toCategoryDTO(Category c) {
        if (c == null) return null;
        return new CategoryDTO(c.getId(), c.getCode(), c.getName());
    }

    /**
     * Converts a Picture entity to a PictureDTO.
     *
     * @param p the Picture entity to convert
     * @return a PictureDTO containing picture details
     */
    private static PictureDTO toPictureDTO(Picture p) {
        if (p == null) return null;
        return new PictureDTO(p.getId(), p.getUrl(), p.getSize(), p.getOrderIndex());
    }

    /**
     * Converts an Attribute entity to an AttributeDTO.
     *
     * @param a the Attribute entity to convert
     * @return an AttributeDTO containing attribute details
     */
    private static AttributeDTO toAttributeDTO(Attribute a) {
        if (a == null) return null;
        return new AttributeDTO(a.getName(), a.getValue());
    }

    /**
     * Converts a ShippingOption entity to a ShippingOptionDTO.
     *
     * @param s the ShippingOption entity to convert
     * @return a ShippingOptionDTO containing shipping option details
     */
    private static ShippingOptionDTO toShippingDTO(ShippingOption s) {
        if (s == null) return null;
        return new ShippingOptionDTO(s.getType(), s.getRegion(), s.getEstimatedDeliveryDays(), s.getFreeShipping());
    }
}
