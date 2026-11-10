package com.estateconnect.app.dto;
//used after registration
public class UserResponse {

    private Long userId;
    private String username;
    private String email;
    private String userRole;
    private String mobileNumber;

    public UserResponse() {
    }

    public UserResponse(
            Long userId,
            String username,
            String email,
            String userRole,
            String mobileNumber) {

        this.userId = userId;
        this.username = username;
        this.email = email;
        this.userRole = userRole;
        this.mobileNumber = mobileNumber;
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

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }
}