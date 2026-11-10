package com.estateconnect.app.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.estateconnect.app.config.JwtUtils;
import com.estateconnect.app.dto.ForgotPasswordRequest;
import com.estateconnect.app.dto.LoginRequest;
import com.estateconnect.app.dto.LoginResponse;
import com.estateconnect.app.dto.OAuthTokenExchangeRequest;
import com.estateconnect.app.dto.RegisterRequest;
import com.estateconnect.app.dto.ResetPasswordRequest;
import com.estateconnect.app.dto.UserResponse;
import com.estateconnect.app.model.User;
import com.estateconnect.app.service.OAuthLoginCodeService;
import com.estateconnect.app.service.PasswordResetService;
import com.estateconnect.app.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class AuthController {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;

    private final OAuthLoginCodeService
            oAuthLoginCodeService;

    private final JwtUtils jwtUtils;

    private final PasswordResetService passwordResetService;

    public AuthController(
            UserService userService,
            OAuthLoginCodeService oAuthLoginCodeService,
            JwtUtils jwtUtils,
            PasswordResetService passwordResetService) {

        this.userService = userService;

        this.oAuthLoginCodeService =
                oAuthLoginCodeService;

        this.jwtUtils = jwtUtils;

        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid
            @RequestBody
            RegisterRequest request) {

        UserResponse response =
                userService.register(request);

        return new ResponseEntity<>(
                response,
                HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid
            @RequestBody
            LoginRequest request) {

        LoginResponse response =
                userService.login(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/oauth/exchange")
    public ResponseEntity<LoginResponse>
            exchangeOAuthCode(
                    @Valid
                    @RequestBody
                    OAuthTokenExchangeRequest request) {

        User user =
                oAuthLoginCodeService.consumeLoginCode(
                        request.getCode());

        if (user.getUserRole() == null) {
            LOGGER.error(
                    "OAuth token exchange failed because "
                            + "role is missing userId={}",
                    user.getUserId());

            throw new IllegalStateException(
                    "User role is not configured");
        }

        String token =
                jwtUtils.generateToken(
                        user.getEmail(),
                        user.getUserRole().name());

        LoginResponse response =
                new LoginResponse(
                        token,
                        user.getUserId(),
                        user.getUsername(),
                        user.getEmail(),
                        user.getUserRole().name());

        LOGGER.info(
                "OAuth login completed successfully "
                        + "userId={} role={}",
                user.getUserId(),
                user.getUserRole());

        return ResponseEntity.ok(response);
    }

    /*
     * Step 1 of "forgot password".
     * Always answers with the SAME message, whether or not the
     * email is registered, so attackers cannot discover accounts.
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(
            @Valid
            @RequestBody
            ForgotPasswordRequest request) {

        passwordResetService.requestReset(request.getEmail());

        return ResponseEntity.ok(Map.of(
                "message",
                "If an account with that email exists, "
                        + "a password reset link has been sent."));
    }

    /*
     * Step 2: the user opens the link, types a new password,
     * and the token from the link proves they received it.
     */
    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(
            @Valid
            @RequestBody
            ResetPasswordRequest request) {

        passwordResetService.resetPassword(
                request.getToken(),
                request.getNewPassword());

        return ResponseEntity.ok(Map.of(
                "message",
                "Your password has been reset. You can now log in."));
    }
}
