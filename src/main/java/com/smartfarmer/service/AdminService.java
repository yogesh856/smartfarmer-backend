package com.smartfarmer.service;

import com.smartfarmer.dto.AssignAnimalRequest;
import com.smartfarmer.dto.CreateAnimalRequest;
import com.smartfarmer.dto.CreateFarmerRequest;
import com.smartfarmer.dto.CreateFarmerResponse;
import com.smartfarmer.model.Animal;
import com.smartfarmer.model.Farmer;
import com.smartfarmer.repository.AnimalRepository;
import com.smartfarmer.repository.FarmerRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.ArrayList;

@Service
public class AdminService {
    private final FarmerRepository farmerRepository;
    private final AnimalRepository animalRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(FarmerRepository farmerRepository, AnimalRepository animalRepository, PasswordEncoder passwordEncoder) {
        this.farmerRepository = farmerRepository;
        this.animalRepository = animalRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public CreateFarmerResponse createFarmer(CreateFarmerRequest req) {
        if (farmerRepository.findByUsername(req.getUsername()).isPresent()) {
            throw new IllegalArgumentException("username already exists");
        }

        String rawPassword = (req.getPassword() == null || req.getPassword().isBlank())
                ? generatePassword(10)
                : req.getPassword();

        Farmer farmer = new Farmer();
        farmer.setName(req.getName());
        farmer.setPhone(req.getPhone());
        farmer.setEmail(req.getEmail());
        farmer.setVillage(req.getVillage());
        farmer.setLanguage(req.getLanguage());
        farmer.setUsername(req.getUsername().trim());
        farmer.setPasswordHash(passwordEncoder.encode(rawPassword));
        farmer.setAnimalIds(new ArrayList<>());

        farmerRepository.create(farmer);
        return new CreateFarmerResponse(farmer.getId(), farmer.getUsername(), rawPassword);
    }

    public Animal createAnimal(CreateAnimalRequest req) {
        Animal animal = new Animal();
        animal.setId(req.getAnimalId().trim());
        animal.setName(req.getName());
        animal.setType(req.getType());
        animal.setBreed(req.getBreed());
        animal.setAge(req.getAge());
        animal.setWeight(req.getWeight());
        animal.setDeviceId(req.getDeviceId());
        return animalRepository.upsert(animal);
    }

    public void assignAnimalToFarmer(AssignAnimalRequest req) {
        Animal animal = animalRepository.findById(req.getAnimalId())
                .orElseThrow(() -> new IllegalArgumentException("animal not found"));
        Farmer farmer = farmerRepository.findById(req.getFarmerId())
                .orElseThrow(() -> new IllegalArgumentException("farmer not found"));

        animal.setFarmerId(farmer.getId());
        animalRepository.upsert(animal);

        if (!farmer.getAnimalIds().contains(animal.getId())) {
            farmer.getAnimalIds().add(animal.getId());
        }
        Farmer partial = new Farmer();
        partial.setAnimalIds(farmer.getAnimalIds());
        farmerRepository.update(farmer.getId(), partial);
    }

    public java.util.List<Farmer> listFarmers() {
        java.util.List<com.google.cloud.firestore.QueryDocumentSnapshot> docs = farmerRepository.listAllDocs();
        java.util.List<Farmer> list = new java.util.ArrayList<>();
        for (com.google.cloud.firestore.QueryDocumentSnapshot doc : docs) {
            Farmer f = doc.toObject(Farmer.class);
            if (f != null) {
                f.setId(doc.getId());
                f.setPasswordHash(null); // don't expose hash
            }
            list.add(f);
        }
        return list;
    }

    public void deleteFarmer(String farmerId) {
        // Delete farmer document (animals remain linked; can be cleaned separately if needed)
        try {
            com.google.cloud.firestore.Firestore fs = (com.google.cloud.firestore.Firestore)
                    com.google.firebase.cloud.FirestoreClient.getFirestore();
            fs.collection("farmers").document(farmerId).delete().get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (java.util.concurrent.ExecutionException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteAnimal(String animalId) {
        animalRepository.delete(animalId);
    }

    private static String generatePassword(int len) {
        final String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
        SecureRandom rnd = new SecureRandom();
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(chars.charAt(rnd.nextInt(chars.length())));
        }
        return sb.toString();
    }
}

