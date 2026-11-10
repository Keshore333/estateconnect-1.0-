package com.estateconnect.app.repository;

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

import com.estateconnect.app.model.Feedback;

/**
 * Database access for {@link Feedback} entities.
 *
 * <p>No hand-written queries. {@link JpaRepository} provides the standard CRUD
 * methods and {@code count()}; both feedback lists use
 * {@code findAll(Specification, Pageable)} from {@link JpaSpecificationExecutor}.
 * That read loads the related {@code user} and {@code property} in the same
 * query ({@link EntityGraph}), so returning feedback as JSON does not trigger
 * one extra query per row (the "N+1" problem).</p>
 */
@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long>, JpaSpecificationExecutor<Feedback> {

    /**
     * One page of feedback matching the filters, with user and property loaded.
     *
     * @param spec     the filters (keyword, category, sentiment, dates, user)
     * @param pageable page number, page size and sort order
     * @return one page of matching feedback
     */
    @Override
    @EntityGraph(attributePaths = {"user", "property"})
    Page<Feedback> findAll(Specification<Feedback> spec, Pageable pageable);

    /**
     * Deletes every feedback about one property, in a single DELETE statement.
     * Used before deleting the property itself (foreign key).
     *
     * @param propertyId the property whose feedback is removed
     * @return how many feedback rows were deleted
     */
    @Modifying
    @Query("DELETE FROM Feedback f WHERE f.property.propertyId = :propertyId")
    int deleteByPropertyId(@Param("propertyId") Long propertyId);
}
