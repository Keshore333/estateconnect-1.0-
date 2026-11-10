package com.estateconnect.app.dto;

public class LoginResponse {

    private String token;
    private Long userId;
    private String username;
    private String email;
    private String userRole;

    public LoginResponse() {
    }

    public LoginResponse(
            String token,
            Long userId,
            String username,
            String email,
            String userRole) {

        this.token = token;
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.userRole = userRole;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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

    public String getUserRole() {
        return userRole;
    }

    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }
}