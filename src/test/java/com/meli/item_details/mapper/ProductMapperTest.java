package com.meli.item_details.mapper;

import com.meli.item_details.api.dto.ProductDetailDTO;
import com.meli.item_details.api.dto.ProductSummaryDTO;
import com.meli.item_details.api.dto.ReviewDTO;
import com.meli.item_details.api.dto.SellerDTO;
import com.meli.item_details.api.dto.CategoryDTO;
import com.meli.item_details.api.dto.PictureDTO;
import com.meli.item_details.api.dto.AttributeDTO;
import com.meli.item_details.api.dto.ShippingOptionDTO;
import com.meli.item_details.model.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ProductMapper Tests")
class ProductMapperTest {

    @Nested
    @DisplayName("toSummary()")
    class ToSummary {
        @Test
        @DisplayName("should map basic product without pictures")
        void withoutPictures() {
            var p = Product.builder()
                    .id(1L)
                    .sku("sku1")
                    .title("Title")
                    .price(BigDecimal.valueOf(9.99))
                    .currency("USD")
                    .soldQuantity(3)
                    .ratingAverage(4.5)
                    .build();

            ProductSummaryDTO dto = ProductMapper.toSummary(p);

            assertThat(dto.id()).isEqualTo(1L);
            assertThat(dto.sku()).isEqualTo("sku1");
            assertThat(dto.title()).isEqualTo("Title");
            assertThat(dto.price()).isEqualTo(BigDecimal.valueOf(9.99));
            assertThat(dto.currency()).isEqualTo("USD");
            assertThat(dto.soldQuantity()).isEqualTo(3);
            assertThat(dto.ratingAverage()).isEqualTo(4.5);
            assertThat(dto.thunbnailUrl()).isNull();
        }

        @Test
        @DisplayName("should pick first picture by orderIndex")
        void picksFirstPicture() {
            var pic1 = Picture.builder().id(1L).url("url1").size("s").orderIndex(2).build();
            var pic2 = Picture.builder().id(2L).url("url2").size("s").orderIndex(1).build();
            var p = Product.builder()
                    .id(2L)
                    .sku("sku2")
                    .title("T")
                    .price(BigDecimal.ZERO)
                    .currency("EUR")
                    .soldQuantity(0)
                    .ratingAverage(0.0)
                    .pictures(List.of(pic1, pic2))
                    .build();

            ProductSummaryDTO dto = ProductMapper.toSummary(p);
            assertThat(dto.thunbnailUrl()).isEqualTo("url2");
        }
    }

    @Nested
    @DisplayName("toDetail()")
    class ToDetail {
        @Test
        @DisplayName("should map all fields including nested lists")
        void mapsAll() {
            var seller = Seller.builder().id(10L).nickname("nick").reputation(100).salesCompleted(50).build();
            var category = Category.builder().id(20L).code("C").name("Cat").build();
            var picA = Picture.builder().id(1L).url("a").size("x").orderIndex(1).build();
            var picB = Picture.builder().id(2L).url("b").size("x").orderIndex(0).build();
            var attr = Attribute.builder().id(5L).name("k").value("v").build();
            var ship = ShippingOption.builder().id(6L).type("t").region("r").estimatedDeliveryDays(3).freeShipping(true).build();
            var p = Product.builder()
                    .id(3L)
                    .sku("sku3")
                    .title("Title3")
                    .description("Desc3")
                    .price(BigDecimal.TEN)
                    .currency("BRL")
                    .availableQuantity(7)
                    .soldQuantity(2)
                    .ratingAverage(3.3)
                    .seller(seller)
                    .category(category)
                    .pictures(List.of(picA, picB))
                    .attributes(List.of(attr))
                    .shippingOptions(List.of(ship))
                    .build();

            ProductDetailDTO dto = ProductMapper.toDetail(p);

            assertThat(dto.id()).isEqualTo(3L);
            assertThat(dto.sku()).isEqualTo("sku3");
            assertThat(dto.title()).isEqualTo("Title3");
            assertThat(dto.description()).isEqualTo("Desc3");
            assertThat(dto.price()).isEqualTo(BigDecimal.TEN);
            assertThat(dto.currency()).isEqualTo("BRL");
            assertThat(dto.availableQuantity()).isEqualTo(7);
            assertThat(dto.soldQuantity()).isEqualTo(2);
            assertThat(dto.ratingAverage()).isEqualTo(3.3);
            assertThat(dto.seller()).isEqualTo(new SellerDTO(10L, "nick", 100, 50));
            assertThat(dto.categoryDTO()).isEqualTo(new CategoryDTO(20L, "C", "Cat"));
            assertThat(dto.pictures()).containsExactly(
                    new PictureDTO(1L, "a", "x", 1),
                    new PictureDTO(2L, "b", "x", 0)
            );
            assertThat(dto.attributes()).containsExactly(new AttributeDTO("k", "v"));
            assertThat(dto.shippingOptions()).containsExactly(new ShippingOptionDTO("t", "r", 3, true));
        }

        @Test
        @DisplayName("should handle null seller and category and empty lists")
        void handlesNullsAndEmpty() {
            var p = Product.builder().id(4L).sku("s4").title("T4").price(BigDecimal.ONE).currency("USD").availableQuantity(0).soldQuantity(0).ratingAverage(0.0).build();
            ProductDetailDTO dto = ProductMapper.toDetail(p);

            assertThat(dto.seller()).isNull();
            assertThat(dto.categoryDTO()).isNull();
            assertThat(dto.pictures()).isEmpty();
            assertThat(dto.attributes()).isEmpty();
            assertThat(dto.shippingOptions()).isEmpty();
        }
    }

    @Nested
    @DisplayName("toReview()")
    class ToReview {
        @Test
        @DisplayName("should map review fields correctly")
        void mapsReview() {
            var now = OffsetDateTime.now();
            var r = Review.builder().id(7L).author("aut").rating(2).comment("cmt").createdAt(now).build();
            ReviewDTO dto = ProductMapper.toReview(r);

            assertThat(dto.id()).isEqualTo(7L);
            assertThat(dto.author()).isEqualTo("aut");
            assertThat(dto.rating()).isEqualTo(2);
            assertThat(dto.comment()).isEqualTo("cmt");
            assertThat(dto.createdAt()).isEqualTo(now);
        }
    }

    @Nested
    @DisplayName("toDetailEmbed()")
    class ToDetailEmbed {
        @Test
        @DisplayName("should embed only specified lists when keys present")
        void embedsSpecifiedLists() {
            var pic = Picture.builder().id(1L).url("u").size("s").orderIndex(0).build();
            var attr = Attribute.builder().id(2L).name("k").value("v").build();
            var ship = ShippingOption.builder().id(3L).type("t").region("r").estimatedDeliveryDays(1).freeShipping(false).build();
            var p = Product.builder()
                    .id(5L).sku("s5").title("T5").description("D5").price(BigDecimal.ONE).currency("EUR")
                    .availableQuantity(5).soldQuantity(2).ratingAverage(4.0)
                    .seller(Seller.builder().id(6L).nickname("n").reputation(1).salesCompleted(0).build())
                    .category(Category.builder().id(7L).code("C").name("Cat").build())
                    .pictures(List.of(pic)).attributes(List.of(attr)).shippingOptions(List.of(ship)).build();
            Set<String> embeds = Set.of("pictures", "attributes", "shippingOptions");
            ProductDetailDTO dto = ProductMapper.toDetailEmbed(p, embeds);
            assertThat(dto.pictures()).containsExactly(new PictureDTO(1L, "u", "s", 0));
            assertThat(dto.attributes()).containsExactly(new AttributeDTO("k", "v"));
            assertThat(dto.shippingOptions()).containsExactly(new ShippingOptionDTO("t", "r", 1, false));
        }

        @Test
        @DisplayName("should set non-embedded lists to null")
        void nonEmbeddedNull() {
            var p = Product.builder().id(5L).sku("s").title("T").price(BigDecimal.ZERO).currency("USD")
                    .availableQuantity(1).soldQuantity(0).ratingAverage(0.0).build();
            Set<String> embeds = Set.of();
            ProductDetailDTO dto = ProductMapper.toDetailEmbed(p, embeds);
            assertThat(dto.pictures()).isNull();
            assertThat(dto.attributes()).isNull();
            assertThat(dto.shippingOptions()).isNull();
        }
    }
}
