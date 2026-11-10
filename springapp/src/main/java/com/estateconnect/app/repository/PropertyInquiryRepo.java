package com.estateconnect.app.repository;

import java.util.Collection;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.estateconnect.app.model.PropertyInquiry;

/**
 * Database access for {@link PropertyInquiry} entities (table {@code inquiry}).
 *
 * <p>No hand-written queries: the Specification-based {@code findAll} for the
 * lists and two derived count queries (Spring Data builds them from the method
 * name) for the admin dashboard. The list read loads the related user and
 * property in the same query ({@link EntityGraph}), so returning a page as
 * JSON does not trigger one extra query per row (the "N+1" problem).</p>
 *
 * <p>Annotations: {@code @EntityGraph(attributePaths = ...)} names the
 * relations to load with a JOIN; {@code @Override} redeclares an inherited
 * method only to add that annotation; {@code @Repository} is optional on a
 * Spring Data interface and is kept to mark the data-access layer.</p>
 */
@Repository
public interface PropertyInquiryRepo
        extends JpaRepository<PropertyInquiry, Long>, JpaSpecificationExecutor<PropertyInquiry> {

    /**
     * Returns one page of inquiries matching the filters, with user and property loaded.
     *
     * @param spec     the filters (keyword, status, priority, dates, user) and the sort order
     * @param pageable page number and page size
     * @return one page of matching inquiries
     */
    @Override
    @EntityGraph(attributePaths = {"user", "property"})
    Page<PropertyInquiry> findAll(Specification<PropertyInquiry> spec, Pageable pageable);

    /**
     * Derived count: {@code SELECT COUNT(*) ... WHERE status NOT IN (?)}.
     *
     * @param statuses statuses to leave out, e.g. Resolved and Closed
     * @return the number of inquiries with any other status
     */
    long countByStatusNotIn(Collection<String> statuses);

    /**
     * Derived count: {@code SELECT COUNT(*) ... WHERE priority = ?}.
     *
     * @param priority Low, Medium or High
     * @return the number of inquiries with that priority
     */
    long countByPriority(String priority);

    /**
     * Deletes every inquiry about one property, in a single DELETE statement.
     * Used before deleting the property itself, because each inquiry points
     * at its property (foreign key) and MySQL would otherwise refuse.
     *
     * @param propertyId the property whose inquiries are removed
     * @return how many inquiries were deleted
     */
    @Modifying
    @Query("DELETE FROM PropertyInquiry i WHERE i.property.propertyId = :propertyId")
    int deleteByPropertyId(@Param("propertyId") Long propertyId);
}
