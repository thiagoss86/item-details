package com.meli.item_details.service;

import com.meli.item_details.api.dto.*;
import com.meli.item_details.mapper.ProductMapper;
import com.meli.item_details.model.*;
import com.meli.item_details.repository.ProductFileRepository;
import com.meli.item_details.utils.ApiStringUtils;
import jakarta.annotation.PostConstruct;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

import static com.meli.item_details.mapper.ProductMapper.toDetailEmbed;
import static com.meli.item_details.utils.ApiStringUtils.toSha256b64;

/**
 * Service for managing products, including searching, upserting, and handling reviews.
 * Uses a file-based repository for persistence.
 */
@Service
@RequiredArgsConstructor
public class ProductService {

    public static final String PRODUCT_NOT_FOUND_WITH_SKU = "Product not found with sku: ";
    public static final String SEPARATOR = "|";
    private final Validator validator;
    private final ProductFileRepository repository;
    private final AtomicLong reviewSeq = new AtomicLong(1);

    /**
     * Initializes the repository by loading existing products from the file.
     * This method is called after the service is constructed.
     */
    @PostConstruct
    public void init() {
        repository.init();
    }

    /**
     * Retrieves product details by SKU with optional embedding of related entities.
     * If the product is not found, it throws a NoSuchElementException.
     *
     * @param rawSku      the SKU of the product
     * @param embed       the set of related entities to embed in the response
     * @param ifNoneMatch the ETag value for conditional requests
     * @return a DetailResultDTO containing product details and ETag
     */
    @Transactional(readOnly = true)
    public DetailResultDTO getDetail(String rawSku, Set<String> embed, String ifNoneMatch) {
        var cmd = new GetCommandDetailDTO(rawSku, embed, ifNoneMatch);

        var violations = validator.validate(cmd);
        if (!violations.isEmpty())
            throw new ConstraintViolationException(violations);

        var product = findBySku(cmd.sku());
        var dto = toDetailEmbed(product, cmd.embed());

        String etag = computeETag(dto);

        boolean notModified = Boolean.logicalAnd(
                StringUtils.isNoneBlank(etag),
                etag.equals(cmd.ifNoneMatch()));

        return new DetailResultDTO(notModified ? null : dto, etag, notModified);
    }

    /**
     * Searches for products by title with pagination.
     *
     * @param q    the search query (title)
     * @param page the page number to retrieve
     * @param size the number of items per page
     * @return a paginated list of product summaries matching the search query
     */
    @Transactional(readOnly = true)
    public Page<ProductSummaryDTO> search(String q, int page, int size) {
        int offset = Math.max(0, page) * Math.max(1, size);
        var list = repository.searchByTitle(q, offset, size);
        var summaries = list.stream()
                .sorted(Comparator.comparing(Product::getTitle))
                .map(ProductMapper::toSummary)
                .toList();
        long total = repository.findAll().stream()
                .filter(p -> q == null || q.isBlank() || p.getTitle().toLowerCase().contains(q.toLowerCase()))
                .count();
        return new PageImpl<>(summaries, PageRequest.of(page, size), total);
    }

    /**
     * Upserts a product based on the provided request.
     * If the product exists, it updates the existing product; otherwise, it creates a new one.
     *
     * @param req the request containing product details
     * @return the details of the upserted product
     */
    @Transactional
    public ProductDetailDTO upsert(UpsertProductRequest req) {
        var existing = repository.findBySku(req.sku()).orElse(null);
        Product p = Objects.nonNull(existing) ? existing : new Product();

        if (Objects.isNull(existing)) {
            p.setRatingAverage(0.0);
            p.setSoldQuantity(req.soldQuantity());
            p.setAvailableQuantity(req.availableQuantity());
        }

        p.setSku(req.sku());
        p.setTitle(req.title());
        p.setDescription(req.description());
        p.setPrice(req.price());
        p.setCurrency(req.currency());
        p.setAvailableQuantity(req.availableQuantity());
        p.setSoldQuantity(req.soldQuantity());

        if (Objects.nonNull(req.seller())) {
            p.setSeller(Seller.builder()
                    .id(req.seller().id())
                    .nickname(req.seller().nickname())
                    .reputation(req.seller().reputation())
                    .salesCompleted(req.seller().salesCompleted())
                    .build());
        }

        if (Objects.nonNull(req.category())) {
            p.setCategory(Category.builder()
                    .id(req.category().id())
                    .code(req.category().code())
                    .name(req.category().name())
                    .build());
        }

        p.setPictures(Objects.isNull(req.pictures()) ? null : req.pictures().stream()
                .map(x -> Picture.builder()
                        .id(x.id())
                        .url(x.url())
                        .size(x.size())
                        .orderIndex(x.order())
                        .build())
                .toList());

        p.setAttributes(Objects.isNull(req.attributes()) ? List.of() : req.attributes().stream()
                .map(x -> Attribute.builder()
                        .id(null)
                        .name(x.name())
                        .value(x.value())
                        .build())
                .toList());

        p.setShippingOptions(Objects.isNull(req.shippingOptions()) ? List.of() : req.shippingOptions().stream()
                .map(x -> ShippingOption.builder()
                        .id(null)
                        .type(x.type())
                        .region(x.region())
                        .estimatedDeliveryDays(x.estimatedDeliveryDays())
                        .freeShipping(x.freeShipping())
                        .build())
                .toList());

        var saved = repository.save(p);
        return ProductMapper.toDetail(saved);
    }

    /**
     * Adds a review to a product identified by its SKU.
     *
     * @param sku the SKU of the product to review
     * @param req the request containing review details
     * @return the added review details
     */
    @Transactional
    public ReviewDTO addReview(String sku, CreateReviewRequest req) {
        var product = repository.findBySku(sku)
                .orElseThrow(() -> new NoSuchElementException(PRODUCT_NOT_FOUND_WITH_SKU + sku));

        var currentReviews = product.getReviews();
        if (Objects.isNull(currentReviews) || !(currentReviews instanceof ArrayList)) {
            currentReviews = new ArrayList<>(currentReviews == null ? List.of() : currentReviews);
            product.setReviews(currentReviews);
        }

        var newReview = Review.builder()
                .id(reviewSeq.getAndIncrement())
                .author(req.author())
                .rating(req.rating())
                .comment(req.comment())
                .createdAt(OffsetDateTime.now())
                .build();

        product.getReviews().add(newReview);
        product.setRatingAverage(product.getReviews().stream()
                .mapToDouble(Review::getRating)
                .average()
                .orElse(0.0));

        repository.save(product);
        return ProductMapper.toReview(newReview);
    }

    /**
     * Retrieves reviews for a product identified by its SKU with pagination.
     *
     * @param sku  the SKU of the product
     * @param page the page number to retrieve
     * @param size the number of reviews per page
     * @return a paginated list of reviews for the product
     */
    @Transactional(readOnly = true)
    public Page<ReviewDTO> getReviews(String sku, int page, int size) {
        var product = repository.findBySku(sku)
                .orElseThrow(() -> new NoSuchElementException(PRODUCT_NOT_FOUND_WITH_SKU + sku));

        int offset = Math.max(0, page) * Math.max(1, size);
        var reviews = product.getReviews().stream()
                .sorted(Comparator.comparing(Review::getCreatedAt).reversed())
                .skip(offset)
                .limit(size)
                .map(ProductMapper::toReview)
                .toList();

        long total = product.getReviews().size();
        return new PageImpl<>(reviews, PageRequest.of(page, size), total);
    }

    /**
     * Deletes a product by its SKU.
     *
     * @param sku the SKU of the product to delete
     */
    @Transactional
    public void delete(String sku) {
        repository.deleteBySku(sku);
    }

    /**
     * Finds a product by its SKU.
     *
     * @param sku the SKU of the product to find
     * @return the product details
     * @throws NoSuchElementException if no product is found with the given SKU
     */
    @Transactional(readOnly = true)
    private Product findBySku(String sku) {
        return repository.findBySku(sku)
                .orElseThrow(() -> new NoSuchElementException(PRODUCT_NOT_FOUND_WITH_SKU + sku));
    }

    /**
     * Computes the ETag for a product detail DTO based on its attributes and the current data version.
     *
     * @param dto the product detail DTO
     * @return the computed ETag as a string
     */
    @Transactional(readOnly = true)
    private String computeETag(ProductDetailDTO dto) {
        Long version = repository.dataVersion();

        StringBuilder sb = new StringBuilder();
        String base = String.valueOf(sb.append(dto.id())
                .append(SEPARATOR)
                .append(dto.sku())
                .append(SEPARATOR)
                .append(dto.title())
                .append(SEPARATOR)
                .append(dto.description())
                .append(SEPARATOR)
                .append(ApiStringUtils.money(dto.price(), dto.currency()))
                .append(SEPARATOR)
                .append(ApiStringUtils.n(dto.availableQuantity()))
                .append(SEPARATOR)
                .append(ApiStringUtils.n(dto.soldQuantity()))
                .append(SEPARATOR)
                .append(ApiStringUtils.n(dto.ratingAverage()))
                .append(SEPARATOR)
                .append(ApiStringUtils.hashList(dto.pictures()))
                .append(SEPARATOR)
                .append(ApiStringUtils.hashList(dto.attributes()))
                .append(SEPARATOR)
                .append(ApiStringUtils.hashList(dto.shippingOptions()))
                .append(SEPARATOR)
                .append(version.toString()));

        return '"' + toSha256b64(base) + '"';
    }

    /**
     * Provides the default cache time-to-live duration.
     *
     * @return the default cache TTL as a Duration
     */
    public Duration defaultCacheTtl() {
        return Duration.ofSeconds(60);
    }
}
