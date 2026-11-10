package com.estateconnect.app.service;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.estateconnect.app.model.Feedback;

/**
 * Business operations for user feedback.
 *
 * <p>Responsibilities: create feedback (including the automatic AI sentiment
 * analysis), read one feedback, delete feedback, and list feedback page by
 * page with filters. Implemented by {@link FeedbackServiceImpl}; used by
 * {@code FeedbackController}.</p>
 */
public interface FeedbackService {

    /**
     * Saves a new feedback. Sets today's date if none is given and fills in
     * sentiment, sentiment score and tags from the AI analysis.
     *
     * @param feedback the feedback to create (its user is set by the caller)
     * @return the saved feedback with its generated id
     */
    Feedback createFeedback(Feedback feedback);

    /**
     * Finds one feedback by id.
     *
     * @param feedbackId the feedback id
     * @return the feedback, or an empty Optional if it does not exist
     */
    Optional<Feedback> getFeedbackById(Long feedbackId);

    /**
     * Deletes a feedback by id.
     *
     * @param feedbackId the feedback id
     */
    void deleteFeedback(Long feedbackId);

    /**
     * Searches all feedback, one page at a time (admin view). Empty filters
     * are ignored.
     *
     * @param keyword   text to search for, or null
     * @param category  exact category, or null
     * @param sentiment exact sentiment (Positive, Neutral, Negative), or null
     * @param fromDate  first feedback date to include, or null
     * @param toDate    last feedback date to include, or null
     * @param pageable  page number, page size and sort order
     * @return one page of matching feedback
     */
    Page<Feedback> searchFeedbacks(String keyword, String category, String sentiment,
                                   LocalDate fromDate, LocalDate toDate, Pageable pageable);

    /**
     * Searches one user's feedback by keyword, one page at a time.
     *
     * @param userId   the user id
     * @param keyword  text to search for, or null
     * @param pageable page number, page size and sort order
     * @return one page of the user's matching feedback
     */
    Page<Feedback> searchUserFeedbacks(Long userId, String keyword, Pageable pageable);
}
