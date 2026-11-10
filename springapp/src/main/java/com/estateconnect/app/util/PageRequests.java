package com.estateconnect.app.util;

import java.util.Set;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Builds safe {@link Pageable} objects from request parameters.
 *
 * <p>Clients choose the page, the page size and the sort, so all three are
 * checked: a negative page becomes 0, the size is kept between 1 and
 * {@link #MAX_PAGE_SIZE} (so nobody can ask for a million rows in one
 * request), and only whitelisted fields can be used for sorting (an unknown
 * field name would otherwise cause a 500 error).</p>
 */
public final class PageRequests {

    /** Largest page a client may request. */
    public static final int MAX_PAGE_SIZE = 50;

    private PageRequests() {
        // static helpers only
    }

    /**
     * @param page         requested page, starting at 0
     * @param size         requested page size
     * @param sortBy       requested sort field
     * @param sortDir      "asc" for ascending; anything else is descending
     * @param allowedSorts fields that may be sorted by
     * @param defaultSort  field used when {@code sortBy} is not allowed
     * @return the page request to pass to the repository
     */
    public static Pageable of(int page, int size, String sortBy, String sortDir,
                              Set<String> allowedSorts, String defaultSort) {
        return PageRequest.of(safePage(page), safeSize(size), sort(sortBy, sortDir, allowedSorts, defaultSort));
    }

    /**
     * Same as {@link #of(int, int, String, String, Set, String)}, plus a second
     * sort field used to break ties.
     *
     * <p>Without a tie-breaker, rows with the same value in the sort field (for
     * example many feedbacks on the same date) come back in no fixed order, so
     * a row can appear on two pages or on none. Sorting by the id as well gives
     * every row one fixed position.</p>
     *
     * @param tieBreaker unique field (usually the id) sorted in the same direction
     * @return the page request to pass to the repository
     */
    public static Pageable of(int page, int size, String sortBy, String sortDir,
                              Set<String> allowedSorts, String defaultSort, String tieBreaker) {
        Sort sort = sort(sortBy, sortDir, allowedSorts, defaultSort);
        Sort.Direction direction = sort.iterator().next().getDirection();
        return PageRequest.of(safePage(page), safeSize(size), sort.and(Sort.by(direction, tieBreaker)));
    }

    /**
     * A page request without a sort, for queries whose order is set by a
     * Specification (see {@code InquirySpecifications.workflowOrder()}).
     *
     * @param page requested page, starting at 0
     * @param size requested page size
     * @return the page request to pass to the repository
     */
    public static Pageable unsorted(int page, int size) {
        return PageRequest.of(safePage(page), safeSize(size));
    }

    private static int safePage(int page) {
        return Math.max(page, 0);
    }

    private static int safeSize(int size) {
        return Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
    }

    private static Sort sort(String sortBy, String sortDir, Set<String> allowedSorts, String defaultSort) {
        String field = allowedSorts.contains(sortBy) ? sortBy : defaultSort;
        Sort sort = Sort.by(field);
        return Sort.Direction.ASC.name().equalsIgnoreCase(sortDir) ? sort.ascending() : sort.descending();
    }
}
