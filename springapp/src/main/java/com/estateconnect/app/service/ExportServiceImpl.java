package com.estateconnect.app.service;

import static com.estateconnect.app.repository.specification.SearchSpecifications.dateBetween;
import static com.estateconnect.app.repository.specification.SearchSpecifications.fieldEquals;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.estateconnect.app.model.Feedback;
import com.estateconnect.app.model.Property;
import com.estateconnect.app.model.PropertyInquiry;
import com.estateconnect.app.model.User;
import com.estateconnect.app.repository.FeedbackRepository;
import com.estateconnect.app.repository.PropertyInquiryRepo;
import com.estateconnect.app.repository.PropertyRepo;
import com.estateconnect.app.repository.specification.InquirySpecifications;
import com.estateconnect.app.repository.specification.SearchSpecifications;
import com.estateconnect.app.util.ExcelExporter;

/**
 * Default implementation of {@link ExportService}.
 *
 * <p>Reads through the existing repositories with the same
 * {@link SearchSpecifications} filters (and, for inquiries, the same
 * {@link InquirySpecifications#workflowOrder()}) the screens use. It asks for
 * one page of up to {@link #MAX_EXPORT_ROWS} rows instead of calling a plain
 * {@code findAll}: that reuses the repositories' paged {@code findAll}, which
 * already loads user and property in the same query (no "N+1" queries), and it
 * puts a hard limit on the size of the file. {@link ExcelExporter} then writes
 * the rows into an {@code .xlsx} workbook.</p>
 */
@Service
@Transactional(readOnly = true)
public class ExportServiceImpl implements ExportService {

    /**
     * Fields searched by the keyword box on each page. These must match the
     * search methods in PropertyServiceImpl, PropertyInquiryServiceImpl and
     * FeedbackServiceImpl, so the export returns the same rows as the screen.
     */
    private static final String[] PROPERTY_KEYWORD_FIELDS = {"title", "location"};
    private static final String[] INQUIRY_KEYWORD_FIELDS = PropertyInquiryServiceImpl.KEYWORD_FIELDS;
    private static final String[] FEEDBACK_KEYWORD_FIELDS = FeedbackServiceImpl.KEYWORD_FIELDS;

    /** Column titles of each sheet, in column order. */
    private static final List<String> PROPERTY_HEADERS = Arrays.asList(
            "ID", "Title", "Description", "Location", "Price", "Type", "Status");
    private static final List<String> INQUIRY_HEADERS = Arrays.asList(
            "ID", "User", "User Email", "User Mobile", "Property", "Message", "Priority", "Status",
            "Inquiry Date", "Admin Response", "Response Date", "Contact Details");
    private static final List<String> FEEDBACK_HEADERS = Arrays.asList(
            "ID", "User", "User Email", "Property", "Category", "Feedback", "Date",
            "Sentiment", "Sentiment Score", "AI Tags");

    private final PropertyRepo propertyRepo;
    private final PropertyInquiryRepo inquiryRepo;
    private final FeedbackRepository feedbackRepository;

    /**
     * @param propertyRepo       repository for properties
     * @param inquiryRepo        repository for inquiries
     * @param feedbackRepository repository for feedback
     */
    public ExportServiceImpl(PropertyRepo propertyRepo, PropertyInquiryRepo inquiryRepo,
            FeedbackRepository feedbackRepository) {
        this.propertyRepo = propertyRepo;
        this.inquiryRepo = inquiryRepo;
        this.feedbackRepository = feedbackRepository;
    }

    /** {@inheritDoc} */
    @Override
    public byte[] exportProperties(String keyword, String type, String status) {
        Specification<Property> filters = Specification
                .where(SearchSpecifications.<Property>containsIgnoreCase(keyword, PROPERTY_KEYWORD_FIELDS))
                .and(fieldEquals("type", type))
                .and(fieldEquals("status", status));

        List<List<Object>> rows = propertyRepo.findAll(filters, firstRows(Sort.by(Sort.Direction.DESC, "propertyId")))
                .stream()
                .map(p -> Arrays.<Object>asList(p.getPropertyId(), p.getTitle(), p.getDescription(),
                        p.getLocation(), p.getPrice(), p.getType(), p.getStatus()))
                .toList();
        return ExcelExporter.toXlsx("Properties", PROPERTY_HEADERS, rows);
    }

    /** {@inheritDoc} */
    @Override
    public byte[] exportInquiries(String keyword, String status, String priority,
                                  LocalDate fromDate, LocalDate toDate) {
        Specification<PropertyInquiry> filters = Specification
                .where(SearchSpecifications.<PropertyInquiry>containsIgnoreCase(keyword, INQUIRY_KEYWORD_FIELDS))
                .and(fieldEquals("status", status))
                .and(fieldEquals("priority", priority))
                .and(dateBetween("inquiryDate", fromDate, toDate))
                .and(InquirySpecifications.workflowOrder());

        List<List<Object>> rows = inquiryRepo.findAll(filters, firstRows(Sort.unsorted())).stream()
                .map(i -> Arrays.<Object>asList(i.getInquiryId(), username(i.getUser()), email(i.getUser()),
                        mobile(i.getUser()), title(i.getProperty()), i.getMessage(), i.getPriority(),
                        i.getStatus(), i.getInquiryDate(), i.getAdminResponse(),
                        i.getResponseDate(), i.getContactDetails()))
                .toList();
        return ExcelExporter.toXlsx("Inquiries", INQUIRY_HEADERS, rows);
    }

    /** {@inheritDoc} */
    @Override
    public byte[] exportFeedback(String keyword, String category, String sentiment,
                                 LocalDate fromDate, LocalDate toDate) {
        Specification<Feedback> filters = Specification
                .where(SearchSpecifications.<Feedback>containsIgnoreCase(keyword, FEEDBACK_KEYWORD_FIELDS))
                .and(fieldEquals("category", category))
                .and(fieldEquals("sentiment", sentiment))
                .and(dateBetween("date", fromDate, toDate));

        Sort newestFirst = Sort.by(Sort.Direction.DESC, "date").and(Sort.by(Sort.Direction.DESC, "feedbackId"));
        List<List<Object>> rows = feedbackRepository.findAll(filters, firstRows(newestFirst)).stream()
                .map(f -> Arrays.<Object>asList(f.getFeedbackId(), username(f.getUser()), email(f.getUser()),
                        title(f.getProperty()), f.getCategory(), f.getFeedbackText(), f.getDate(),
                        f.getSentiment(), f.getSentimentScore(), f.getAiTags()))
                .toList();
        return ExcelExporter.toXlsx("Feedback", FEEDBACK_HEADERS, rows);
    }

    /** The first {@link #MAX_EXPORT_ROWS} rows in the given order. */
    private static Pageable firstRows(Sort sort) {
        return PageRequest.of(0, MAX_EXPORT_ROWS, sort);
    }

    /**
     * @param user the related user, may be null
     * @return the username, or null (an empty cell) when there is no user
     */
    private static String username(User user) {
        return user == null ? null : user.getUsername();
    }

    /**
     * @param user the related user, may be null
     * @return the email, or null (an empty cell) when there is no user
     */
    private static String email(User user) {
        return user == null ? null : user.getEmail();
    }

    /**
     * @param user the related user, may be null
     * @return the mobile number, or null (an empty cell) when there is none
     */
    private static String mobile(User user) {
        return user == null ? null : user.getMobileNumber();
    }

    /**
     * @param property the related property, may be null (feedback need not name one)
     * @return the property title, or null (an empty cell) when there is no property
     */
    private static String title(Property property) {
        return property == null ? null : property.getTitle();
    }
}
