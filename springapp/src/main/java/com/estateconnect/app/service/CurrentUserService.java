package com.estateconnect.app.service;

import com.estateconnect.app.model.User;

/**
 * Answers "who is calling?" for the request being handled.
 *
 * <p>The identity comes from the JWT that {@code JwtAuthenticationFilter}
 * verified and stored in the security context, never from the request body or
 * the URL. Controllers use it to stop a user from acting in someone else's
 * name: sending feedback or an inquiry as another user, reading another user's
 * list, or deleting another user's feedback.</p>
 */
public interface CurrentUserService {

    /**
     * @return the logged-in user, loaded from the database
     * @throws org.springframework.security.access.AccessDeniedException if no
     *         user is logged in or the account no longer exists (403)
     */
    User requireCurrentUser();

    /**
     * @return true when the logged-in user has the ADMIN role
     */
    boolean isAdmin();

    /**
     * Allows the call only for an admin or for the user the data belongs to.
     *
     * @param ownerId id of the user who owns the data
     * @throws org.springframework.security.access.AccessDeniedException if the
     *         caller is neither an admin nor that user (403)
     */
    void requireOwnerOrAdmin(Long ownerId);
}
