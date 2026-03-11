package com.smartfarmer.service;

import com.smartfarmer.model.Animal;
import com.smartfarmer.model.Farmer;
import com.smartfarmer.repository.AnimalRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnimalService {
    private final FarmerService farmerService;
    private final AnimalRepository animalRepository;

    public AnimalService(FarmerService farmerService, AnimalRepository animalRepository) {
        this.farmerService = farmerService;
        this.animalRepository = animalRepository;
    }

    public List<Animal> listForFarmerUsername(String username) {
        Farmer farmer = farmerService.getByUsernameOrThrow(username);
        return animalRepository.findByIds(farmer.getAnimalIds());
    }

    public Animal getForFarmerUsername(String username, String animalId) {
        Farmer farmer = farmerService.getByUsernameOrThrow(username);
        Animal animal = animalRepository.findById(animalId)
                .orElseThrow(() -> new IllegalArgumentException("animal not found"));
        if (animal.getFarmerId() == null || !animal.getFarmerId().equals(farmer.getId())) {
            throw new IllegalArgumentException("forbidden");
        }
        return animal;
    }
}

