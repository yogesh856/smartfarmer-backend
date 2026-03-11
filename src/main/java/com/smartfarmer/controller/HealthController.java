package com.smartfarmer.controller;

import com.smartfarmer.dto.LiveAnimalDataResponse;
import com.smartfarmer.model.HealthRecord;
import com.smartfarmer.security.SecurityContextUtil;
import com.smartfarmer.service.AnimalService;
import com.smartfarmer.service.HealthHistoryService;
import com.smartfarmer.service.RealtimeDbService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HealthController {
    private final AnimalService animalService;
    private final RealtimeDbService realtimeDbService;
    private final HealthHistoryService healthHistoryService;

    public HealthController(AnimalService animalService, RealtimeDbService realtimeDbService, HealthHistoryService healthHistoryService) {
        this.animalService = animalService;
        this.realtimeDbService = realtimeDbService;
        this.healthHistoryService = healthHistoryService;
    }

    @GetMapping("/health/{animalId}/live")
    public LiveAnimalDataResponse liveHealth(@PathVariable String animalId) {
        SecurityContextUtil.requireRole("FARMER");
        animalService.getForFarmerUsername(SecurityContextUtil.currentUsername(), animalId);
        return realtimeDbService.getLiveAnimalData(animalId);
    }

    @GetMapping("/health/{animalId}/history")
    public java.util.List<HealthRecord> history(@PathVariable String animalId) {
        SecurityContextUtil.requireRole("FARMER");
        return healthHistoryService.historyForFarmer(SecurityContextUtil.currentUsername(), animalId, 200);
    }

    @GetMapping("/health/{animalId}/trend")
    public java.util.List<HealthRecord> trend(@PathVariable String animalId) {
        SecurityContextUtil.requireRole("FARMER");
        return healthHistoryService.trendForFarmer(SecurityContextUtil.currentUsername(), animalId);
    }
}

