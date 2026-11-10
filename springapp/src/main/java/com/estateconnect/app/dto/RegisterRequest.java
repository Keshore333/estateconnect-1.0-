package com.estateconnect.app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import static com.estateconnect.app.validation.ValidationRules.*;

public class RegisterRequest {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50,
            message = "Username must be between 3 and 50 characters")
    @Pattern(regexp = USERNAME_PATTERN,
            message = "Username can contain only letters, numbers, spaces and underscores")
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Please enter a valid email")
    @Pattern(regexp = EMAIL_PATTERN, message = "Please enter a valid email")
    @Size(max = EMAIL_MAX, message = "Email must be at most 100 characters")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 20,
            message = "Password must be between 8 and 20 characters")
    @Pattern(regexp = PASSWORD_PATTERN,
            message = "Password must contain at least one letter and one number, and no spaces")
    private String password;
    
    @NotBlank(message = "Mobile number is required")
    @Pattern(
            regexp = "^[0-9]{10}$",
            message = "Mobile number must contain exactly 10 digits"
    )
    private String mobileNumber;

    // @NotBlank(message = "Role is required")
    // private String userRole;

    public RegisterRequest() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    // public String getUserRole() {
    //     return userRole;
    // }

    // public void setUserRole(String userRole) {
    //     this.userRole = userRole;
    // }
}