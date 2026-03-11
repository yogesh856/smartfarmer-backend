package com.smartfarmer.dto;

import jakarta.validation.constraints.NotBlank;

public class UpdateFcmTokenRequest {
    @NotBlank
    private String fcmToken;

    public String getFcmToken() {
        return fcmToken;
    }

    public void setFcmToken(String fcmToken) {
        this.fcmToken = fcmToken;
    }
}

