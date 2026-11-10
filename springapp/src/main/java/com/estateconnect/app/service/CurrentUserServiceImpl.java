package com.estateconnect.app.service;

import java.util.Objects;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.estateconnect.app.model.User;
import com.estateconnect.app.repository.UserRepo;

/**
 * Default implementation of {@link CurrentUserService}.
 *
 * <p>Reads the {@link Authentication} that {@code JwtAuthenticationFilter} put
 * into {@link SecurityContextHolder}: its name is the email from the token and
 * its authorities hold the role ({@code ROLE_ADMIN} or {@code ROLE_USER}). A
 * failed check throws {@link AccessDeniedException}, which
 * {@code GlobalExceptionHandler} turns into 403 Forbidden.</p>
 */
@Service
public class CurrentUserServiceImpl implements CurrentUserService {

    static final String ADMIN_AUTHORITY = "ROLE_ADMIN";
    static final String NOT_LOGGED_IN_MESSAGE = "You must be logged in.";
    static final String NOT_YOURS_MESSAGE = "You can only access your own data.";

    private final UserRepo userRepo;

    /**
     * @param userRepo used to load the logged-in user by the email in the token
     */
    public CurrentUserServiceImpl(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    /** {@inheritDoc} */
    @Override
    public User requireCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException(NOT_LOGGED_IN_MESSAGE);
        }
        return userRepo.findByEmail(authentication.getName())
                .orElseThrow(() -> new AccessDeniedException(NOT_LOGGED_IN_MESSAGE));
    }

    /** {@inheritDoc} */
    @Override
    public boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null
                && authentication.getAuthorities().stream()
                        .anyMatch(authority -> ADMIN_AUTHORITY.equals(authority.getAuthority()));
    }

    /** {@inheritDoc} */
    @Override
    public void requireOwnerOrAdmin(Long ownerId) {
        if (isAdmin()) {
            return;
        }
        User currentUser = requireCurrentUser();
        if (!Objects.equals(currentUser.getUserId(), ownerId)) {
            throw new AccessDeniedException(NOT_YOURS_MESSAGE);
        }
    }
}
