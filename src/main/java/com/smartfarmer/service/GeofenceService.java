package com.smartfarmer.service;

import com.smartfarmer.dto.UpsertGeofenceRequest;
import com.smartfarmer.model.Animal;
import com.smartfarmer.model.Farmer;
import com.smartfarmer.model.Geofence;
import com.smartfarmer.repository.GeofenceRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class GeofenceService {
    private final FarmerService farmerService;
    private final AnimalService animalService;
    private final GeofenceRepository geofenceRepository;

    public GeofenceService(FarmerService farmerService, AnimalService animalService, GeofenceRepository geofenceRepository) {
        this.farmerService = farmerService;
        this.animalService = animalService;
        this.geofenceRepository = geofenceRepository;
    }

    public Geofence getForFarmerUsername(String username, String animalId) {
        animalService.getForFarmerUsername(username, animalId);
        Geofence g = geofenceRepository.findByAnimalId(animalId).orElse(null);
        if (g == null) return null;
        Farmer farmer = farmerService.getByUsernameOrThrow(username);
        if (!farmer.getId().equals(g.getFarmerId())) throw new IllegalArgumentException("forbidden");
        return g;
    }

    public Geofence upsertForFarmerUsername(String username, String animalId, UpsertGeofenceRequest req) {
        Animal animal = animalService.getForFarmerUsername(username, animalId);
        Farmer farmer = farmerService.getByUsernameOrThrow(username);

        Geofence g = new Geofence();
        g.setAnimalId(animalId);
        g.setFarmerId(farmer.getId());
        g.setRadius(req.getRadius());
        g.setCenterLat(req.getCenterLat());
        g.setCenterLng(req.getCenterLng());
        g.setCoordinates(req.getCoordinates());
        g.setCreatedAt(Instant.now());
        return geofenceRepository.upsert(g);
    }

    public void deleteForFarmerUsername(String username, String animalId) {
        animalService.getForFarmerUsername(username, animalId);
        Geofence g = geofenceRepository.findByAnimalId(animalId).orElse(null);
        if (g == null) return;
        Farmer farmer = farmerService.getByUsernameOrThrow(username);
        if (!farmer.getId().equals(g.getFarmerId())) throw new IllegalArgumentException("forbidden");
        geofenceRepository.delete(animalId);
    }
}

