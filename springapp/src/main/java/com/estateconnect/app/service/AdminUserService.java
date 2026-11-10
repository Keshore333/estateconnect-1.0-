package com.estateconnect.app.service;

import java.util.List;

import com.estateconnect.app.dto.RegisterRequest;
import com.estateconnect.app.dto.UserResponse;

/**
 * Business logic for administrator user management:
 * listing users, creating new admins and promoting existing users.
 */
public interface AdminUserService {

    /**
     * Returns every user in a safe form (no password).
     *
     * @return all users as {@link UserResponse}
     */
    List<UserResponse> getAllUsers();

    /**
     * Creates a new user with the ADMIN role.
     *
     * @param request username, email, mobile number and password
     * @return the created admin (no password)
     * @throws IllegalArgumentException if a field is missing or invalid (400)
     * @throws com.estateconnect.app.exceptions.DuplicateUserException
     *         if the email or username is already taken (409)
     */
    UserResponse createAdmin(RegisterRequest request);

    /**
     * Gives an existing user the ADMIN role.
     *
     * @param userId id of the user to promote
     * @return the updated user (no password)
     * @throws com.estateconnect.app.exceptions.ResourceNotFoundException
     *         if no user has this id (404)
     * @throws com.estateconnect.app.exceptions.DuplicateUserException
     *         if the user is already an admin (409)
     */
    UserResponse promoteToAdmin(Long userId);
}
