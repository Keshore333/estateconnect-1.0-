package com.estateconnect.app.service;

import static com.estateconnect.app.repository.specification.SearchSpecifications.containsIgnoreCase;
import static com.estateconnect.app.repository.specification.SearchSpecifications.dateBetween;
import static com.estateconnect.app.repository.specification.SearchSpecifications.fieldEquals;

import java.time.LocalDate;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.estateconnect.app.model.Feedback;
import com.estateconnect.app.model.FeedbackAnalysis;
import com.estateconnect.app.repository.FeedbackRepository;
import com.estateconnect.app.repository.specification.SearchSpecifications;

/**
 * Default implementation of {@link FeedbackService}.
 *
 * <p>Saves and reads feedback through {@link FeedbackRepository} and calls
 * {@link AiService} to analyse the sentiment of new feedback. Both lists are
 * paged searches built with JPA Specifications ({@code SearchSpecifications})
 * instead of JPQL strings; every filter, including sentiment and dates, runs
 * in the database before the rows are split into pages.</p>
 */
@Service
public class FeedbackServiceImpl implements FeedbackService {

    private static final Logger LOGGER = LoggerFactory.getLogger(FeedbackServiceImpl.class);

    static final String NEUTRAL = "Neutral";
    static final double NEUTRAL_SCORE = 0.5;

    /** Fields searched by the admin keyword box; the Excel export uses the same ones. */
    static final String[] KEYWORD_FIELDS = {"feedbackText", "sentiment"};

    private final FeedbackRepository feedbackRepo;
    private final AiService aiService;

    /**
     * @param feedbackRepo repository for feedback
     * @param aiService    analyses the sentiment and tags of new feedback
     */
    public FeedbackServiceImpl(FeedbackRepository feedbackRepo, AiService aiService) {
        this.feedbackRepo = feedbackRepo;
        this.aiService = aiService;
    }

    /**
     * {@inheritDoc}
     *
     * <p>If the analysis fails for any reason the feedback is still saved, as
     * Neutral with a score of 0.5: losing the user's feedback would be worse
     * than missing its sentiment. The reason is written to the log.</p>
     */
    @Override
    public Feedback createFeedback(Feedback feedback) {
        if (feedback.getDate() == null) {
            feedback.setDate(LocalDate.now());
        }

        try {
            FeedbackAnalysis analysis = aiService.analyzeFeedback(feedback.getFeedbackText());
            feedback.setSentiment(analysis.getSentiment());
            feedback.setSentimentScore(analysis.getSentimentScore());
            feedback.setAiTags(analysis.getTags() == null ? "" : String.join(",", analysis.getTags()));
        } catch (RuntimeException exception) {
            LOGGER.warn("Feedback analysis failed, saving as Neutral: {}", exception.getMessage());
            feedback.setSentiment(NEUTRAL);
            feedback.setSentimentScore(NEUTRAL_SCORE);
            feedback.setAiTags("");
        }

        return feedbackRepo.save(feedback);
    }

    /** {@inheritDoc} */
    @Override
    public Optional<Feedback> getFeedbackById(Long feedbackId) {
        return feedbackRepo.findById(feedbackId);
    }

    /** {@inheritDoc} */
    @Override
    public void deleteFeedback(Long feedbackId) {
        feedbackRepo.deleteById(feedbackId);
    }

    /** {@inheritDoc} */
    @Override
    public Page<Feedback> searchFeedbacks(String keyword, String category, String sentiment,
                                          LocalDate fromDate, LocalDate toDate, Pageable pageable) {
        Specification<Feedback> filters = Specification
                .where(SearchSpecifications.<Feedback>containsIgnoreCase(keyword, KEYWORD_FIELDS))
                .and(fieldEquals("category", category))
                .and(fieldEquals("sentiment", sentiment))
                .and(dateBetween("date", fromDate, toDate));
        return feedbackRepo.findAll(filters, pageable);
    }

    /** {@inheritDoc} */
    @Override
    public Page<Feedback> searchUserFeedbacks(Long userId, String keyword, Pageable pageable) {
        Specification<Feedback> filters = Specification
                .where(SearchSpecifications.<Feedback>belongsToUser(userId))
                .and(containsIgnoreCase(keyword, "feedbackText"));
        return feedbackRepo.findAll(filters, pageable);
    }
}
