package com.smartfarmer.model;

import java.time.Instant;

public class AiReport {
    private String id;
    private String animalId;
    private String farmerId;
    private String report;
    private String healthSummary;
    private String trendAnalysis;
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

    public String getReport() {
        return report;
    }

    public void setReport(String report) {
        this.report = report;
    }

    public String getHealthSummary() {
        return healthSummary;
    }

    public void setHealthSummary(String healthSummary) {
        this.healthSummary = healthSummary;
    }

    public String getTrendAnalysis() {
        return trendAnalysis;
    }

    public void setTrendAnalysis(String trendAnalysis) {
        this.trendAnalysis = trendAnalysis;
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

