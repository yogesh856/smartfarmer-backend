package com.smartfarmer.controller;

import com.smartfarmer.model.Animal;
import com.smartfarmer.security.SecurityContextUtil;
import com.smartfarmer.service.AnimalService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/farmer")
public class FarmerAnimalController {
    private final AnimalService animalService;

    public FarmerAnimalController(AnimalService animalService) {
        this.animalService = animalService;
    }

    @GetMapping("/animals")
    public List<Animal> listMyAnimals() {
        SecurityContextUtil.requireRole("FARMER");
        return animalService.listForFarmerUsername(SecurityContextUtil.currentUsername());
    }

    @GetMapping("/animal/{id}")
    public Animal getAnimal(@PathVariable("id") String animalId) {
        SecurityContextUtil.requireRole("FARMER");
        return animalService.getForFarmerUsername(SecurityContextUtil.currentUsername(), animalId);
    }
}

