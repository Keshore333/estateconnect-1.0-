package com.estateconnect.app.controller;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.estateconnect.app.model.PropertyInquiry;
import com.estateconnect.app.service.CurrentUserService;
import com.estateconnect.app.service.PropertyInquiryService;
import com.estateconnect.app.util.PageRequests;

import jakarta.validation.Valid;

/**
 * REST endpoints for property inquiries, under {@code /api/inquiries}.
 *
 * <p>Responsibilities: let users send, view and delete their own inquiries, and
 * let admins search, answer, update and delete all of them. Which role may call
 * which endpoint is set in {@code SecurityConfig}; whether the data belongs to
 * the caller is checked here with {@link CurrentUserService}. Request bodies
 * are validated with {@code @Valid} (400 Bad Request on invalid input).</p>
 *
 * <p>Lists always come in the workflow order (Pending, Resolved, Closed; High,
 * Medium, Low inside each), so they take only a page and a page size.</p>
 */
@RestController
@RequestMapping("/api/inquiries")
public class PropertyInquiryController {

    private static final String DEFAULT_PAGE = "0";
    private static final String DEFAULT_PAGE_SIZE = "10";

    private final PropertyInquiryService propertyInquiryService;
    private final CurrentUserService currentUserService;

    /**
     * @param propertyInquiryService service with the inquiry business logic
     * @param currentUserService     identifies the caller from the JWT
     */
    public PropertyInquiryController(PropertyInquiryService propertyInquiryService,
                                     CurrentUserService currentUserService) {
        this.propertyInquiryService = propertyInquiryService;
        this.currentUserService = currentUserService;
    }

    /**
     * Creates an inquiry for the logged-in user. The user in the request body
     * is ignored and replaced by the one from the token, so nobody can send an
     * inquiry in someone else's name. The status defaults to Pending and the
     * date to today.
     *
     * @param inquiry the inquiry to create
     * @return 201 Created with the saved inquiry; 400 if the input is invalid
     */
    @PostMapping
    public ResponseEntity<PropertyInquiry> addInquiry(@Valid @RequestBody PropertyInquiry inquiry) {
        inquiry.setUser(currentUserService.requireCurrentUser());
        return new ResponseEntity<>(propertyInquiryService.addInquiry(inquiry), HttpStatus.CREATED);
    }

    /**
     * Updates an inquiry, for example the admin's response or the status (admin).
     *
     * @param inquiryId the inquiry id
     * @param inquiry   the new values
     * @return 200 OK with the updated inquiry; 400 if invalid; 404 if not found
     */
    @PutMapping("/{inquiryId}")
    public ResponseEntity<PropertyInquiry> updateInquiry(
            @PathVariable Long inquiryId, @Valid @RequestBody PropertyInquiry inquiry) {
        return ResponseEntity.ok(propertyInquiryService.updateInquiry(inquiryId, inquiry));
    }

    /**
     * Deletes an inquiry and returns the deleted record. An admin may delete
     * any inquiry; a user only their own.
     *
     * @param inquiryId the inquiry id
     * @return 200 OK with the deleted inquiry; 403 if it is someone else's; 404 if not found
     */
    @DeleteMapping("/{inquiryId}")
    public ResponseEntity<PropertyInquiry> deleteInquiry(@PathVariable Long inquiryId) {
        PropertyInquiry inquiry = propertyInquiryService.getInquiryById(inquiryId);
        currentUserService.requireOwnerOrAdmin(inquiry.getUser().getUserId());
        propertyInquiryService.deleteInquiry(inquiryId);
        return ResponseEntity.ok(inquiry);
    }

    /**
     * Searches all inquiries, one page at a time (admin view).
     *
     * @param keyword  text to find in the message or status, optional
     * @param status   exact status (Pending, Resolved, Closed), optional
     * @param priority exact priority (Low, Medium, High), optional
     * @param fromDate first inquiry date to include (yyyy-MM-dd), optional
     * @param toDate   last inquiry date to include (yyyy-MM-dd), optional
     * @param page     page number, starting at 0
     * @param size     page size, at most 50
     * @return 200 OK with one page of inquiries
     */
    @GetMapping("/search")
    public ResponseEntity<Page<PropertyInquiry>> searchInquiries(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int size) {

        return ResponseEntity.ok(propertyInquiryService.searchInquiries(
                keyword, status, priority, fromDate, toDate, PageRequests.unsorted(page, size)));
    }

    /**
     * Searches one user's inquiries, one page at a time ("My Inquiries").
     * A user may only read their own list; an admin may read anyone's.
     *
     * @param userId  the user id
     * @param keyword text to find in the message or status, optional
     * @param page    page number, starting at 0
     * @param size    page size, at most 50
     * @return 200 OK with one page of the user's inquiries; 403 if it is someone else's list
     */
    @GetMapping("/user/{userId}/search")
    public ResponseEntity<Page<PropertyInquiry>> searchUserInquiries(
            @PathVariable Long userId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int size) {

        currentUserService.requireOwnerOrAdmin(userId);
        return ResponseEntity.ok(propertyInquiryService.searchUserInquiries(
                userId, keyword, PageRequests.unsorted(page, size)));
    }
}
