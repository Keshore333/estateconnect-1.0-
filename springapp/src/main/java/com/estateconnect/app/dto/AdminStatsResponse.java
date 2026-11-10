package com.estateconnect.app.dto;

/**
 * The numbers shown on the admin Control Panel.
 *
 * <p>A Java {@code record}: an immutable data class whose constructor,
 * getters, {@code equals}, {@code hashCode} and {@code toString} are generated
 * by the compiler. Jackson writes it as JSON, e.g.
 * {@code {"totalProperties":1000,"totalInquiries":12500,...}}.</p>
 *
 * @param totalProperties       number of properties
 * @param totalInquiries        number of inquiries
 * @param totalFeedbacks        number of feedbacks
 * @param unresolvedInquiries   inquiries that are neither Resolved nor Closed
 * @param highPriorityInquiries inquiries with High priority
 */
public record AdminStatsResponse(
        long totalProperties,
        long totalInquiries,
        long totalFeedbacks,
        long unresolvedInquiries,
        long highPriorityInquiries) {
}
