package com.estateconnect.app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.estateconnect.app.dto.AdminStatsResponse;
import com.estateconnect.app.service.AdminStatsService;

/**
 * Dashboard numbers for the admin Control Panel, at {@code GET /api/admin/stats}.
 * Admin only: {@code SecurityConfig} restricts {@code /api/admin/**} to
 * {@code ROLE_ADMIN}.
 */
@RestController
@RequestMapping("/api/admin/stats")
public class AdminStatsController {

    private final AdminStatsService adminStatsService;

    /**
     * @param adminStatsService counts the data in the database
     */
    public AdminStatsController(AdminStatsService adminStatsService) {
        this.adminStatsService = adminStatsService;
    }

    /**
     * @return 200 OK with the totals, e.g.
     *         {@code {"totalProperties":1000,"totalInquiries":12500,"totalFeedbacks":12500,
     *         "unresolvedInquiries":4100,"highPriorityInquiries":4200}}
     */
    @GetMapping
    public ResponseEntity<AdminStatsResponse> getStats() {
        return ResponseEntity.ok(adminStatsService.getStats());
    }
}
