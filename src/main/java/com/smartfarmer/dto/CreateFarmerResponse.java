package com.smartfarmer.dto;

public class CreateFarmerResponse {
    private String farmerId;
    private String username;
    private String password;

    public CreateFarmerResponse() {}

    public CreateFarmerResponse(String farmerId, String username, String password) {
        this.farmerId = farmerId;
        this.username = username;
        this.password = password;
    }

    public String getFarmerId() {
        return farmerId;
    }

    public void setFarmerId(String farmerId) {
        this.farmerId = farmerId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}

