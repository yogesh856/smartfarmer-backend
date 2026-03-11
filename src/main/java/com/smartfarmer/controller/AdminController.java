package com.smartfarmer.controller;

import com.smartfarmer.dto.AssignAnimalRequest;
import com.smartfarmer.dto.CreateAnimalRequest;
import com.smartfarmer.dto.CreateFarmerRequest;
import com.smartfarmer.dto.CreateFarmerResponse;
import com.smartfarmer.model.Animal;
import com.smartfarmer.model.Farmer;
import com.smartfarmer.service.AdminService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // Create Farmer
    @PostMapping("/farmer/create")
    @PreAuthorize("hasRole('ADMIN')")
    public CreateFarmerResponse createFarmer(@Valid @RequestBody CreateFarmerRequest request) {
        return adminService.createFarmer(request);
    }

    // Create Animal
    @PostMapping("/animal/create")
    @PreAuthorize("hasRole('ADMIN')")
    public Animal createAnimal(@Valid @RequestBody CreateAnimalRequest request) {
        return adminService.createAnimal(request);
    }

    // Assign Animal to Farmer
    @PostMapping("/animal/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public void assignAnimal(@Valid @RequestBody AssignAnimalRequest request) {
        adminService.assignAnimalToFarmer(request);
    }

    // Get all farmers
    @GetMapping("/farmers")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Farmer> listFarmers() {
        return adminService.listFarmers();
    }

    // Delete farmer
    @DeleteMapping("/farmer/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteFarmer(@PathVariable String id) {
        adminService.deleteFarmer(id);
    }

    // Delete animal
    @DeleteMapping("/animal/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteAnimal(@PathVariable String id) {
        adminService.deleteAnimal(id);
    }
}