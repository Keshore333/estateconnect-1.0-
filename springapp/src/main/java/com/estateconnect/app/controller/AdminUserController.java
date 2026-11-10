package com.estateconnect.app.controller;

import jakarta.validation.Valid;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.estateconnect.app.dto.RegisterRequest;
import com.estateconnect.app.dto.UserResponse;
import com.estateconnect.app.service.AdminUserService;

/**
 * REST endpoints for administrator user management.
 *
 * <p>All endpoints are under {@code /api/admin/users}, which
 * {@code SecurityConfig} restricts to {@code ROLE_ADMIN}. This controller
 * only handles HTTP (paths, request bodies, status codes). Validation,
 * database access and business rules live in {@link AdminUserService}.
 * Errors are thrown by the service and translated into HTTP responses
 * by {@code GlobalExceptionHandler}.</p>
 */
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    /**
     * Constructor injection: the dependency is final, required, and easy
     * to replace with a mock in tests.
     *
     * @param adminUserService service with the admin user-management logic
     */
    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    /**
     * Lists all users (without passwords).
     *
     * @return 200 OK with the list of users
     */
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(adminUserService.getAllUsers());
    }

    /**
     * Creates a new administrator account.
     *
     * @param request username, email, mobile number and password
     * @return 201 Created with the new admin; 400 if invalid; 409 if the
     *         email or username is taken
     */
    @PostMapping
    public ResponseEntity<UserResponse> createAdmin(@Valid @RequestBody RegisterRequest request) {
        return new ResponseEntity<>(
                adminUserService.createAdmin(request),
                HttpStatus.CREATED);
    }

    /**
     * Promotes an existing user to administrator.
     *
     * @param userId id of the user to promote
     * @return 200 OK with the updated user; 404 if the user doesn't exist;
     *         409 if the user is already an admin
     */
    @PatchMapping("/{userId}/promote")
    public ResponseEntity<UserResponse> promoteToAdmin(@PathVariable Long userId) {
        return ResponseEntity.ok(adminUserService.promoteToAdmin(userId));
    }
}
