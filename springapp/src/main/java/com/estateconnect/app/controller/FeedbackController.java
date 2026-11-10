package com.estateconnect.app.controller;

import java.time.LocalDate;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.estateconnect.app.exceptions.ResourceNotFoundException;
import com.estateconnect.app.model.Feedback;
import com.estateconnect.app.service.CurrentUserService;
import com.estateconnect.app.service.FeedbackService;
import com.estateconnect.app.util.PageRequests;

import jakarta.validation.Valid;

/**
 * REST endpoints for user feedback, under {@code /api/feedback}.
 *
 * <p>Responsibilities: let users submit, view and delete their own feedback,
 * and let admins search all feedback (with pagination). Which role may call
 * which endpoint is set in {@code SecurityConfig}; whether the data belongs to
 * the caller is checked here with {@link CurrentUserService}. Business logic
 * lives in {@link FeedbackService}; errors such as "not found" are thrown as
 * exceptions and turned into HTTP responses by {@code GlobalExceptionHandler}.</p>
 */
@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private static final String NOT_FOUND_MESSAGE = "Feedback not found with id: ";

    private static final String DEFAULT_PAGE = "0";
    private static final String DEFAULT_PAGE_SIZE = "10";
    private static final String DEFAULT_SORT_FIELD = "date";
    private static final String DEFAULT_SORT_DIRECTION = "desc";
    /** Second sort field, so feedback from the same day keeps one fixed order across pages. */
    private static final String TIE_BREAKER = "feedbackId";

    /** Fields a client may sort by; anything else falls back to the date. */
    private static final Set<String> SORTABLE_FIELDS = Set.of("date", "feedbackId", "category", "sentiment");

    private final FeedbackService feedbackService;
    private final CurrentUserService currentUserService;

    /**
     * @param feedbackService    service with the feedback business logic
     * @param currentUserService identifies the caller from the JWT
     */
    public FeedbackController(FeedbackService feedbackService, CurrentUserService currentUserService) {
        this.feedbackService = feedbackService;
        this.currentUserService = currentUserService;
    }

    /**
     * Creates a feedback for the logged-in user. The body is validated against
     * the annotations on {@link Feedback} (400 Bad Request if invalid). The
     * user in the body is ignored and replaced by the one from the token, so
     * nobody can send feedback in someone else's name.
     *
     * @param feedback the feedback to create
     * @return 201 Created with the saved feedback
     */
    @PostMapping
    public ResponseEntity<Feedback> addFeedback(@Valid @RequestBody Feedback feedback) {
        feedback.setUser(currentUserService.requireCurrentUser());
        Feedback created = feedbackService.createFeedback(feedback);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    /**
     * Deletes the caller's own feedback and returns the deleted record.
     *
     * @param feedbackId the feedback id
     * @return 200 OK with the deleted feedback; 403 if it is someone else's; 404 if it does not exist
     */
    @DeleteMapping("/{feedbackId}")
    public ResponseEntity<Feedback> deleteFeedback(@PathVariable Long feedbackId) {
        Feedback toDelete = feedbackService.getFeedbackById(feedbackId)
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND_MESSAGE + feedbackId));

        currentUserService.requireOwnerOrAdmin(toDelete.getUser().getUserId());
        feedbackService.deleteFeedback(feedbackId);

        return ResponseEntity.ok(toDelete);
    }

    /**
     * Searches all feedback, one page at a time (admin view). Newest first by default.
     *
     * @param keyword   text to search for, optional
     * @param category  exact category, optional
     * @param sentiment exact sentiment (Positive, Neutral, Negative), optional
     * @param fromDate  first feedback date to include (yyyy-MM-dd), optional
     * @param toDate    last feedback date to include (yyyy-MM-dd), optional
     * @param page      page number, starting at 0
     * @param size      page size, at most 50
     * @param sortBy    field to sort by (date, feedbackId, category, sentiment)
     * @param sortDir   "asc" or "desc"
     * @return 200 OK with one page of feedback
     */
    @GetMapping("/search")
    public ResponseEntity<Page<Feedback>> searchFeedbacks(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String sentiment,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_FIELD) String sortBy,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION) String sortDir) {

        Pageable pageable = PageRequests.of(page, size, sortBy, sortDir,
                SORTABLE_FIELDS, DEFAULT_SORT_FIELD, TIE_BREAKER);
        return ResponseEntity.ok(feedbackService.searchFeedbacks(
                keyword, category, sentiment, fromDate, toDate, pageable));
    }

    /**
     * Searches one user's feedback by keyword, one page at a time ("My Feedback").
     * A user may only read their own list; an admin may read anyone's.
     *
     * @param userId  the user id
     * @param keyword text to search for, optional
     * @param page    page number, starting at 0
     * @param size    page size, at most 50
     * @param sortBy  field to sort by (date, feedbackId, category, sentiment)
     * @param sortDir "asc" or "desc"
     * @return 200 OK with one page of the user's feedback; 403 if it is someone else's list
     */
    @GetMapping("/user/{userId}/search")
    public ResponseEntity<Page<Feedback>> searchUserFeedbacks(
            @PathVariable Long userId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_FIELD) String sortBy,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION) String sortDir) {

        currentUserService.requireOwnerOrAdmin(userId);
        Pageable pageable = PageRequests.of(page, size, sortBy, sortDir,
                SORTABLE_FIELDS, DEFAULT_SORT_FIELD, TIE_BREAKER);
        return ResponseEntity.ok(feedbackService.searchUserFeedbacks(userId, keyword, pageable));
    }
}
