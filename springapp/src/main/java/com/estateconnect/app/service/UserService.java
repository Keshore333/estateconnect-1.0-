package com.estateconnect.app.service;

import com.estateconnect.app.dto.LoginRequest;
import com.estateconnect.app.dto.LoginResponse;
import com.estateconnect.app.dto.RegisterRequest;
import com.estateconnect.app.dto.UserResponse;

/**
 * Registration and email/password login for local accounts.
 *
 * Google sign-in is handled separately by {@link CustomOidcUserService}.
 */
public interface UserService {

    /**
     * Creates a new local account with the USER role.
     *
     * @param request username, email, mobile number and password (already validated)
     * @return the saved account, without the password
     * @throws com.estateconnect.app.exceptions.DuplicateUserException if the email or username is taken
     */
    UserResponse register(RegisterRequest request);

    /**
     * Checks an email and password and issues a JWT.
     *
     * @param request email and password
     * @return the token plus the user's id, name, email and role
     * @throws com.estateconnect.app.exceptions.InvalidCredentialsException if the email or password
     *         is wrong, or the account signs in with Google
     */
    LoginResponse login(LoginRequest request);
}