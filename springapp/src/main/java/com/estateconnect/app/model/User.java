package com.estateconnect.app.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(
            nullable = false,
            unique = true,
            length = 100
    )
    private String email;

    /*
     * LOCAL users have a BCrypt password.
     * GOOGLE users do not have a local password.
     */
    @JsonIgnore
    @Column
    private String password;

    @Column(
            nullable = false,
            unique = true,
            length = 50
    )
    private String username;

    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 20
    )
    private UserRole userRole;

    @Column(length = 15)
    private String mobileNumber;

    /*
     * Indicates whether the account was created through
     * local registration or Google authentication.
     */
    @Enumerated(EnumType.STRING)
    @Column(
            name = "authentication_provider",
            nullable = false,
            length = 20
    )
    private AuthenticationProvider authenticationProvider;

    /*
     * Stores Google's OpenID Connect "sub" claim.
     *
     * This is null for LOCAL accounts and populated for
     * GOOGLE accounts.
     */
    @Column(
            name = "identity_provider_subject",
            unique = true,
            length = 100
    )
    private String identityProviderSubject;

    public User() {
    }

    public User(
            Long userId,
            String email,
            String password,
            String username,
            UserRole userRole,
            String mobileNumber,
            AuthenticationProvider authenticationProvider,
            String identityProviderSubject) {

        this.userId = userId;
        this.email = email;
        this.password = password;
        this.username = username;
        this.userRole = userRole;
        this.mobileNumber = mobileNumber;
        this.authenticationProvider = authenticationProvider;
        this.identityProviderSubject = identityProviderSubject;
    }

    /*
     * Provides safe defaults if a User entity is created
     * without explicitly assigning a role or provider.
     */
    @PrePersist
    public void applyDefaultValues() {

        if (userRole == null) {
            userRole = UserRole.USER;
        }

        if (authenticationProvider == null) {
            authenticationProvider =
                    AuthenticationProvider.LOCAL;
        }
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public UserRole getUserRole() {
        return userRole;
    }

    public void setUserRole(UserRole userRole) {
        this.userRole = userRole;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public AuthenticationProvider getAuthenticationProvider() {
        return authenticationProvider;
    }

    public void setAuthenticationProvider(
            AuthenticationProvider authenticationProvider) {

        this.authenticationProvider =
                authenticationProvider;
    }

    public String getIdentityProviderSubject() {
        return identityProviderSubject;
    }

    public void setIdentityProviderSubject(
            String identityProviderSubject) {

        this.identityProviderSubject =
                identityProviderSubject;
    }
}