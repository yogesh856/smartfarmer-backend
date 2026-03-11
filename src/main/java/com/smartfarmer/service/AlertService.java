package com.smartfarmer.service;

import com.smartfarmer.model.Alert;
import com.smartfarmer.model.Farmer;
import com.smartfarmer.repository.AlertRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlertService {
    private final FarmerService farmerService;
    private final AlertRepository alertRepository;

    public AlertService(FarmerService farmerService, AlertRepository alertRepository) {
        this.farmerService = farmerService;
        this.alertRepository = alertRepository;
    }

    public List<Alert> listForFarmerUsername(String username, int limit) {
        Farmer farmer = farmerService.getByUsernameOrThrow(username);
        return alertRepository.findByFarmerId(farmer.getId(), limit);
    }

    public void markReadForFarmerUsername(String username, String alertId) {
        Farmer farmer = farmerService.getByUsernameOrThrow(username);
        Alert alert = alertRepository.findById(alertId).orElseThrow(() -> new IllegalArgumentException("alert not found"));
        if (!farmer.getId().equals(alert.getFarmerId())) {
            throw new IllegalArgumentException("forbidden");
        }
        alertRepository.markRead(alertId);
    }

    public long unreadCountForFarmerUsername(String username) {
        Farmer farmer = farmerService.getByUsernameOrThrow(username);
        return alertRepository.countUnread(farmer.getId());
    }

    public Alert getForFarmerUsername(String username, String alertId) {
        Farmer farmer = farmerService.getByUsernameOrThrow(username);
        Alert alert = alertRepository.findById(alertId).orElseThrow(() -> new IllegalArgumentException("alert not found"));
        if (!farmer.getId().equals(alert.getFarmerId())) {
            throw new IllegalArgumentException("forbidden");
        }
        return alert;
    }
}

