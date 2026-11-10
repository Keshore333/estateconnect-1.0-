package com.estateconnect.app.service;

import java.time.LocalDate;

/**
 * Builds Excel ({@code .xlsx}) exports of properties, inquiries and feedback for the admin.
 *
 * <p>Each export applies the same filters and the same order as the matching
 * admin page, so the file contains exactly what the admin sees on screen, but
 * every page of it instead of only the current one. Empty filters mean
 * "no filter".</p>
 */
public interface ExportService {

    /** Maximum number of rows in one export, so a huge table cannot exhaust memory. */
    int MAX_EXPORT_ROWS = 50_000;

    /**
     * Exports the properties matching the filters, newest first.
     *
     * @param keyword text to find in the title or location, optional
     * @param type    exact type (Residential, Commercial), optional
     * @param status  exact status (Available, Sold), optional
     * @return the {@code .xlsx} file as bytes
     */
    byte[] exportProperties(String keyword, String type, String status);

    /**
     * Exports the inquiries matching the filters, in the workflow order
     * (Pending, Resolved, Closed; High, Medium, Low inside each), with the
     * user's name, email and mobile number and the property title.
     *
     * @param keyword  text to find in the message or status, optional
     * @param status   exact status (Pending, Resolved, Closed), optional
     * @param priority exact priority (Low, Medium, High), optional
     * @param fromDate first inquiry date to include, optional
     * @param toDate   last inquiry date to include, optional
     * @return the {@code .xlsx} file as bytes
     */
    byte[] exportInquiries(String keyword, String status, String priority, LocalDate fromDate, LocalDate toDate);

    /**
     * Exports the feedback matching the filters, newest first, with the
     * user's name and email, the property title and the AI analysis.
     *
     * @param keyword   text to find in the feedback text or sentiment, optional
     * @param category  exact category (Service, Pricing, Quality), optional
     * @param sentiment exact sentiment (Positive, Neutral, Negative), optional
     * @param fromDate  first feedback date to include, optional
     * @param toDate    last feedback date to include, optional
     * @return the {@code .xlsx} file as bytes
     */
    byte[] exportFeedback(String keyword, String category, String sentiment, LocalDate fromDate, LocalDate toDate);
}
