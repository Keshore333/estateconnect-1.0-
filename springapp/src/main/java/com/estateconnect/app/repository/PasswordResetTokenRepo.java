package com.estateconnect.app.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import com.estateconnect.app.model.PasswordResetToken;
import com.estateconnect.app.model.User;

import jakarta.persistence.LockModeType;

/**
 * Database access for password reset tokens. Derived queries only: Spring
 * Data builds each query from the method name.
 */
@Repository
public interface PasswordResetTokenRepo
        extends JpaRepository<PasswordResetToken, Long> {

    /**
     * {@code WHERE tokenHash = ?}, loading the user in the same query and
     * LOCKING the row until the transaction ends ({@code SELECT ... FOR UPDATE}).
     * If the same link is submitted twice at the same moment, the second request
     * waits, then sees the token is already used. This prevents a double reset.
     * ("WithUser" is only a readable label; Spring Data ignores it.)
     *
     * @param tokenHash SHA-256 hash of the token from the link
     * @return the token, if it exists
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = "user")
    Optional<PasswordResetToken> findWithUserByTokenHash(String tokenHash);

    /**
     * {@code WHERE user = ? AND usedAt IS NULL}: the user's links that can
     * still be used. The service marks them as used so only one link works.
     *
     * @param user the account
     * @return the user's unused tokens
     */
    List<PasswordResetToken> findByUserAndUsedAtIsNull(User user);
}
