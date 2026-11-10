package com.estateconnect.app.service;

import static com.estateconnect.app.repository.specification.SearchSpecifications.fieldEquals;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import com.estateconnect.app.exceptions.ResourceNotFoundException;
import com.estateconnect.app.model.Property;
import com.estateconnect.app.repository.FeedbackRepository;
import com.estateconnect.app.repository.PropertyInquiryRepo;
import com.estateconnect.app.repository.PropertyRepo;
import com.estateconnect.app.repository.specification.SearchSpecifications;

/**
 * Default implementation of {@link PropertyService}.
 *
 * <p><b>Validation.</b> {@code @Validated} makes Spring check the
 * {@code @Valid} parameters declared on {@link PropertyService} before the
 * method runs, so an invalid property is never persisted (the error becomes
 * 400 Bad Request).</p>
 *
 * <p><b>Caching</b> ({@code properties} cache). The full list is cached under
 * the key {@code 'all'} and single properties under their id. Every write
 * clears the whole cache, because it changes the list and possibly one
 * single entry. A Property has no lazy relations, so a cached instance is
 * safe to return in a later request. Search pages are not cached: they depend
 * on many parameters and are rarely repeated.</p>
 */
@Service
@Validated
public class PropertyServiceImpl implements PropertyService {

    /** Cache name; must match the name registered in {@code CacheConfig}. */
    static final String CACHE_NAME = "properties";
    /** Cache key for the list of all properties (a SpEL string literal). */
    static final String KEY_ALL = "'all'";
    /** Cache key for one property: its id. */
    static final String KEY_ID = "#propertyId";

    static final String NOT_FOUND_MESSAGE = "Property not found with id: ";

    /** Fields searched by the keyword box. */
    private static final String[] KEYWORD_FIELDS = {"title", "location"};

    private static final Logger LOGGER = LoggerFactory.getLogger(PropertyServiceImpl.class);

    private final PropertyRepo propertyRepo;
    private final PropertyInquiryRepo inquiryRepo;
    private final FeedbackRepository feedbackRepo;

    /**
     * @param propertyRepo repository for the {@code property} table
     * @param inquiryRepo  repository for inquiries, cleared when a property is deleted
     * @param feedbackRepo repository for feedback, cleared when a property is deleted
     */
    public PropertyServiceImpl(PropertyRepo propertyRepo, PropertyInquiryRepo inquiryRepo,
                               FeedbackRepository feedbackRepo) {
        this.propertyRepo = propertyRepo;
        this.inquiryRepo = inquiryRepo;
        this.feedbackRepo = feedbackRepo;
    }

    /** {@inheritDoc} */
    @Override
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public Property addProperty(Property property) {
        // Clients may not choose the id: the database's AUTO_INCREMENT assigns it.
        property.setPropertyId(null);
        return propertyRepo.save(property);
    }

    /** {@inheritDoc} */
    @Override
    @Cacheable(value = CACHE_NAME, key = KEY_ID)
    public Property getPropertyById(Long propertyId) {
        return findExisting(propertyId);
    }

    /** {@inheritDoc} */
    @Override
    @Cacheable(value = CACHE_NAME, key = KEY_ALL)
    public List<Property> getAllProperties() {
        return propertyRepo.findAll();
    }

    /** {@inheritDoc} */
    @Override
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public Property updateProperty(Long propertyId, Property property) {
        Property existing = findExisting(propertyId);
        copyNonNullFields(property, existing);
        return propertyRepo.save(existing);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Inquiries and feedback point at their property (foreign key), so they
     * are deleted first; otherwise MySQL refuses to delete the property. All
     * three deletes run in one transaction: if any of them fails, nothing is
     * deleted.</p>
     */
    @Override
    @Transactional
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public Property deleteProperty(Long propertyId) {
        Property existing = findExisting(propertyId);
        int inquiries = inquiryRepo.deleteByPropertyId(propertyId);
        int feedbacks = feedbackRepo.deleteByPropertyId(propertyId);
        propertyRepo.delete(existing);
        LOGGER.info("Property deleted propertyId={} with {} inquiries and {} feedback",
                propertyId, inquiries, feedbacks);
        return existing;
    }

    /** {@inheritDoc} */
    @Override
    public Page<Property> searchProperties(String keyword, String type, String status, Pageable pageable) {
        Specification<Property> filters = Specification
                .where(SearchSpecifications.<Property>containsIgnoreCase(keyword, KEYWORD_FIELDS))
                .and(fieldEquals("type", type))
                .and(fieldEquals("status", status));
        return propertyRepo.findAll(filters, pageable);
    }

    /**
     * Loads a property or throws 404. Called directly (not through the cached
     * {@link #getPropertyById}) so writes always work on fresh database data.
     */
    private Property findExisting(Long propertyId) {
        return propertyRepo.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND_MESSAGE + propertyId));
    }

    /** Copies every non-null field of {@code source} onto {@code target}. */
    private void copyNonNullFields(Property source, Property target) {
        if (source.getTitle() != null) {
            target.setTitle(source.getTitle());
        }
        if (source.getDescription() != null) {
            target.setDescription(source.getDescription());
        }
        if (source.getLocation() != null) {
            target.setLocation(source.getLocation());
        }
        if (source.getPrice() != null) {
            target.setPrice(source.getPrice());
        }
        if (source.getType() != null) {
            target.setType(source.getType());
        }
        if (source.getStatus() != null) {
            target.setStatus(source.getStatus());
        }
    }
}
