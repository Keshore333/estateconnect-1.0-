package com.estateconnect.app.service;

import com.estateconnect.app.dto.AdminStatsResponse;

/**
 * Counts for the admin Control Panel.
 */
public interface AdminStatsService {

    /**
     * Counts properties, inquiries and feedback in the database. Only the
     * numbers travel to the browser, not the rows themselves.
     *
     * @return the totals shown on the Control Panel
     */
    AdminStatsResponse getStats();
}
