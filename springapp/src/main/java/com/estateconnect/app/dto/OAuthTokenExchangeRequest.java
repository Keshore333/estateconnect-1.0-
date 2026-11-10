package com.estateconnect.app.dto;

import jakarta.validation.constraints.NotBlank;

public class OAuthTokenExchangeRequest {

    @NotBlank(message = "OAuth login code is required")
    private String code;

    public OAuthTokenExchangeRequest() {
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}