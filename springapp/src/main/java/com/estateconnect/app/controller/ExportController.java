package com.estateconnect.app.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.estateconnect.app.service.ExportService;

/**
 * Excel downloads for the admin pages, under {@code /api/export}.
 *
 * <p>Admin only: {@code SecurityConfig} restricts {@code /api/export/**} to
 * {@code ROLE_ADMIN}. Each endpoint takes the same optional filters as the
 * matching search endpoint and returns an {@code .xlsx} file as an attachment,
 * named with today's date, e.g. {@code inquiries-2026-10-12.xlsx}.</p>
 */
@RestController
@RequestMapping("/api/export")
public class ExportController {

    /** The official content type of an {@code .xlsx} file. */
    static final MediaType XLSX = MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final ExportService exportService;

    /**
     * @param exportService service that builds the Excel files
     */
    public ExportController(ExportService exportService) {
        this.exportService = exportService;
    }

    /**
     * Downloads properties matching the filters.
     *
     * @param keyword text to find in the title or location, optional
     * @param type    exact type, optional
     * @param status  exact status, optional
     * @return 200 OK with the Excel file
     */
    @GetMapping("/properties")
    public ResponseEntity<byte[]> exportProperties(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status) {
        return excelFile("properties", exportService.exportProperties(keyword, type, status));
    }

    /**
     * Downloads inquiries matching the filters.
     *
     * @param keyword  text to find in the message or status, optional
     * @param status   exact status, optional
     * @param priority exact priority, optional
     * @param fromDate first inquiry date to include (yyyy-MM-dd), optional
     * @param toDate   last inquiry date to include (yyyy-MM-dd), optional
     * @return 200 OK with the Excel file
     */
    @GetMapping("/inquiries")
    public ResponseEntity<byte[]> exportInquiries(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return excelFile("inquiries",
                exportService.exportInquiries(keyword, status, priority, fromDate, toDate));
    }

    /**
     * Downloads feedback matching the filters.
     *
     * @param keyword   text to find in the feedback text or sentiment, optional
     * @param category  exact category, optional
     * @param sentiment exact sentiment, optional
     * @param fromDate  first feedback date to include (yyyy-MM-dd), optional
     * @param toDate    last feedback date to include (yyyy-MM-dd), optional
     * @return 200 OK with the Excel file
     */
    @GetMapping("/feedback")
    public ResponseEntity<byte[]> exportFeedback(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String sentiment,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return excelFile("feedback",
                exportService.exportFeedback(keyword, category, sentiment, fromDate, toDate));
    }

    /** Wraps the workbook bytes as a downloadable file named {@code <name>-<today>.xlsx}. */
    private static ResponseEntity<byte[]> excelFile(String name, byte[] workbook) {
        String fileName = name + "-" + LocalDate.now() + ".xlsx";
        return ResponseEntity.ok()
                .contentType(XLSX)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(fileName).build().toString())
                .body(workbook);
    }
}
