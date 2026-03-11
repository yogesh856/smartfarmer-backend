package com.smartfarmer.controller;

import com.smartfarmer.dto.UpsertGeofenceRequest;
import com.smartfarmer.model.Geofence;
import com.smartfarmer.security.SecurityContextUtil;
import com.smartfarmer.service.GeofenceService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/geofence")
public class GeofenceController {
    private final GeofenceService geofenceService;

    public GeofenceController(GeofenceService geofenceService) {
        this.geofenceService = geofenceService;
    }

    @PostMapping("/{animalId}/create")
    public Geofence create(@PathVariable String animalId, @Valid @RequestBody UpsertGeofenceRequest request) {
        SecurityContextUtil.requireRole("FARMER");
        return geofenceService.upsertForFarmerUsername(SecurityContextUtil.currentUsername(), animalId, request);
    }

    @PutMapping("/{animalId}/update")
    public Geofence update(@PathVariable String animalId, @Valid @RequestBody UpsertGeofenceRequest request) {
        SecurityContextUtil.requireRole("FARMER");
        return geofenceService.upsertForFarmerUsername(SecurityContextUtil.currentUsername(), animalId, request);
    }

    @DeleteMapping("/{animalId}/delete")
    public void delete(@PathVariable String animalId) {
        SecurityContextUtil.requireRole("FARMER");
        geofenceService.deleteForFarmerUsername(SecurityContextUtil.currentUsername(), animalId);
    }

    @GetMapping("/{animalId}")
    public Geofence get(@PathVariable String animalId) {
        SecurityContextUtil.requireRole("FARMER");
        return geofenceService.getForFarmerUsername(SecurityContextUtil.currentUsername(), animalId);
    }
}

