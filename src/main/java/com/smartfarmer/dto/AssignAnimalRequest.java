package com.smartfarmer.dto;

import jakarta.validation.constraints.NotBlank;

public class AssignAnimalRequest {
    @NotBlank
    private String animalId;

    @NotBlank
    private String farmerId;

    public String getAnimalId() {
        return animalId;
    }

    public void setAnimalId(String animalId) {
        this.animalId = animalId;
    }

    public String getFarmerId() {
        return farmerId;
    }

    public void setFarmerId(String farmerId) {
        this.farmerId = farmerId;
    }
}

