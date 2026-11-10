package com.estateconnect.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import static com.estateconnect.app.validation.ValidationRules.*;

public class ResetPasswordRequest {

    @NotBlank(message = "Reset token is required")
    private String token;

    // Same rule as registration: 8 to 20 characters, a letter and a number.
    @NotBlank(message = "New password is required")
    @Size(min = 8, max = 20,
            message = "Password must be between 8 and 20 characters")
    @Pattern(regexp = PASSWORD_PATTERN,
            message = "Password must contain at least one letter and one number, and no spaces")
    private String newPassword;

    public ResetPasswordRequest() {
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}
