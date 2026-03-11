package com.smartfarmer.controller;

import com.smartfarmer.dto.UpdateFcmTokenRequest;
import com.smartfarmer.model.Farmer;
import com.smartfarmer.security.SecurityContextUtil;
import com.smartfarmer.service.FarmerService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/farmer")
public class FarmerProfileController {
    private final FarmerService farmerService;

    public FarmerProfileController(FarmerService farmerService) {
        this.farmerService = farmerService;
    }

    @PutMapping("/fcm-token")
    public void updateFcmToken(@Valid @RequestBody UpdateFcmTokenRequest request) {
        SecurityContextUtil.requireRole("FARMER");
        Farmer farmer = farmerService.getByUsernameOrThrow(SecurityContextUtil.currentUsername());
        farmerService.updateFcmToken(farmer.getId(), request.getFcmToken());
    }
}

