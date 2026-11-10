package com.estateconnect.app.service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.estateconnect.app.model.PropertyInquiry;

/**
 * Business operations for property inquiries.
 *
 * <p>Responsibilities: create, read, update and delete inquiries, and list them
 * page by page with optional filters, in the workflow order (Pending, Resolved,
 * Closed; High, Medium, Low inside each). Implemented by
 * {@link PropertyInquiryServiceImpl}; used by {@code PropertyInquiryController}.</p>
 */
public interface PropertyInquiryService {

    /**
     * Saves a new inquiry. Sets today's date and the Pending status when they
     * are not given.
     *
     * @param propertyInquiry the inquiry to create (its user is set by the caller)
     * @return the saved inquiry with its generated id
     */
    PropertyInquiry addInquiry(PropertyInquiry propertyInquiry);

    /**
     * Finds one inquiry by id.
     *
     * @param inquiryId the inquiry id
     * @return the inquiry
     * @throws com.estateconnect.app.exceptions.ResourceNotFoundException if it does not exist
     */
    PropertyInquiry getInquiryById(Long inquiryId);

    /**
     * Updates an existing inquiry. Only the fields that are sent (not null)
     * are changed.
     *
     * @param inquiryId       the inquiry id
     * @param propertyInquiry the new values
     * @return the updated inquiry
     * @throws com.estateconnect.app.exceptions.ResourceNotFoundException if it does not exist
     */
    PropertyInquiry updateInquiry(Long inquiryId, PropertyInquiry propertyInquiry);

    /**
     * Deletes an inquiry.
     *
     * @param inquiryId the inquiry id
     * @throws com.estateconnect.app.exceptions.ResourceNotFoundException if it does not exist
     */
    void deleteInquiry(Long inquiryId);

    /**
     * Searches all inquiries, one page at a time, in workflow order. Empty
     * filters are ignored.
     *
     * @param keyword  text to find in the message or status, or null
     * @param status   exact status, or null
     * @param priority exact priority, or null
     * @param fromDate first inquiry date to include, or null
     * @param toDate   last inquiry date to include, or null
     * @param pageable page number and page size (no sort: the order is fixed)
     * @return one page of matching inquiries
     */
    Page<PropertyInquiry> searchInquiries(String keyword, String status, String priority,
                                          LocalDate fromDate, LocalDate toDate, Pageable pageable);

    /**
     * Searches one user's inquiries, one page at a time, in workflow order.
     *
     * @param userId   the user id
     * @param keyword  text to find in the message or status, or null
     * @param pageable page number and page size (no sort: the order is fixed)
     * @return one page of the user's matching inquiries
     */
    Page<PropertyInquiry> searchUserInquiries(Long userId, String keyword, Pageable pageable);
}
