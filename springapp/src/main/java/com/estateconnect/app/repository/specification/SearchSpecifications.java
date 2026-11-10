package com.estateconnect.app.repository.specification;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;

/**
 * Reusable building blocks for the search screens, written with the JPA
 * Criteria API instead of JPQL strings.
 *
 * <p>A {@link Specification} is one WHERE condition written in Java. The
 * search methods combine several of them with {@code and(...)}. Each builder
 * returns {@code null} when its filter value is empty, and Spring Data simply
 * skips a {@code null} condition, so "no filter" needs no special query.</p>
 *
 * <p>Example: {@code containsIgnoreCase("villa", "title", "location")} becomes
 * {@code LOWER(title) LIKE '%villa%' OR LOWER(location) LIKE '%villa%'}.</p>
 */
public final class SearchSpecifications {

    /**
     * Escape character so a % or _ typed by the user is matched literally.
     * Not a backslash: MySQL treats a backslash inside SQL strings specially.
     */
    private static final char ESCAPE = '!';

    private SearchSpecifications() {
        // static helpers only
    }

    /**
     * Case-insensitive "contains" on any of the given text fields (OR).
     *
     * @param keyword text to look for; empty means no filter
     * @param fields  entity field names to search in
     * @return the condition, or null when the keyword is empty
     */
    public static <T> Specification<T> containsIgnoreCase(String keyword, String... fields) {
        if (!StringUtils.hasText(keyword)) {
            return null;
        }
        String pattern = "%" + escapeLike(keyword.trim().toLowerCase(Locale.ROOT)) + "%";
        return (root, query, cb) -> cb.or(Arrays.stream(fields)
                .map(field -> cb.like(cb.lower(root.get(field)), pattern, ESCAPE))
                .toArray(Predicate[]::new));
    }

    /**
     * Exact match on one field.
     *
     * @param field entity field name
     * @param value value to match; empty means no filter
     * @return the condition, or null when the value is empty
     */
    public static <T> Specification<T> fieldEquals(String field, String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get(field), value.trim());
    }

    /**
     * Only rows that belong to one user ({@code user.userId = :userId}).
     *
     * @param userId the user id; null means no filter
     * @return the condition, or null when the id is null
     */
    public static <T> Specification<T> belongsToUser(Long userId) {
        if (userId == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("user").get("userId"), userId);
    }

    /**
     * Dates within a range, both ends included ({@code field BETWEEN from AND to}).
     * Either end may be left out: only {@code from} means "on or after", only
     * {@code to} means "on or before".
     *
     * @param field entity field of type {@link LocalDate}
     * @param from  first day to include; null means no lower limit
     * @param to    last day to include; null means no upper limit
     * @return the condition, or null when both ends are null
     */
    public static <T> Specification<T> dateBetween(String field, LocalDate from, LocalDate to) {
        if (from == null && to == null) {
            return null;
        }
        return (root, query, cb) -> {
            Path<LocalDate> date = root.get(field);
            if (from == null) {
                return cb.lessThanOrEqualTo(date, to);
            }
            if (to == null) {
                return cb.greaterThanOrEqualTo(date, from);
            }
            return cb.between(date, from, to);
        };
    }

    /** Escapes the LIKE wildcards % and _ (and the escape character itself). */
    private static String escapeLike(String text) {
        return text.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }
}
