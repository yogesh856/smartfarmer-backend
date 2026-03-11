package com.smartfarmer.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Alert {
    private String id;
    private String animalId;
    private String farmerId;
    private String alertType; // HEALTH / BATTERY_LOW / GEOFENCE
    private String problem;
    private String reason;
    private String suggestion;
    private List<Object> trendData = new ArrayList<>();
    private Boolean isRead = false;
    private Boolean pdfSent = false;
    private Instant pdfSentAt;
    private Instant timestamp;
    private Instant autoDeleteAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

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

    public String getAlertType() {
        return alertType;
    }

    public void setAlertType(String alertType) {
        this.alertType = alertType;
    }

    public String getProblem() {
        return problem;
    }

    public void setProblem(String problem) {
        this.problem = problem;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getSuggestion() {
        return suggestion;
    }

    public void setSuggestion(String suggestion) {
        this.suggestion = suggestion;
    }

    public List<Object> getTrendData() {
        return trendData;
    }

    public void setTrendData(List<Object> trendData) {
        this.trendData = trendData == null ? new ArrayList<>() : trendData;
    }

    public Boolean getIsRead() {
        return isRead;
    }

    public void setIsRead(Boolean read) {
        isRead = read;
    }

    public Boolean getPdfSent() {
        return pdfSent;
    }

    public void setPdfSent(Boolean pdfSent) {
        this.pdfSent = pdfSent;
    }

    public Instant getPdfSentAt() {
        return pdfSentAt;
    }

    public void setPdfSentAt(Instant pdfSentAt) {
        this.pdfSentAt = pdfSentAt;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public Instant getAutoDeleteAt() {
        return autoDeleteAt;
    }

    public void setAutoDeleteAt(Instant autoDeleteAt) {
        this.autoDeleteAt = autoDeleteAt;
    }
}

