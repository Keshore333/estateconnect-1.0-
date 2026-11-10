package com.estateconnect.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.estateconnect.app.model.ErrorLogs;

/**
 * Database access for {@link ErrorLogs}: one row per error handled by
 * {@code GlobalExceptionHandler}, with the message, exception type, endpoint
 * and time.
 *
 * <p>No methods of its own: the handler only needs {@code save}, which
 * {@link JpaRepository} already provides. {@code @Repository} is optional on a
 * Spring Data interface and is kept for consistency with the other
 * repositories.</p>
 */
@Repository
public interface ErrorLogsRepo extends JpaRepository<ErrorLogs, Long> {
}
