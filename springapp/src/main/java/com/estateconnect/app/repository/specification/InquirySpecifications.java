package com.estateconnect.app.repository.specification;

import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.estateconnect.app.model.PropertyInquiry;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;

/**
 * Sort order of the inquiry lists, written with the JPA Criteria API.
 *
 * <p>The order the admin wants is not alphabetical: Pending first, then
 * Resolved, then Closed, and inside each status High, then Medium, then Low;
 * newest first after that. A plain {@code Sort.by("status")} cannot express
 * this, so the order is built from {@code CASE} expressions:</p>
 *
 * <pre>
 * ORDER BY CASE status   WHEN 'Pending' THEN 0 WHEN 'Resolved' THEN 1 WHEN 'Closed' THEN 2 ELSE 3 END,
 *          CASE priority WHEN 'High'    THEN 0 WHEN 'Medium'   THEN 1 WHEN 'Low'    THEN 2 ELSE 3 END,
 *          inquiry_date DESC, inquiry_id DESC
 * </pre>
 *
 * <p>The id at the end gives every row one fixed position, so paging never
 * shows a row twice or skips one.</p>
 */
public final class InquirySpecifications {

    /** Statuses in the order they are listed. */
    static final List<String> STATUS_ORDER = List.of("Pending", "Resolved", "Closed");

    /** Priorities in the order they are listed inside each status. */
    static final List<String> PRIORITY_ORDER = List.of("High", "Medium", "Low");

    private InquirySpecifications() {
        // static helpers only
    }

    /**
     * Adds the workflow sort order to a query. It filters nothing (the
     * condition is null, which Spring Data skips), so it can be combined with
     * any filters: {@code where(filters).and(workflowOrder())}.
     *
     * <p>Use it with an unsorted page request ({@code PageRequests.unsorted});
     * a page request with its own sort would replace this order. Spring Data
     * also runs the same Specification for the "count" query of a page; no
     * order is added there because counting does not need one.</p>
     *
     * @return the Specification that sets the ORDER BY
     */
    public static Specification<PropertyInquiry> workflowOrder() {
        return (root, query, cb) -> {
            boolean isCountQuery = Long.class.equals(query.getResultType());
            if (!isCountQuery) {
                query.orderBy(
                        cb.asc(rank(cb, root, "status", STATUS_ORDER)),
                        cb.asc(rank(cb, root, "priority", PRIORITY_ORDER)),
                        cb.desc(root.get("inquiryDate")),
                        cb.desc(root.get("inquiryId")));
            }
            return null;
        };
    }

    /**
     * {@code CASE field WHEN values[0] THEN 0 WHEN values[1] THEN 1 ... ELSE n END}:
     * the position of the field's value in the list; unknown values go last.
     */
    private static Expression<Integer> rank(CriteriaBuilder cb, Root<PropertyInquiry> root,
                                            String field, List<String> values) {
        CriteriaBuilder.SimpleCase<String, Integer> rank = cb.selectCase(root.get(field));
        for (int position = 0; position < values.size(); position++) {
            rank = rank.when(values.get(position), position);
        }
        return rank.otherwise(values.size());
    }
}
