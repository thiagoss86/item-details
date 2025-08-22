package com.meli.item_details.service;

import com.meli.item_details.api.dto.CreateReviewRequest;
import com.meli.item_details.api.dto.UpsertProductRequest;
import com.meli.item_details.api.dto.CategoryDTO;
import com.meli.item_details.api.dto.PictureDTO;
import com.meli.item_details.api.dto.AttributeDTO;
import com.meli.item_details.api.dto.SellerDTO;
import com.meli.item_details.api.dto.ShippingOptionDTO;
import com.meli.item_details.model.*;
import com.meli.item_details.repository.ProductFileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import jakarta.validation.Validator;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doNothing;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService Tests")
class ProductServiceTest {
    @Mock
    private ProductFileRepository repository;
    @Mock
    private Validator validator;

    @InjectMocks
    private ProductService service;

    @BeforeEach
    void setupValidator() {
        lenient().when(validator.validate(any())).thenReturn(Set.of());
    }

    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        sampleProduct = Product.builder()
                .id(1L)
                .sku("sku1")
                .title("Title A")
                .description("Desc")
                .price(BigDecimal.valueOf(10))
                .currency("USD")
                .availableQuantity(5)
                .soldQuantity(2)
                .ratingAverage(0.0)
                .reviews(List.of())
                .build();
    }

    @Nested
    @DisplayName("getDetail()")
    class GetDetail {
        @Test
        @DisplayName("should return detail when product exists")
        void returnsDetail() {
            given(repository.findBySku("sku1")).willReturn(Optional.of(sampleProduct));
            given(repository.dataVersion()).willReturn(1L);
            var result = service.getDetail("sku1", Set.of(), null);
            assertThat(result.notModified()).isFalse();
            assertThat(result.body().sku()).isEqualTo("sku1");
            assertThat(result.eTag()).startsWith("\"").endsWith("\"");
        }

        @Test
        @DisplayName("should throw when not found")
        void throwsIfNotFound() {
            given(repository.findBySku("sku2")).willReturn(Optional.empty());
            assertThrows(NoSuchElementException.class,
                    () -> service.getDetail("sku2", Set.of(), null));
        }

        @Test
        @DisplayName("should return notModified when eTag matches")
        void notModified() {
            given(repository.findBySku("sku1")).willReturn(Optional.of(sampleProduct));
            given(repository.dataVersion()).willReturn(1L);
            var first = service.getDetail("sku1", Set.of(), null);
            var second = service.getDetail("sku1", Set.of(), first.eTag());
            assertThat(second.notModified()).isTrue();
            assertThat(second.body()).isNull();
            assertThat(second.eTag()).isEqualTo(first.eTag());
        }
    }

    @Nested
    @DisplayName("delete()")
    class Delete {
        @Test
        @DisplayName("should invoke repository deleteBySku")
        void deletesBySku() {
            doNothing().when(repository).deleteBySku("sku1");

            service.delete("sku1");

            verify(repository).deleteBySku("sku1");
        }
    }

    @Nested
    @DisplayName("getReviews() Pagination")
    class GetReviews {
        @ParameterizedTest(name = "page={0}, size={1}, expectedCount={2}")
        @CsvSource({"0,2,2", "1,2,1"})
        @DisplayName("should return correct page of reviews")
        void paginatedReviews(int page, int size, int expectedCount) {
            var r1 = Review.builder().id(1L).author("A").rating(5).comment("C1").createdAt(OffsetDateTime.now()).build();
            var r2 = Review.builder().id(2L).author("B").rating(3).comment("C2").createdAt(OffsetDateTime.now()).build();
            var r3 = Review.builder().id(3L).author("C").rating(4).comment("C3").createdAt(OffsetDateTime.now()).build();
            sampleProduct.setReviews(List.of(r1, r2, r3));
            given(repository.findBySku("sku1")).willReturn(Optional.of(sampleProduct));

            Page<?> pageResult = service.getReviews("sku1", page, size);

            assertThat(pageResult.getTotalElements()).isEqualTo(3);
            assertThat(pageResult.getContent()).hasSize(expectedCount);
        }

        @Test
        @DisplayName("should throw when product not found")
        void throwsIfNotFound() {
            given(repository.findBySku("skuX")).willReturn(Optional.empty());
            assertThrows(NoSuchElementException.class,
                    () -> service.getReviews("skuX", 0, 1));
        }
    }

    @Nested
    @DisplayName("addReview()")
    class AddReview {
        @Test
        @DisplayName("should add review and update average")
        void addsReview() {
            sampleProduct.setReviews(List.of());
            given(repository.findBySku("sku1")).willReturn(Optional.of(sampleProduct));
            given(repository.save(any())).willAnswer(inv -> inv.getArgument(0));
            var req = new CreateReviewRequest("Author", 4, "Nice");

            var dto = service.addReview("sku1", req);

            assertThat(dto.author()).isEqualTo("Author");
            assertThat(dto.rating()).isEqualTo(4);
            assertThat(sampleProduct.getRatingAverage()).isEqualTo(4.0);
            verify(repository).save(sampleProduct);
        }

        @Test
        @DisplayName("should throw when adding review to non-existing product")
        void throwsIfNotFound() {
            given(repository.findBySku("skuY")).willReturn(Optional.empty());
            var req = new CreateReviewRequest("A", 3, "C");
            assertThrows(NoSuchElementException.class,
                    () -> service.addReview("skuY", req));
        }
    }

    @Nested
    @DisplayName("search() Summaries")
    class Search {
        @Test
        @DisplayName("should return paged summaries sorted by title")
        void returnsPagedSummaries() {
            var p1 = sampleProduct.toBuilder().title("B Title").build();
            var p2 = sampleProduct.toBuilder().title("A Title").build();
            given(repository.searchByTitle(null, 0, 2)).willReturn(List.of(p1, p2));
            given(repository.findAll()).willReturn(List.of(p1, p2));

            var page = service.search(null, 0, 2);

            assertThat(page.getContent().get(0).title()).isEqualTo("A Title");
            assertThat(page.getContent().get(1).title()).isEqualTo("B Title");
            assertThat(page.getTotalElements()).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("upsert() New Product")
    class Upsert {
        @Test
        @DisplayName("should create new product when none exists")
        void createsNew() {
            given(repository.findBySku("sku1")).willReturn(Optional.empty());
            given(repository.save(any())).willAnswer(inv -> inv.getArgument(0));
            var req = new UpsertProductRequest(
                    "sku1", "Title", BigDecimal.ONE, "USD",
                    10, 5, "Desc",
                    new SellerDTO(1L, "nick", 100, 50),
                    new CategoryDTO(2L, "C1", "Cat"),
                    List.of(new PictureDTO(1L, "url", "100", 0)),
                    List.of(new AttributeDTO("K", "V")),
                    List.of(new ShippingOptionDTO("T", "R", 3, true))
            );

            var dto = service.upsert(req);

            assertThat(dto.sku()).isEqualTo("sku1");
            assertThat(dto.availableQuantity()).isEqualTo(10);
            assertThat(dto.ratingAverage()).isEqualTo(0.0);
            verify(repository).save(any(Product.class));
        }
    }

    @Nested
    @DisplayName("upsert() Existing Product")
    class UpsertExisting {
        @Test
        @DisplayName("should update existing product when found")
        void updatesExisting() {
            sampleProduct.setTitle("Old");
            sampleProduct.setAvailableQuantity(1);
            given(repository.findBySku("sku1")).willReturn(Optional.of(sampleProduct));
            given(repository.save(any())).willAnswer(inv -> inv.getArgument(0));
            var req = new UpsertProductRequest(
                    "sku1", "NewTitle", BigDecimal.TEN, "USD",
                    20, 10, "NewDesc",
                    null, null, null, null, null
            );

            var dto = service.upsert(req);

            assertThat(dto.sku()).isEqualTo("sku1");
            assertThat(dto.title()).isEqualTo("NewTitle");
            assertThat(dto.availableQuantity()).isEqualTo(20);
            verify(repository).save(any(Product.class));
        }
    }

    @Nested
    @DisplayName("defaultCacheTtl()")
    class DefaultCacheTtl {
        @Test
        @DisplayName("should return default TTL of 60 seconds")
        void returnsDefaultTtl() {
            assertThat(service.defaultCacheTtl()).isEqualTo(Duration.ofSeconds(60));
        }
    }

    @Nested
    @DisplayName("init()")
    class Init {
        @Test
        @DisplayName("should initialize repository")
        void initializesRepository() {
            doNothing().when(repository).init();
            service.init();
            verify(repository).init();
        }
    }
}
