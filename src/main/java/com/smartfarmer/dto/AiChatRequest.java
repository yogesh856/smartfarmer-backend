package com.smartfarmer.dto;

import jakarta.validation.constraints.NotBlank;

public class AiChatRequest {
    @NotBlank
    private String message;

    // optional
    private String animalId;

    // optional
    private String photoBase64;
    private String photoMimeType; // image/jpeg, image/png

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getAnimalId() {
        return animalId;
    }

    public void setAnimalId(String animalId) {
        this.animalId = animalId;
    }

    public String getPhotoBase64() {
        return photoBase64;
    }

    public void setPhotoBase64(String photoBase64) {
        this.photoBase64 = photoBase64;
    }

    public String getPhotoMimeType() {
        return photoMimeType;
    }

    public void setPhotoMimeType(String photoMimeType) {
        this.photoMimeType = photoMimeType;
    }
}

