package com.smartfarmer.controller;

import com.smartfarmer.dto.LiveAnimalDataResponse;
import com.smartfarmer.model.Animal;
import com.smartfarmer.security.SecurityContextUtil;
import com.smartfarmer.service.AnimalService;
import com.smartfarmer.service.RealtimeDbService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class LocationController {
    private final AnimalService animalService;
    private final RealtimeDbService realtimeDbService;

    public LocationController(AnimalService animalService, RealtimeDbService realtimeDbService) {
        this.animalService = animalService;
        this.realtimeDbService = realtimeDbService;
    }

    @GetMapping("/location/{animalId}/live")
    public LiveAnimalDataResponse liveLocation(@PathVariable String animalId) {
        SecurityContextUtil.requireRole("FARMER");
        animalService.getForFarmerUsername(SecurityContextUtil.currentUsername(), animalId);
        return realtimeDbService.getLiveAnimalData(animalId);
    }

    @GetMapping("/location/all")
    public java.util.List<LiveAnimalDataResponse> allLive() {
        SecurityContextUtil.requireRole("FARMER");
        java.util.List<Animal> animals = animalService.listForFarmerUsername(SecurityContextUtil.currentUsername());
        java.util.List<String> ids = new java.util.ArrayList<>();
        for (Animal a : animals) {
            ids.add(a.getId());
        }
        return realtimeDbService.getLiveDataForMultiple(ids);
    }
}

