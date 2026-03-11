package com.smartfarmer.service;

import com.smartfarmer.model.Farmer;
import com.smartfarmer.repository.FarmerRepository;
import org.springframework.stereotype.Service;

@Service
public class FarmerService {
    private final FarmerRepository farmerRepository;

    public FarmerService(FarmerRepository farmerRepository) {
        this.farmerRepository = farmerRepository;
    }

    public Farmer getByUsernameOrThrow(String username) {
        return farmerRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("farmer not found"));
    }

    public Farmer getByIdOrThrow(String id) {
        return farmerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("farmer not found"));
    }

    public void updateFcmToken(String farmerId, String token) {
        Farmer partial = new Farmer();
        partial.setFcmToken(token);
        farmerRepository.update(farmerId, partial);
    }
}

