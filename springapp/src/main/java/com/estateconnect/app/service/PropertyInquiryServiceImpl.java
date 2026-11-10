package com.estateconnect.app.service;

import static com.estateconnect.app.repository.specification.SearchSpecifications.containsIgnoreCase;
import static com.estateconnect.app.repository.specification.SearchSpecifications.dateBetween;
import static com.estateconnect.app.repository.specification.SearchSpecifications.fieldEquals;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.estateconnect.app.exceptions.ResourceNotFoundException;
import com.estateconnect.app.model.PropertyInquiry;
import com.estateconnect.app.repository.PropertyInquiryRepo;
import com.estateconnect.app.repository.specification.InquirySpecifications;
import com.estateconnect.app.repository.specification.SearchSpecifications;

/**
 * Default implementation of {@link PropertyInquiryService}.
 *
 * <p>Both lists (admin and "My Inquiries") are paged searches built from
 * Specifications, sorted by {@link InquirySpecifications#workflowOrder()}:
 * Pending, Resolved, Closed; High, Medium, Low inside each status; newest
 * first after that. Nothing is cached: every list depends on several filters
 * and a page number, so the same answer is rarely asked for twice.</p>
 */
@Service
public class PropertyInquiryServiceImpl implements PropertyInquiryService {

    static final String DEFAULT_STATUS = "Pending";
    static final String NOT_FOUND_MESSAGE = "Inquiry not found with id: ";

    /** Fields searched by the keyword box; the Excel export uses the same ones. */
    static final String[] KEYWORD_FIELDS = {"message", "status"};

    private final PropertyInquiryRepo propertyInquiryRepo;

    /**
     * @param propertyInquiryRepo repository for the {@code inquiry} table
     */
    public PropertyInquiryServiceImpl(PropertyInquiryRepo propertyInquiryRepo) {
        this.propertyInquiryRepo = propertyInquiryRepo;
    }

    /** {@inheritDoc} */
    @Override
    public PropertyInquiry addInquiry(PropertyInquiry propertyInquiry) {
        if (propertyInquiry.getInquiryDate() == null) {
            propertyInquiry.setInquiryDate(LocalDate.now());
        }
        if (!StringUtils.hasText(propertyInquiry.getStatus())) {
            propertyInquiry.setStatus(DEFAULT_STATUS);
        }
        return propertyInquiryRepo.save(propertyInquiry);
    }

    /** {@inheritDoc} */
    @Override
    public PropertyInquiry getInquiryById(Long inquiryId) {
        return propertyInquiryRepo.findById(inquiryId)
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND_MESSAGE + inquiryId));
    }

    /** {@inheritDoc} */
    @Override
    public PropertyInquiry updateInquiry(Long inquiryId, PropertyInquiry propertyInquiry) {
        PropertyInquiry existing = getInquiryById(inquiryId);

        if (propertyInquiry.getProperty() != null) {
            existing.setProperty(propertyInquiry.getProperty());
        }
        if (StringUtils.hasText(propertyInquiry.getMessage())) {
            existing.setMessage(propertyInquiry.getMessage());
        }
        if (StringUtils.hasText(propertyInquiry.getPriority())) {
            existing.setPriority(propertyInquiry.getPriority());
        }
        if (StringUtils.hasText(propertyInquiry.getStatus())) {
            existing.setStatus(propertyInquiry.getStatus());
        }
        if (StringUtils.hasText(propertyInquiry.getAdminResponse())) {
            existing.setAdminResponse(propertyInquiry.getAdminResponse());
            if (existing.getResponseDate() == null) {
                existing.setResponseDate(LocalDate.now());
            }
        }
        if (propertyInquiry.getResponseDate() != null) {
            existing.setResponseDate(propertyInquiry.getResponseDate());
        }
        if (StringUtils.hasText(propertyInquiry.getContactDetails())) {
            existing.setContactDetails(propertyInquiry.getContactDetails());
        }

        return propertyInquiryRepo.save(existing);
    }

    /** {@inheritDoc} */
    @Override
    public void deleteInquiry(Long inquiryId) {
        getInquiryById(inquiryId);
        propertyInquiryRepo.deleteById(inquiryId);
    }

    /** {@inheritDoc} */
    @Override
    public Page<PropertyInquiry> searchInquiries(String keyword, String status, String priority,
                                                 LocalDate fromDate, LocalDate toDate, Pageable pageable) {
        Specification<PropertyInquiry> filters = Specification
                .where(SearchSpecifications.<PropertyInquiry>containsIgnoreCase(keyword, KEYWORD_FIELDS))
                .and(fieldEquals("status", status))
                .and(fieldEquals("priority", priority))
                .and(dateBetween("inquiryDate", fromDate, toDate))
                .and(InquirySpecifications.workflowOrder());
        return propertyInquiryRepo.findAll(filters, pageable);
    }

    /** {@inheritDoc} */
    @Override
    public Page<PropertyInquiry> searchUserInquiries(Long userId, String keyword, Pageable pageable) {
        Specification<PropertyInquiry> filters = Specification
                .where(SearchSpecifications.<PropertyInquiry>belongsToUser(userId))
                .and(containsIgnoreCase(keyword, KEYWORD_FIELDS))
                .and(InquirySpecifications.workflowOrder());
        return propertyInquiryRepo.findAll(filters, pageable);
    }
}
