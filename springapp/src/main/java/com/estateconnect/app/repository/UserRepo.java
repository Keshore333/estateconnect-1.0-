package com.estateconnect.app.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.estateconnect.app.model.User;

/**
 * Database access for {@link User} accounts (table {@code users}).
 *
 * <p>{@link JpaRepository} provides save, findById, findAll and deleteById.
 * The methods below are <b>derived queries</b>: there is no SQL or JPQL here;
 * Spring Data reads the method name and builds the query, e.g.
 * {@code findByEmail} becomes {@code WHERE email = ?} and
 * {@code existsByEmail} becomes a {@code SELECT COUNT} style check.</p>
 *
 * <p>{@code @Repository} is optional on a Spring Data interface (Spring finds
 * every interface that extends {@code JpaRepository} by itself). It is kept to
 * mark the data-access layer clearly, consistently with the other repositories.</p>
 */
@Repository
public interface UserRepo extends JpaRepository<User, Long> {

    /**
     * Finds the account with this email, used at login.
     *
     * @param email the email address
     * @return the user, or an empty Optional when no account uses this email
     */
    Optional<User> findByEmail(String email);

    /**
     * Finds the account linked to a Google sign-in.
     *
     * @param identityProviderSubject Google's permanent id for the person ("sub" claim)
     * @return the user, or an empty Optional when this Google account was never linked
     */
    Optional<User> findByIdentityProviderSubject(String identityProviderSubject);

    /**
     * Checks whether an email is already registered, used at sign-up.
     *
     * @param email the email address
     * @return true when an account already uses it
     */
    boolean existsByEmail(String email);

    /**
     * Checks whether a username is already taken, used at sign-up.
     *
     * @param username the username
     * @return true when an account already uses it
     */
    boolean existsByUsername(String username);
}
