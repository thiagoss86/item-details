package com.meli.item_details.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ApiStringUtils Tests")
class ApiStringUtilsTest {

    @Nested
    @DisplayName("n(Number)")
    class NumberToString {
        @Test
        @DisplayName("should return null for null input")
        void nullNumber() {
            assertThat(ApiStringUtils.n(null)).isNull();
        }

        @ParameterizedTest
        @ValueSource(doubles = {0.0, -123.45, 9999.999})
        @DisplayName("should return number.toString() for non-null input")
        void validNumber(double val) {
            assertThat(ApiStringUtils.n(val)).isEqualTo(Double.toString(val));
        }
    }

    @Nested
    @DisplayName("s(String)")
    class StringOrEmpty {
        @Test
        @DisplayName("should return empty string for null input")
        void nullString() {
            assertThat(ApiStringUtils.s(null)).isEmpty();
        }

        @Test
        @DisplayName("should return original string for non-null input")
        void nonNullString() {
            assertThat(ApiStringUtils.s("abc")).isEqualTo("abc");
        }
    }

    @Nested
    @DisplayName("toSha256b64(String)")
    class Sha256Base64 {
        @Test
        @DisplayName("should compute correct SHA-256 base64url encoding without padding")
        void sha256abc() throws Exception {
            String input = "abc";
            String expected = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(MessageDigest.getInstance("SHA-256")
                            .digest(input.getBytes(StandardCharsets.UTF_8)));
            assertThat(ApiStringUtils.toSha256b64(input)).isEqualTo(expected);
        }
    }

    @Nested
    @DisplayName("hashList(List)")
    class HashList {
        @Test
        @DisplayName("should return empty for null list")
        void nullList() {
            assertThat(ApiStringUtils.hashList(null)).isEmpty();
        }

        @Test
        @DisplayName("should return empty for empty list")
        void emptyList() {
            assertThat(ApiStringUtils.hashList(List.of())).isEmpty();
        }

        @Test
        @DisplayName("should sort and join list elements")
        void sortedJoin() {
            List<String> items = List.of("b", "a", "c");
            assertThat(ApiStringUtils.hashList(items)).isEqualTo("a,b,c");
        }
    }

    @Nested
    @DisplayName("money(BigDecimal, String)")
    class MoneyFormat {
        @Test
        @DisplayName("should format amount and currency correctly")
        void formatMoney() {
            BigDecimal amt = new BigDecimal("123.45");
            assertThat(ApiStringUtils.money(amt, "USD")).isEqualTo("123.45:USD");
        }

        @Test
        @DisplayName("should handle null amount and null currency")
        void nullInputs() {
            assertThat(ApiStringUtils.money(null, null)).isEqualTo(":" );
        }
    }

    @Nested
    @DisplayName("mapList(List, Function)")
    class MapList {
        @Test
        @DisplayName("should return empty list for null source")
        void nullSource() {
            List<?> out = ApiStringUtils.mapList(null, e -> e);
            assertThat(out).isEmpty();
        }

        @Test
        @DisplayName("should return empty list for empty source")
        void emptySource() {
            List<?> out = ApiStringUtils.mapList(List.of(), e -> e);
            assertThat(out).isEmpty();
        }

        @Test
        @DisplayName("should apply mapper to each element")
        void mapElements() {
            List<Integer> nums = List.of(1, 2, 3);
            List<String> mapped = ApiStringUtils.mapList(nums, Object::toString);
            assertThat(mapped).containsExactly("1", "2", "3");
        }
    }
}
