package com.meli.item_details.utils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility class for handling string and number conversions,
 */
public class ApiStringUtils {

    /**
     * Converts a Number to a String, returning null if the input is null.
     *
     * @param n the Number to convert
     * @return the String representation of the Number, or null if the input is null
     */
    public static String n(Number n) {
        return n == null ? null : n.toString();
    }

    /**
     * Converts a String to a non-null String, returning an empty string if the input is null.
     *
     * @param s the String to convert
     * @return the non-null String representation, or an empty string if the input is null
     */
    public static String s(String s) {
        return s == null ? "" : s;
    }

    /**
     * Generates a SHA-256 hash of the input string and encodes it in URL-safe Base64 format without padding.
     * If the hashing process fails, it falls back to returning the hexadecimal representation of the string's hash code.
     *
     * @param s the input string to hash
     * @return the SHA-256 hash in URL-safe Base64 format, or the hex hash code if hashing fails
     */
    public static String toSha256b64(String s) {
        try {
            var md = MessageDigest.getInstance("SHA-256");
            var bytes = md.digest(s.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        } catch (Exception e) {
            return Integer.toHexString(s.hashCode());
        }
    }

    /**
     * Generates a deterministic hash for a list of objects by converting each object to its string representation,
     * sorting them, and joining them into a single string.
     * If the list is null or empty, it returns an empty string.
     *
     * @param list the list of objects to hash
     * @param <T>  the type of objects in the list
     * @return a deterministic string hash of the list
     */
    public static <T> String hashList(List<T> list) {
        if (list == null || list.isEmpty()) return "";
        return list.stream()
                .map(Object::toString)
                .sorted() // determinístico independente da ordem de origem
                .collect(java.util.stream.Collectors.joining(","));
    }

    /**
     * Formats a BigDecimal amount with its currency.
     * If the amount is null, it returns an empty string.
     *
     * @param amount   the BigDecimal amount
     * @param currency the currency code
     * @return a formatted string of the amount and currency
     */
    public static String money(BigDecimal amount, String currency) {
        return (amount == null ? "" : amount.toPlainString()) + ":" + s(currency);
    }

    /**
     * Maps a list of objects of type S to a list of objects of type T using the provided mapper function.
     * If the source list is null or empty, it returns an empty list.
     *
     * @param src    the source list of objects to map
     * @param mapper the function to map each object from S to T
     * @param <S>    the source type
     * @param <T>    the target type
     * @return a list of mapped objects of type T
     */
    public static <S, T> List<T> mapList(List<S> src, java.util.function.Function<S, T> mapper) {
        if (src == null || src.isEmpty()) return List.of();
        return src.stream().map(mapper).collect(Collectors.toList());
    }
}
