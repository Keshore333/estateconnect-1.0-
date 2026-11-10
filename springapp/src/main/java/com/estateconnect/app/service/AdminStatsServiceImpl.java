package com.estateconnect.app.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.estateconnect.app.dto.AdminStatsResponse;
import com.estateconnect.app.repository.FeedbackRepository;
import com.estateconnect.app.repository.PropertyInquiryRepo;
import com.estateconnect.app.repository.PropertyRepo;

/**
 * Default implementation of {@link AdminStatsService}.
 *
 * <p>Every number is a {@code SELECT COUNT(*)} run by the database:
 * {@code count()} comes from {@code JpaRepository}, the others are derived
 * queries in {@link PropertyInquiryRepo}. Before this, the Control Panel
 * downloaded every property, inquiry and feedback and counted them in the
 * browser, which became slow once there were thousands of rows.</p>
 */
@Service
@Transactional(readOnly = true)
public class AdminStatsServiceImpl implements AdminStatsService {

    /** An inquiry with one of these statuses no longer needs work. */
    static final List<String> FINISHED_STATUSES = List.of("Resolved", "Closed");
    static final String HIGH_PRIORITY = "High";

    private final PropertyRepo propertyRepo;
    private final PropertyInquiryRepo inquiryRepo;
    private final FeedbackRepository feedbackRepository;

    /**
     * @param propertyRepo       repository for properties
     * @param inquiryRepo        repository for inquiries
     * @param feedbackRepository repository for feedback
     */
    public AdminStatsServiceImpl(PropertyRepo propertyRepo, PropertyInquiryRepo inquiryRepo,
                                 FeedbackRepository feedbackRepository) {
        this.propertyRepo = propertyRepo;
        this.inquiryRepo = inquiryRepo;
        this.feedbackRepository = feedbackRepository;
    }

    /** {@inheritDoc} */
    @Override
    public AdminStatsResponse getStats() {
        return new AdminStatsResponse(
                propertyRepo.count(),
                inquiryRepo.count(),
                feedbackRepository.count(),
                inquiryRepo.countByStatusNotIn(FINISHED_STATUSES),
                inquiryRepo.countByPriority(HIGH_PRIORITY));
    }
}
