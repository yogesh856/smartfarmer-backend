package com.smartfarmer.service;

import com.smartfarmer.model.HealthRecord;
import com.smartfarmer.repository.HealthHistoryRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class HealthHistoryService {
    private final HealthHistoryRepository healthHistoryRepository;
    private final AnimalService animalService;

    public HealthHistoryService(HealthHistoryRepository healthHistoryRepository, AnimalService animalService) {
        this.healthHistoryRepository = healthHistoryRepository;
        this.animalService = animalService;
    }

    public List<HealthRecord> historyForFarmer(String username, String animalId, int limit) {
        animalService.getForFarmerUsername(username, animalId);
        int capped = Math.max(1, Math.min(limit, 500));
        List<HealthRecord> records = healthHistoryRepository.listRecentForAnimal(animalId, capped);
        Collections.reverse(records); // oldest first
        return records;
    }

    public List<HealthRecord> trendForFarmer(String username, String animalId) {
        animalService.getForFarmerUsername(username, animalId);
        List<HealthRecord> recent = healthHistoryRepository.listRecentForAnimal(animalId, 200);
        if (recent.isEmpty()) return List.of();

        Instant cutoff = Instant.now().minus(7, ChronoUnit.DAYS);
        List<HealthRecord> within = new ArrayList<>();
        for (HealthRecord r : recent) {
            if (r.getTimestamp() != null && r.getTimestamp().isAfter(cutoff)) {
                within.add(r);
            }
        }
        Collections.reverse(within);
        return within;
    }
}

