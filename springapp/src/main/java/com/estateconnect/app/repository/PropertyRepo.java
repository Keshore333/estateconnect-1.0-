package com.estateconnect.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.estateconnect.app.model.Property;

/**
 * Database access for {@link Property} entities (table {@code property}).
 *
 * <p>No hand-written queries. {@link JpaRepository} provides save, findById,
 * findAll and deleteById. {@link JpaSpecificationExecutor} provides
 * {@code findAll(Specification, Pageable)}, which the search screen uses: the
 * filters are built in Java (see {@code SearchSpecifications}) and Spring Data
 * runs the select for one page plus a {@code count} query for the total, so
 * the database only ever returns the rows of the requested page.</p>
 *
 * <p>The interface has no methods of its own because everything the property
 * module needs is inherited. {@code @Repository} is optional on a Spring Data
 * interface (Spring finds every interface that extends {@code JpaRepository}
 * by itself and creates the implementation at startup); it is kept to mark the
 * data-access layer clearly.</p>
 */
@Repository
public interface PropertyRepo extends JpaRepository<Property, Long>, JpaSpecificationExecutor<Property> {
}
