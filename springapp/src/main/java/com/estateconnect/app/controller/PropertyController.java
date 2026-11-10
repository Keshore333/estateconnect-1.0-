package com.estateconnect.app.controller;

import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.estateconnect.app.model.Property;
import com.estateconnect.app.service.PropertyService;
import com.estateconnect.app.util.PageRequests;

import jakarta.validation.Valid;

/**
 * REST endpoints for property listings, under {@code /api/properties}.
 *
 * <p>Admins create, update and delete properties; logged-in users list and
 * search them (rules per endpoint are in {@code SecurityConfig}). The
 * controller only handles HTTP: input is validated with {@code @Valid}, the
 * work is done by {@link PropertyService}, and "not found" is thrown by the
 * service and turned into 404 by {@code GlobalExceptionHandler}.</p>
 */
@RestController
@RequestMapping("/api/properties")
public class PropertyController {

    private static final String DEFAULT_PAGE = "0";
    private static final String DEFAULT_PAGE_SIZE = "10";
    private static final String DEFAULT_SORT_FIELD = "propertyId";
    private static final String DEFAULT_SORT_DIRECTION = "desc";

    /** Fields a client may sort the search results by. */
    private static final Set<String> SORTABLE_FIELDS =
            Set.of("propertyId", "title", "location", "price", "type", "status");

    private final PropertyService propertyService;

    /**
     * @param propertyService service with the property business logic
     */
    public PropertyController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    /**
     * Creates a property (admin).
     *
     * @param property the property to create
     * @return 201 Created with the saved property; 400 if the input is invalid
     */
    @PostMapping
    public ResponseEntity<Property> addProperty(@Valid @RequestBody Property property) {
        return new ResponseEntity<>(propertyService.addProperty(property), HttpStatus.CREATED);
    }

    /**
     * Returns one property.
     *
     * @param propertyId the property id
     * @return 200 OK with the property; 404 if it does not exist
     */
    @GetMapping("/{propertyId}")
    public ResponseEntity<Property> getPropertyById(@PathVariable Long propertyId) {
        return ResponseEntity.ok(propertyService.getPropertyById(propertyId));
    }

    /**
     * Returns every property.
     *
     * @return 200 OK with the list
     */
    @GetMapping
    public ResponseEntity<List<Property>> getAllProperties() {
        return ResponseEntity.ok(propertyService.getAllProperties());
    }

    /**
     * Updates a property (admin).
     *
     * @param propertyId the property id
     * @param property   the new values
     * @return 200 OK with the updated property; 400 if invalid; 404 if not found
     */
    @PutMapping("/{propertyId}")
    public ResponseEntity<Property> updateProperty(
            @PathVariable Long propertyId,
            @Valid @RequestBody Property property) {
        return ResponseEntity.ok(propertyService.updateProperty(propertyId, property));
    }

    /**
     * Deletes a property (admin) and returns the deleted record.
     *
     * @param propertyId the property id
     * @return 200 OK with the deleted property; 404 if not found
     */
    @DeleteMapping("/{propertyId}")
    public ResponseEntity<Property> deleteProperty(@PathVariable Long propertyId) {
        return ResponseEntity.ok(propertyService.deleteProperty(propertyId));
    }

    /**
     * Searches properties one page at a time. The database returns only the
     * requested page; the response also contains totalElements and totalPages.
     *
     * @param keyword text to find in the title or location, optional
     * @param type    Residential or Commercial, optional
     * @param status  Available or Sold, optional
     * @param page    page number, starting at 0
     * @param size    page size (at most {@value PageRequests#MAX_PAGE_SIZE})
     * @param sortBy  field to sort by
     * @param sortDir "asc" or "desc"
     * @return 200 OK with one page of properties
     */
    @GetMapping("/search")
    public ResponseEntity<Page<Property>> searchProperties(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = DEFAULT_SORT_FIELD) String sortBy,
            @RequestParam(defaultValue = DEFAULT_SORT_DIRECTION) String sortDir) {

        return ResponseEntity.ok(propertyService.searchProperties(keyword, type, status,
                PageRequests.of(page, size, sortBy, sortDir, SORTABLE_FIELDS, DEFAULT_SORT_FIELD)));
    }
}
