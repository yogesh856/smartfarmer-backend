package com.smartfarmer.dto;

import com.smartfarmer.model.Geofence;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

public class UpsertGeofenceRequest {
    private List<Geofence.GeoPoint> coordinates = new ArrayList<>();

    @NotNull
    private Double radius; // meters

    @NotNull
    private Double centerLat;

    @NotNull
    private Double centerLng;

    public List<Geofence.GeoPoint> getCoordinates() {
        return coordinates;
    }

    public void setCoordinates(List<Geofence.GeoPoint> coordinates) {
        this.coordinates = coordinates == null ? new ArrayList<>() : coordinates;
    }

    public Double getRadius() {
        return radius;
    }

    public void setRadius(Double radius) {
        this.radius = radius;
    }

    public Double getCenterLat() {
        return centerLat;
    }

    public void setCenterLat(Double centerLat) {
        this.centerLat = centerLat;
    }

    public Double getCenterLng() {
        return centerLng;
    }

    public void setCenterLng(Double centerLng) {
        this.centerLng = centerLng;
    }
}

