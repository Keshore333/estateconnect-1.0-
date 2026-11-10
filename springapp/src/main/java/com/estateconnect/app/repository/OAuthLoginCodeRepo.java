package com.estateconnect.app.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import com.estateconnect.app.model.OAuthLoginCode;

import jakarta.persistence.LockModeType;

/**
 * Database access for one-time Google login codes. Derived query only.
 */
@Repository
public interface OAuthLoginCodeRepo
        extends JpaRepository<OAuthLoginCode, Long> {

    /**
     * {@code WHERE codeHash = ?}, loading the user and locking the row so the
     * same code cannot be exchanged twice at the same moment.
     *
     * @param codeHash hash of the one-time code
     * @return the code, if it exists
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = "user")
    Optional<OAuthLoginCode> findWithUserByCodeHash(String codeHash);
}
